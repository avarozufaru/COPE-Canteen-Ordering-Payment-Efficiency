import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.*;

public class FrameAdmin extends JFrame {
    private ProdukDAO produkDAO = new ProdukDAO();
    private PesananDAO pesananDAO = new PesananDAO();
    private ArrayList<Produk> daftarProduk = new ArrayList<>();

    private DefaultTableModel modelProduk;
    private JTable tabelProduk;
    private JTextField fieldNama;
    private JComboBox<String> comboKategori;
    private JTextField fieldHarga;
    private TemaTombol tombolSimpan;
    private TemaTombol tombolAktif;
    private TemaTombol tombolHapus;
    private int idDipilih = -1;

    private JTextField fieldPeriode;
    private JLabel labelTransaksi;
    private JLabel labelPendapatan;
    private JLabel labelTerlaris;
    private DefaultTableModel modelRiwayat;
    private DefaultTableModel modelLaporan;

    public FrameAdmin(PenggunaAdmin admin) {
        super("COPE - Admin");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1060, 720);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        TemaTombol tombolKeluar = new TemaTombol("Keluar", Tema.UTAMA_GELAP);
        tombolKeluar.addActionListener(e -> dispose());

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(Tema.LATAR);
        isi.add(Tema.header("Dashboard Admin", "Masuk sebagai " + admin.getUsername(), tombolKeluar),
                BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(Tema.TEBAL);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));
        tab.addTab("Kelola Menu", buatTabProduk());
        tab.addTab("Laporan Penjualan", buatTabLaporan());
        tab.addChangeListener(e -> {
            if (tab.getSelectedIndex() == 0) {
                muatProduk();
            } else {
                tampilkanLaporan();
            }
        });
        isi.add(tab, BorderLayout.CENTER);
        setContentPane(isi);

        muatProduk();
    }

    private JPanel buatTabProduk() {
        JPanel tabProduk = new JPanel(new BorderLayout(16, 0));
        tabProduk.setBackground(Tema.LATAR);
        tabProduk.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));

        TemaPanel kiri = new TemaPanel(new BorderLayout(0, 10));
        kiri.add(Tema.label("Daftar Menu", Tema.SUBJUDUL, Tema.TEKS), BorderLayout.NORTH);
        modelProduk = new DefaultTableModel(new String[] {"ID", "Nama", "Kategori", "Harga", "Stok", "Status"}, 0);
        tabelProduk = new JTable(modelProduk);
        Tema.gayaTabel(tabelProduk);
        Tema.sembunyikanKolom(tabelProduk, 0);
        tabelProduk.getColumnModel().getColumn(0).setPreferredWidth(200);
        tabelProduk.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
        kiri.add(Tema.gulir(tabelProduk), BorderLayout.CENTER);

        TemaPanel kanan = new TemaPanel(new GridBagLayout());
        kanan.setPreferredSize(new Dimension(320, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.anchor = GridBagConstraints.NORTH;

        c.insets = new Insets(0, 0, 14, 0);
        kanan.add(Tema.label("Form Menu", Tema.SUBJUDUL, Tema.TEKS), c);

        fieldNama = Tema.field(16);
        comboKategori = new JComboBox<>(new String[] {"MAKANAN", "MINUMAN", "GORENGAN"});
        comboKategori.setFont(Tema.BIASA);
        fieldHarga = Tema.field(16);
        tambahIsian(kanan, c, "Nama menu", fieldNama);
        tambahIsian(kanan, c, "Kategori", comboKategori);
        tambahIsian(kanan, c, "Harga (Rp)", fieldHarga);

        tombolSimpan = new TemaTombol("Simpan", Tema.INFO);
        TemaTombol tombolTambah = new TemaTombol("Tambah", Tema.SUKSES);
        tombolAktif = new TemaTombol("Nonaktifkan");
        tombolHapus = new TemaTombol("Hapus", Tema.BAHAYA);
        TemaTombol tombolBersih = new TemaTombol("Bersihkan", Tema.NETRAL);

        JPanel grid = new JPanel(new GridLayout(2, 2, 8, 8));
        grid.setOpaque(false);
        grid.add(tombolSimpan);
        grid.add(tombolTambah);
        grid.add(tombolAktif);
        grid.add(tombolHapus);

        JPanel tombol = new JPanel(new BorderLayout(0, 8));
        tombol.setOpaque(false);
        tombol.add(grid, BorderLayout.CENTER);
        tombol.add(tombolBersih, BorderLayout.SOUTH);
        aturTombolPilihan(false);
        c.insets = new Insets(6, 0, 0, 0);
        kanan.add(tombol, c);

        c.weighty = 1;
        kanan.add(new JLabel(), c);

        tombolSimpan.addActionListener(e -> simpanPerubahan());
        tombolTambah.addActionListener(e -> tambahProduk());
        tombolHapus.addActionListener(e -> hapusProduk());
        tombolAktif.addActionListener(e -> ubahAktif());
        tombolBersih.addActionListener(e -> bersihkanForm());

        tabProduk.add(kiri, BorderLayout.CENTER);
        tabProduk.add(kanan, BorderLayout.EAST);
        return tabProduk;
    }

    private void tambahIsian(JPanel panel, GridBagConstraints c, String judul, Component isian) {
        c.insets = new Insets(0, 0, 4, 0);
        panel.add(Tema.label(judul, Tema.TEBAL, Tema.TEKS), c);
        c.insets = new Insets(0, 0, 12, 0);
        panel.add(isian, c);
    }

    private void muatProduk() {
        try {
            daftarProduk = produkDAO.ambilSemua(false);
            int idSebelum = idDipilih;
            modelProduk.setRowCount(0);
            for (Produk p : daftarProduk) {
                String status = "Nonaktif";
                if (p.isAktif()) {
                    status = "Aktif";
                }
                modelProduk.addRow(new Object[] {
                    p.getId(), p.getNama(), p.getKategori(), Tema.rupiah(p.getHarga()), p.getStok(), status
                });
            }
            if (idSebelum != -1) {
                Tema.pilihUlang(tabelProduk, idSebelum);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat menu: " + e.getMessage());
        }
    }

    private void isiFormDariTabel() {
        int id = Tema.idTerpilih(tabelProduk);
        if (id == -1) {
            return;
        }
        for (Produk p : daftarProduk) {
            if (p.getId() == id) {
                idDipilih = id;
                aturTombolPilihan(true);
                fieldNama.setText(p.getNama());
                comboKategori.setSelectedItem(p.getKategori());
                fieldHarga.setText(String.valueOf(p.getHarga()));
                if (p.isAktif()) {
                    tombolAktif.setText("Nonaktifkan");
                    tombolAktif.setWarna(Tema.UTAMA);
                } else {
                    tombolAktif.setText("Aktifkan");
                    tombolAktif.setWarna(Tema.SUKSES);
                }
                return;
            }
        }
    }

    private int bacaHarga() {
        if (fieldNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama menu wajib diisi.");
            return -1;
        }
        try {
            int harga = Integer.parseInt(fieldHarga.getText().trim());
            if (harga <= 0) {
                JOptionPane.showMessageDialog(this, "Harga harus lebih dari 0.");
                return -1;
            }
            return harga;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka bulat, tanpa titik.");
            return -1;
        }
    }

    private void tambahProduk() {
        int harga = bacaHarga();
        if (harga == -1) {
            return;
        }
        String nama = fieldNama.getText().trim();
        for (Produk p : daftarProduk) {
            if (p.isAktif() && p.getNama().equalsIgnoreCase(nama)) {
                JOptionPane.showMessageDialog(this, "Menu " + p.getNama() + " masih aktif di daftar.");
                return;
            }
        }
        try {
            produkDAO.tambah(nama, (String) comboKategori.getSelectedItem(), harga);
            bersihkanForm();
            muatProduk();
            JOptionPane.showMessageDialog(this, "Menu berhasil ditambahkan.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menambah: " + e.getMessage());
        }
    }

    private void simpanPerubahan() {
        if (idDipilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
            return;
        }
        int harga = bacaHarga();
        if (harga == -1) {
            return;
        }
        String nama = fieldNama.getText().trim();
        for (Produk p : daftarProduk) {
            if (p.getId() != idDipilih && p.isAktif() && p.getNama().equalsIgnoreCase(nama)) {
                JOptionPane.showMessageDialog(this, "Menu " + p.getNama() + " masih aktif di daftar.");
                return;
            }
        }
        try {
            produkDAO.ubah(idDipilih, nama, (String) comboKategori.getSelectedItem(), harga);
            muatProduk();
            JOptionPane.showMessageDialog(this, "Perubahan disimpan.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void hapusProduk() {
        if (idDipilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus " + fieldNama.getText() + " secara permanen?",
                "Hapus Menu", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (produkDAO.hapus(idDipilih)) {
                bersihkanForm();
                muatProduk();
                JOptionPane.showMessageDialog(this, "Menu berhasil dihapus.");
            } else {
                JOptionPane.showMessageDialog(this, fieldNama.getText() + " sudah pernah dipesan sehingga tercatat "
                        + "di riwayat transaksi.\nMenu ini tidak bisa dihapus, gunakan Nonaktifkan.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus: " + e.getMessage());
        }
    }

    private void ubahAktif() {
        if (idDipilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
            return;
        }
        boolean aktifBaru = tombolAktif.getText().equals("Aktifkan");
        if (!aktifBaru) {
            int jawab = JOptionPane.showConfirmDialog(this, "Nonaktifkan " + fieldNama.getText()
                    + "? Menu ini tidak akan tampil di layar pemesanan.",
                    "Nonaktifkan Menu", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (jawab != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            produkDAO.ubahAktif(idDipilih, aktifBaru);
            muatProduk();
            isiFormDariTabel();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }

    private void aturTombolPilihan(boolean adaPilihan) {
        tombolSimpan.setEnabled(adaPilihan);
        tombolAktif.setEnabled(adaPilihan);
        tombolHapus.setEnabled(adaPilihan);
    }

    private void bersihkanForm() {
        idDipilih = -1;
        aturTombolPilihan(false);
        tabelProduk.clearSelection();
        fieldNama.setText("");
        comboKategori.setSelectedIndex(0);
        fieldHarga.setText("");
        tombolAktif.setText("Nonaktifkan");
        tombolAktif.setWarna(Tema.UTAMA);
    }

    private JPanel buatTabLaporan() {
        JPanel tabLaporan = new JPanel(new BorderLayout(0, 12));
        tabLaporan.setBackground(Tema.LATAR);
        tabLaporan.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        atas.setOpaque(false);
        atas.add(Tema.label("Periode", Tema.TEBAL, Tema.TEKS));
        fieldPeriode = Tema.field(10);
        fieldPeriode.setText(hariIni());
        atas.add(fieldPeriode);
        TemaTombol tombolTampil = new TemaTombol("Tampilkan");
        TemaTombol tombolHariIni = new TemaTombol("Hari Ini", Tema.NETRAL);
        TemaTombol tombolBulanIni = new TemaTombol("Bulan Ini", Tema.NETRAL);
        atas.add(tombolTampil);
        atas.add(tombolHariIni);
        atas.add(tombolBulanIni);
        atas.add(Tema.label("  Format tttt-bb-hh (harian) atau tttt-bb (bulanan)", Tema.KECIL, Tema.TEKS_PUDAR));
        tombolTampil.addActionListener(e -> tampilkanLaporan());
        tombolHariIni.addActionListener(e -> {
            fieldPeriode.setText(hariIni());
            tampilkanLaporan();
        });
        tombolBulanIni.addActionListener(e -> {
            fieldPeriode.setText(hariIni().substring(0, 7));
            tampilkanLaporan();
        });

        JPanel ringkasan = new JPanel(new GridLayout(1, 3, 14, 0));
        ringkasan.setOpaque(false);
        labelTransaksi = Tema.label("0", Tema.JUDUL, Tema.TEKS);
        labelPendapatan = Tema.label(Tema.rupiah(0), Tema.JUDUL, Tema.UTAMA);
        labelTerlaris = Tema.label("-", Tema.JUDUL, Tema.TEKS);
        ringkasan.add(kartuRingkasan("Transaksi lunas", labelTransaksi));
        ringkasan.add(kartuRingkasan("Total pendapatan", labelPendapatan));
        ringkasan.add(kartuRingkasan("Menu terlaris", labelTerlaris));

        JPanel bagianAtas = new JPanel(new BorderLayout(0, 12));
        bagianAtas.setOpaque(false);
        bagianAtas.add(atas, BorderLayout.NORTH);
        bagianAtas.add(ringkasan, BorderLayout.CENTER);
        tabLaporan.add(bagianAtas, BorderLayout.NORTH);

        modelRiwayat = new DefaultTableModel(
                new String[] {"Kode", "Waktu", "Pesanan", "Total", "Pembayaran", "Status"}, 0);
        JTable tabelRiwayat = new JTable(modelRiwayat);
        Tema.gayaTabel(tabelRiwayat);
        int[] lebarRiwayat = {55, 90, 180, 75, 140, 115};
        for (int i = 0; i < lebarRiwayat.length; i++) {
            tabelRiwayat.getColumnModel().getColumn(i).setPreferredWidth(lebarRiwayat[i]);
        }
        tabelRiwayat.getColumnModel().getColumn(4).setCellRenderer(Tema.rendererStatus());
        tabelRiwayat.getColumnModel().getColumn(5).setCellRenderer(Tema.rendererStatus());

        modelLaporan = new DefaultTableModel(new String[] {"Menu", "Terjual", "Pendapatan"}, 0);
        JTable tabelLaporan = new JTable(modelLaporan);
        Tema.gayaTabel(tabelLaporan);
        tabelLaporan.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabelLaporan.getColumnModel().getColumn(1).setPreferredWidth(55);
        tabelLaporan.getColumnModel().getColumn(2).setPreferredWidth(85);

        TemaPanel kartuRiwayat = new TemaPanel(new BorderLayout(0, 10));
        kartuRiwayat.add(Tema.label("Riwayat Transaksi", Tema.SUBJUDUL, Tema.TEKS), BorderLayout.NORTH);
        kartuRiwayat.add(Tema.gulir(tabelRiwayat), BorderLayout.CENTER);

        TemaPanel kartuLaporan = new TemaPanel(new BorderLayout(0, 10));
        kartuLaporan.setPreferredSize(new Dimension(300, 0));
        kartuLaporan.add(Tema.label("Penjualan per Menu", Tema.SUBJUDUL, Tema.TEKS), BorderLayout.NORTH);
        kartuLaporan.add(Tema.gulir(tabelLaporan), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(14, 0));
        bawah.setOpaque(false);
        bawah.add(kartuRiwayat, BorderLayout.CENTER);
        bawah.add(kartuLaporan, BorderLayout.EAST);
        tabLaporan.add(bawah, BorderLayout.CENTER);
        return tabLaporan;
    }

    private JPanel kartuRingkasan(String judul, JLabel nilai) {
        TemaPanel kartu = new TemaPanel(null);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.add(Tema.label(judul, Tema.BIASA, Tema.TEKS_PUDAR));
        kartu.add(nilai);
        return kartu;
    }

    private String hariIni() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    private void tampilkanLaporan() {
        String periode = fieldPeriode.getText().trim();
        if (!periode.matches("\\d{4}-\\d{2}") && !periode.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Periode harus berformat tttt-bb-hh (contoh 2026-12-15)\n"
                    + "atau tttt-bb untuk satu bulan (contoh 2026-12).");
            return;
        }

        try {
            int[] ringkas = pesananDAO.ambilRingkasan(periode);
            ArrayList<Pesanan> riwayat = pesananDAO.ambilRiwayat(periode);
            ArrayList<Object[]> rincian = pesananDAO.ambilLaporanProduk(periode);

            labelTransaksi.setText(String.valueOf(ringkas[0]));
            labelPendapatan.setText(Tema.rupiah(ringkas[1]));
            if (rincian.isEmpty()) {
                labelTerlaris.setText("-");
            } else {
                labelTerlaris.setText((String) rincian.get(0)[0]);
            }

            SimpleDateFormat formatWaktu = new SimpleDateFormat("dd/MM HH:mm");
            modelRiwayat.setRowCount(0);
            for (Pesanan p : riwayat) {
                modelRiwayat.addRow(new Object[] {
                    p.getKode(), formatWaktu.format(p.getWaktu()), p.getRingkasan(),
                    Tema.rupiah(p.getTotal()), p.getTeksPembayaran(), p.getTeksStatus()
                });
            }

            modelLaporan.setRowCount(0);
            for (Object[] baris : rincian) {
                modelLaporan.addRow(new Object[] {baris[0], baris[1], Tema.rupiah((int) baris[2])});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + e.getMessage());
        }
    }
}