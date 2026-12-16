import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.*;

public class FramePenjual extends JFrame {
    private PesananDAO pesananDAO = new PesananDAO();
    private ProdukDAO produkDAO = new ProdukDAO();
    private ArrayList<Pesanan> daftarAntrean = new ArrayList<>();
    private ArrayList<Produk> daftarProduk = new ArrayList<>();

    private DefaultTableModel modelAntrean;
    private JTable tabelAntrean;
    private JLabel labelInfo;

    private DefaultTableModel modelStok;
    private JTable tabelStok;

    private PesananRefresh refresh;

    public FramePenjual(PenggunaPenjual penjual) {
        super("COPE - Penjual");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1060, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        TemaTombol tombolKeluar = new TemaTombol("Keluar", Tema.UTAMA_GELAP);
        tombolKeluar.addActionListener(e -> dispose());

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(Tema.LATAR);
        isi.add(Tema.header("Dashboard Penjual", "Masuk sebagai " + penjual.getUsername(), tombolKeluar),
                BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(Tema.TEBAL);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));
        tab.addTab("Antrean Pesanan", buatTabAntrean());
        tab.addTab("Stok Menu", buatTabStok());
        tab.addChangeListener(e -> {
            if (tab.getSelectedIndex() == 1) {
                muatStok();
            }
        });
        isi.add(tab, BorderLayout.CENTER);
        setContentPane(isi);

        refresh = new PesananRefresh(() -> muatAntrean(), 3000);
        refresh.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refresh.hentikan();
            }
        });
    }

    private JPanel buatTabAntrean() {
        JPanel tabAntrean = new JPanel(new BorderLayout(0, 8));
        tabAntrean.setBackground(Tema.LATAR);
        tabAntrean.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));

        TemaPanel kartu = new TemaPanel(new BorderLayout(0, 10));
        kartu.add(Tema.label("Antrean Pesanan", Tema.SUBJUDUL, Tema.TEKS), BorderLayout.NORTH);

        modelAntrean = new DefaultTableModel(
                new String[] {"ID", "No", "Kode", "Jam", "Pesanan", "Total", "Pembayaran", "Status"}, 0);
        tabelAntrean = new JTable(modelAntrean);
        Tema.gayaTabel(tabelAntrean);
        Tema.sembunyikanKolom(tabelAntrean, 0);
        tabelAntrean.getColumnModel().getColumn(0).setMaxWidth(45);
        tabelAntrean.getColumnModel().getColumn(1).setMaxWidth(70);
        tabelAntrean.getColumnModel().getColumn(2).setMaxWidth(60);
        tabelAntrean.getColumnModel().getColumn(3).setPreferredWidth(330);
        tabelAntrean.getColumnModel().getColumn(5).setPreferredWidth(150);
        tabelAntrean.getColumnModel().getColumn(5).setCellRenderer(Tema.rendererStatus());
        tabelAntrean.getColumnModel().getColumn(6).setCellRenderer(Tema.rendererStatus());
        kartu.add(Tema.gulir(tabelAntrean), BorderLayout.CENTER);

        TemaTombol tombolProses = new TemaTombol("Proses", Tema.INFO);
        TemaTombol tombolSiap = new TemaTombol("Siap Diambil", Tema.SUKSES);
        TemaTombol tombolSelesai = new TemaTombol("Sudah Diambil", Tema.NETRAL);
        TemaTombol tombolBatal = new TemaTombol("Batalkan", Tema.BAHAYA);
        tombolProses.addActionListener(e -> prosesPesanan());
        tombolSiap.addActionListener(e -> ubahStatus("DIPROSES", "SIAP"));
        tombolSelesai.addActionListener(e -> ubahStatus("SIAP", "SELESAI"));
        tombolBatal.addActionListener(e -> batalkanPesanan());

        JPanel aksi = new JPanel(new BorderLayout());
        aksi.setOpaque(false);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        kiri.add(tombolProses);
        kiri.add(tombolSiap);
        kiri.add(tombolSelesai);
        aksi.add(kiri, BorderLayout.WEST);
        aksi.add(tombolBatal, BorderLayout.EAST);
        kartu.add(aksi, BorderLayout.SOUTH);
        tabAntrean.add(kartu, BorderLayout.CENTER);

        labelInfo = Tema.label(" ", Tema.KECIL, Tema.TEKS_PUDAR);
        tabAntrean.add(labelInfo, BorderLayout.SOUTH);
        return tabAntrean;
    }

    private void prosesPesanan() {
        Pesanan p = pesananTerpilih();
        if (p == null) {
            return;
        }
        if (!p.getStatusPesanan().equals("MENUNGGU")) {
            JOptionPane.showMessageDialog(this, "Pesanan " + p.getKode() + " sudah " + p.getTeksStatus().toLowerCase() + ".");
            return;
        }
        try {
            if (p.isBelumBayar()) {
                int jawab = JOptionPane.showConfirmDialog(this,
                        "Sudah menerima uang tunai " + Tema.rupiah(p.getTotal()) + " untuk kode " + p.getKode() + "?",
                        "Terima Pembayaran Tunai", JOptionPane.YES_NO_OPTION);
                if (jawab != JOptionPane.YES_OPTION) {
                    return;
                }
                if (!pesananDAO.terimaTunai(p.getId())) {
                    JOptionPane.showMessageDialog(this, "Pesanan " + p.getKode() + " sudah batal karena lewat batas bayar.");
                }
            } else {
                pesananDAO.ubahStatus(p.getId(), "MENUNGGU", "DIPROSES");
            }
            muatAntreanSekarang();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }

    private void ubahStatus(String statusLama, String statusBaru) {
        Pesanan p = pesananTerpilih();
        if (p == null) {
            return;
        }
        if (!p.getStatusPesanan().equals(statusLama)) {
            JOptionPane.showMessageDialog(this, "Pesanan " + p.getKode() + " berstatus \""
                    + p.getTeksStatus() + "\". Langkah ini belum bisa dilakukan.");
            return;
        }
        try {
            pesananDAO.ubahStatus(p.getId(), statusLama, statusBaru);
            muatAntreanSekarang();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }

    private void batalkanPesanan() {
        Pesanan p = pesananTerpilih();
        if (p == null) {
            return;
        }
        if (!p.isBelumBayar()) {
            JOptionPane.showMessageDialog(this, "Pesanan yang sudah lunas tidak bisa dibatalkan.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Batalkan pesanan " + p.getKode() + "? Stok menu akan dikembalikan.",
                "Batalkan Pesanan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            pesananDAO.batalkan(p.getId());
            muatAntreanSekarang();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }

    private Pesanan pesananTerpilih() {
        int id = Tema.idTerpilih(tabelAntrean);
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan di tabel terlebih dahulu.");
            return null;
        }
        for (Pesanan p : daftarAntrean) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private void muatAntrean() {
        try {
            pesananDAO.batalkanKedaluwarsa();
            ArrayList<Pesanan> daftar = pesananDAO.ambilAntrean();
            SwingUtilities.invokeLater(() -> tampilkanAntrean(daftar));
        } catch (SQLException e) {
            SwingUtilities.invokeLater(() -> labelInfo.setText("Gagal memuat antrean: " + e.getMessage()));
        }
    }

    private void muatAntreanSekarang() {
        new Thread(() -> muatAntrean()).start();
    }

    private void tampilkanAntrean(ArrayList<Pesanan> daftar) {
        daftarAntrean = daftar;
        int idDipilih = Tema.idTerpilih(tabelAntrean);
        SimpleDateFormat formatJam = new SimpleDateFormat("HH:mm");

        modelAntrean.setRowCount(0);
        int nomor = 1;
        int belumBayar = 0;
        for (Pesanan p : daftar) {
            modelAntrean.addRow(new Object[] {
                p.getId(), nomor, p.getKode(), formatJam.format(p.getWaktu()), p.getRingkasan(),
                Tema.rupiah(p.getTotal()), p.getTeksPembayaran(), p.getTeksStatus()
            });
            nomor++;
            if (p.isBelumBayar()) {
                belumBayar++;
            }
        }
        Tema.pilihUlang(tabelAntrean, idDipilih);

        labelInfo.setText("Diperbarui " + new SimpleDateFormat("HH:mm:ss").format(new Date())
                + "   |   Pesanan aktif: " + daftar.size() + "   |   Tunai belum bayar: " + belumBayar);
    }

    private JPanel buatTabStok() {
        JPanel tabStok = new JPanel(new BorderLayout());
        tabStok.setBackground(Tema.LATAR);
        tabStok.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));

        TemaPanel kartu = new TemaPanel(new BorderLayout(0, 10));
        kartu.add(Tema.label("Stok Menu Hari Ini", Tema.SUBJUDUL, Tema.TEKS), BorderLayout.NORTH);

        modelStok = new DefaultTableModel(new String[] {"ID", "Menu", "Kategori", "Stok", "Status"}, 0);
        tabelStok = new JTable(modelStok);
        Tema.gayaTabel(tabelStok);
        Tema.sembunyikanKolom(tabelStok, 0);
        tabelStok.getColumnModel().getColumn(0).setPreferredWidth(280);
        kartu.add(Tema.gulir(tabelStok), BorderLayout.CENTER);

        TemaTombol tombolUbah = new TemaTombol("Ubah Stok");
        TemaTombol tombolHabis = new TemaTombol("Tandai Habis", Tema.BAHAYA);
        tombolUbah.addActionListener(e -> ubahStok());
        tombolHabis.addActionListener(e -> tandaiHabis());
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(tombolUbah);
        aksi.add(tombolHabis);
        kartu.add(aksi, BorderLayout.SOUTH);

        tabStok.add(kartu, BorderLayout.CENTER);
        return tabStok;
    }

    private void muatStok() {
        try {
            daftarProduk = produkDAO.ambilSemua(true);
            int idDipilih = Tema.idTerpilih(tabelStok);
            modelStok.setRowCount(0);
            for (Produk p : daftarProduk) {
                String status = "Tersedia";
                if (p.getStok() == 0) {
                    status = "Habis";
                }
                modelStok.addRow(new Object[] {p.getId(), p.getNama(), p.getKategori(), p.getStok(), status});
            }
            Tema.pilihUlang(tabelStok, idDipilih);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat stok: " + e.getMessage());
        }
    }

    private Produk produkTerpilih() {
        int id = Tema.idTerpilih(tabelStok);
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
            return null;
        }
        for (Produk p : daftarProduk) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private void ubahStok() {
        Produk p = produkTerpilih();
        if (p == null) {
            return;
        }
        String isian = JOptionPane.showInputDialog(this, "Stok baru untuk " + p.getNama() + ":", p.getStok());
        if (isian == null) {
            return;
        }
        try {
            int stok = Integer.parseInt(isian.trim());
            if (stok < 0) {
                JOptionPane.showMessageDialog(this, "Stok tidak boleh negatif.");
                return;
            }
            produkDAO.ubahStok(p.getId(), stok);
            muatStok();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa angka bulat.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }

    private void tandaiHabis() {
        Produk p = produkTerpilih();
        if (p == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, p.getNama() + " habis? Menu ini tidak bisa dipesan sampai stoknya diisi lagi.",
                "Tandai Habis", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            produkDAO.ubahStok(p.getId(), 0);
            muatStok();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }
}
