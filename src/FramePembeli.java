import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.*;

public class FramePembeli extends JFrame {
    private ProdukDAO produkDAO = new ProdukDAO();
    private PesananDAO pesananDAO = new PesananDAO();
    private Pesanan keranjang = new Pesanan();

    private JTabbedPane tab;
    private JPanel panelMenu;
    private JLabel labelInfoMenu;

    private DefaultTableModel modelKeranjang;
    private JTable tabelKeranjang;
    private JLabel labelTotal;
    private JRadioButton pilihQris;
    private JRadioButton pilihTunai;

    private DefaultListModel<String> modelDisiapkan;
    private DefaultListModel<String> modelSiap;
    private JLabel labelInfoAntrean;

    private PesananRefresh refresh;
    private FrameLogin frameLogin;

    public FramePembeli() {
        super("COPE - Kantin Teknik");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 820);
        setMinimumSize(new Dimension(460, 700));
        setLocationRelativeTo(null);

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(Tema.LATAR);
        isi.add(Tema.header("Mau makan apa hari ini?", "Kantin Fakultas Teknik Unram", null), BorderLayout.NORTH);

        tab = new JTabbedPane();
        tab.setFont(Tema.TEBAL);
        tab.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        tab.addTab("Menu", buatTabMenu());
        tab.addTab("Keranjang", buatTabKeranjang());
        tab.addTab("Antrean", buatTabAntrean());
        tab.addChangeListener(e -> {
            if (tab.getSelectedIndex() == 0) {
                muatMenu();
            }
        });
        isi.add(tab, BorderLayout.CENTER);
        isi.add(buatFooter(), BorderLayout.SOUTH);
        setContentPane(isi);

        muatMenu();
        perbaruiKeranjang();

        refresh = new PesananRefresh(() -> muatAntrean(), 3000);
        refresh.start();
    }

    private JPanel buatTabMenu() {
        JPanel tabMenu = new JPanel(new BorderLayout(0, 8));
        tabMenu.setBackground(Tema.LATAR);
        tabMenu.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        labelInfoMenu = Tema.label(" ", Tema.BIASA, Tema.TEKS_PUDAR);
        tabMenu.add(labelInfoMenu, BorderLayout.NORTH);

        panelMenu = new JPanel();
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setBackground(Tema.LATAR);
        panelMenu.setBorder(BorderFactory.createEmptyBorder(0, 2, 12, 8));

        JScrollPane gulir = Tema.gulir(panelMenu);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(Tema.LATAR);
        tabMenu.add(gulir, BorderLayout.CENTER);
        return tabMenu;
    }

    private void muatMenu() {
        try {
            ArrayList<Produk> daftar = produkDAO.ambilSemua(true);
            panelMenu.removeAll();
            tambahBagianMenu("Makanan", "MAKANAN", daftar);
            tambahBagianMenu("Minuman", "MINUMAN", daftar);
            tambahBagianMenu("Gorengan", "GORENGAN", daftar);
            panelMenu.revalidate();
            panelMenu.repaint();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat menu: " + e.getMessage());
        }
    }

    private void tambahBagianMenu(String judul, String kategori, ArrayList<Produk> daftar) {
        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 12));
        grid.setOpaque(false);
        int jumlah = 0;
        for (Produk p : daftar) {
            if (p.getKategori().equals(kategori)) {
                TemaKartuProduk kartu = new TemaKartuProduk(p);
                kartu.getTombolTambah().addActionListener(e -> tambahKeKeranjang(kartu));
                grid.add(kartu);
                jumlah++;
            }
        }
        if (jumlah == 0) {
            return;
        }

        JLabel labelJudul = Tema.label(judul, Tema.JUDUL, Tema.TEKS);
        labelJudul.setBorder(BorderFactory.createEmptyBorder(10, 2, 8, 0));
        labelJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, grid.getPreferredSize().height));

        panelMenu.add(labelJudul);
        panelMenu.add(grid);
        panelMenu.add(Box.createVerticalStrut(6));
    }

    private void tambahKeKeranjang(TemaKartuProduk kartu) {
        Produk produk = kartu.getProduk();
        int jumlah = kartu.getJumlah();
        int sudahAda = keranjang.jumlahProdukDiKeranjang(produk.getId());

        if (sudahAda + jumlah > produk.getStok()) {
            JOptionPane.showMessageDialog(this, "Stok " + produk.getNama() + " tinggal " + produk.getStok() + ".");
            return;
        }
        keranjang.tambahItem(produk, jumlah);
        kartu.resetJumlah();
        perbaruiKeranjang();
        labelInfoMenu.setText(produk.getNama() + " x" + jumlah + " masuk keranjang.");
    }

    private JPanel buatTabKeranjang() {
        JPanel tabKeranjang = new JPanel(new BorderLayout(0, 12));
        tabKeranjang.setBackground(Tema.LATAR);
        tabKeranjang.setBorder(BorderFactory.createEmptyBorder(10, 4, 8, 4));

        TemaPanel kartuIsi = new TemaPanel(new BorderLayout(0, 10));
        kartuIsi.add(Tema.label("Pesananmu", Tema.SUBJUDUL, Tema.TEKS), BorderLayout.NORTH);

        modelKeranjang = new DefaultTableModel(new String[] {"Menu", "Jumlah", "Subtotal"}, 0);
        tabelKeranjang = new JTable(modelKeranjang);
        Tema.gayaTabel(tabelKeranjang);
        tabelKeranjang.getColumnModel().getColumn(0).setPreferredWidth(190);
        kartuIsi.add(Tema.gulir(tabelKeranjang), BorderLayout.CENTER);

        TemaTombol tombolKurangi = new TemaTombol("Kurangi 1", Tema.NETRAL);
        TemaTombol tombolHapus = new TemaTombol("Hapus", Tema.BAHAYA);
        TemaTombol tombolKosongkan = new TemaTombol("Kosongkan", Tema.BAHAYA);
        JPanel aksi = new JPanel(new GridLayout(1, 3, 8, 0));
        aksi.setOpaque(false);
        aksi.add(tombolKurangi);
        aksi.add(tombolHapus);
        aksi.add(tombolKosongkan);
        kartuIsi.add(aksi, BorderLayout.SOUTH);

        tombolKurangi.addActionListener(e -> {
            int baris = tabelKeranjang.getSelectedRow();
            if (baris == -1) {
                JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
                return;
            }
            keranjang.kurangiItem(baris);
            perbaruiKeranjang();
        });
        tombolHapus.addActionListener(e -> {
            int baris = tabelKeranjang.getSelectedRow();
            if (baris == -1) {
                JOptionPane.showMessageDialog(this, "Pilih menu di tabel terlebih dahulu.");
                return;
            }
            keranjang.hapusItem(baris);
            perbaruiKeranjang();
        });
        tombolKosongkan.addActionListener(e -> {
            if (keranjang.isKosong()) {
                return;
            }
            int jawab = JOptionPane.showConfirmDialog(this, "Kosongkan semua isi keranjang?",
                    "Kosongkan Keranjang", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (jawab == JOptionPane.YES_OPTION) {
                keranjang.kosongkan();
                perbaruiKeranjang();
            }
        });

        TemaPanel kartuBayar = new TemaPanel(new GridLayout(0, 1, 0, 6));
        JPanel barisTotal = new JPanel(new BorderLayout());
        barisTotal.setOpaque(false);
        barisTotal.add(Tema.label("Total", Tema.SUBJUDUL, Tema.TEKS_PUDAR), BorderLayout.WEST);
        labelTotal = Tema.label(Tema.rupiah(0), Tema.JUDUL, Tema.UTAMA);
        barisTotal.add(labelTotal, BorderLayout.EAST);
        kartuBayar.add(barisTotal);

        pilihQris = new JRadioButton("QRIS", true);
        pilihTunai = new JRadioButton("Tunai (Cash)");
        ButtonGroup grup = new ButtonGroup();
        grup.add(pilihQris);
        grup.add(pilihTunai);
        JPanel barisMetode = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisMetode.setOpaque(false);
        barisMetode.add(Tema.label("Bayar dengan   ", Tema.TEBAL, Tema.TEKS));
        pilihQris.setFont(Tema.BIASA);
        pilihQris.setOpaque(false);
        pilihTunai.setFont(Tema.BIASA);
        pilihTunai.setOpaque(false);
        barisMetode.add(pilihQris);
        barisMetode.add(pilihTunai);
        kartuBayar.add(barisMetode);

        TemaTombol tombolPesan = new TemaTombol("Pesan Sekarang");
        tombolPesan.addActionListener(e -> pesanSekarang());
        kartuBayar.add(tombolPesan);

        tabKeranjang.add(kartuIsi, BorderLayout.CENTER);
        tabKeranjang.add(kartuBayar, BorderLayout.SOUTH);
        return tabKeranjang;
    }

    private void perbaruiKeranjang() {
        modelKeranjang.setRowCount(0);
        for (PesananItem item : keranjang.getDaftarItem()) {
            modelKeranjang.addRow(new Object[] {
                item.getNamaProduk(), item.getJumlah(), Tema.rupiah(item.getSubtotal())
            });
        }
        labelTotal.setText(Tema.rupiah(keranjang.getTotal()));
        int jumlah = keranjang.jumlahBarang();
        if (jumlah == 0) {
            tab.setTitleAt(1, "Keranjang");
        } else {
            tab.setTitleAt(1, "Keranjang (" + jumlah + ")");
        }
    }

    private void pesanSekarang() {
        if (keranjang.isKosong()) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong.");
            return;
        }
        if (pilihQris.isSelected()) {
            bayarQris(new PembayaranQris());
        } else {
            bayarTunai(new PembayaranTunai());
        }
    }

    private void bayarQris(Pembayaran pembayaran) {
        JDialog dialog = new JDialog(this, "Bayar dengan QRIS", true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBackground(Tema.KARTU);
        isi.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel atas = new JPanel(new GridLayout(0, 1));
        atas.setOpaque(false);
        atas.add(Tema.label("Total bayar", Tema.BIASA, Tema.TEKS_PUDAR));
        atas.add(Tema.label(Tema.rupiah(keranjang.getTotal()), Tema.JUDUL_BESAR, Tema.UTAMA));
        isi.add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tengah.setOpaque(false);
        tengah.add(new TemaQris(System.currentTimeMillis()));
        isi.add(tengah, BorderLayout.CENTER);

        JLabel labelWaktu = Tema.label(" ", Tema.TEBAL, Tema.BAHAYA);
        TemaTombol tombolBatal = new TemaTombol("Batalkan", Tema.BAHAYA);
        TemaTombol tombolSudah = new TemaTombol("Sudah Bayar", Tema.SUKSES);
        JPanel barisTombol = new JPanel(new GridLayout(1, 2, 10, 0));
        barisTombol.setOpaque(false);
        barisTombol.add(tombolBatal);
        barisTombol.add(tombolSudah);

        JPanel bawah = new JPanel(new GridLayout(0, 1, 0, 8));
        bawah.setOpaque(false);
        bawah.add(Tema.label("<html>" + pembayaran.getPetunjuk() + "</html>", Tema.BIASA, Tema.TEKS));
        bawah.add(labelWaktu);
        bawah.add(barisTombol);
        isi.add(bawah, BorderLayout.SOUTH);

        dialog.setContentPane(isi);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        PembayaranTimer timer = new PembayaranTimer(pembayaran.getBatasMenit() * 60, labelWaktu, () -> {
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "Waktu pembayaran habis, pesanan tidak dibuat.\n"
                    + "Isi keranjangmu masih tersimpan.", "Waktu Habis", JOptionPane.INFORMATION_MESSAGE);
        });

        tombolSudah.addActionListener(e -> {
            int jawab = JOptionPane.showConfirmDialog(dialog,
                    "Pastikan pembayaran di aplikasimu sudah berhasil.\nLanjutkan?",
                    "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION || !dialog.isDisplayable()) {
                return;
            }
            timer.hentikan();
            dialog.dispose();
            simpanPesanan(pembayaran);
        });
        tombolBatal.addActionListener(e -> batalkanQris(dialog, timer));
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                batalkanQris(dialog, timer);
            }
        });

        timer.start();
        dialog.setVisible(true);
    }

    private void batalkanQris(JDialog dialog, PembayaranTimer timer) {
        int jawab = JOptionPane.showConfirmDialog(dialog, "Batalkan pembayaran? Pesanan tidak akan dibuat.",
                "Batalkan Pembayaran", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (jawab == JOptionPane.YES_OPTION && dialog.isDisplayable()) {
            timer.hentikan();
            dialog.dispose();
        }
    }

    private void bayarTunai(Pembayaran pembayaran) {
        int jawab = JOptionPane.showConfirmDialog(this,
                "Total " + Tema.rupiah(keranjang.getTotal()) + " dibayar tunai ke penjual.\n"
                + "Kamu punya waktu " + pembayaran.getBatasMenit() + " menit untuk membayar.\n\n"
                + "Buat pesanan sekarang?",
                "Bayar Tunai", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            simpanPesanan(pembayaran);
        }
    }

    private void simpanPesanan(Pembayaran pembayaran) {
        try {
            pesananDAO.simpan(keranjang, pembayaran);
            Pesanan tersimpan = keranjang;
            keranjang = new Pesanan();
            perbaruiKeranjang();
            tampilkanKode(tersimpan, pembayaran);
            tab.setSelectedIndex(0);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Pesanan gagal dibuat.\n" + e.getMessage(),
                    "Gagal", JOptionPane.WARNING_MESSAGE);
            muatMenu();
        }
    }

    private void tampilkanKode(Pesanan pesanan, Pembayaran pembayaran) {
        JDialog dialog = new JDialog(this, "Kode Pesanan", true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Tema.KARTU);
        isi.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        boolean belumBayar = pembayaran.getStatusAwal().equals("BELUM_BAYAR");
        if (belumBayar) {
            tambahTengah(isi, Tema.label("Pesanan dibuat, segera bayar", Tema.SUBJUDUL, Tema.UTAMA_GELAP));
        } else {
            tambahTengah(isi, Tema.label("Pembayaran berhasil", Tema.SUBJUDUL, Tema.SUKSES));
        }
        isi.add(Box.createVerticalStrut(12));
        tambahTengah(isi, Tema.label("Kode pesananmu", Tema.BIASA, Tema.TEKS_PUDAR));
        tambahTengah(isi, Tema.label(pesanan.getKode(), Tema.JUMBO, Tema.UTAMA));
        isi.add(Box.createVerticalStrut(10));

        for (PesananItem item : pesanan.getDaftarItem()) {
            tambahTengah(isi, Tema.label(item.getNamaProduk() + " x" + item.getJumlah(), Tema.BIASA, Tema.TEKS));
        }
        tambahTengah(isi, Tema.label("Total " + Tema.rupiah(pesanan.getTotal()) + " - "
                + pembayaran.getNamaTampil(), Tema.TEBAL, Tema.TEKS));
        isi.add(Box.createVerticalStrut(14));

        String pesan;
        if (belumBayar) {
            String jamBatas = new SimpleDateFormat("HH:mm")
                    .format(new Date(System.currentTimeMillis() + pembayaran.getBatasMenit() * 60000L));
            pesan = pembayaran.getPetunjuk() + "<br><br><b>Bayar sebelum pukul " + jamBatas + "</b>, lewat dari itu pesanan batal otomatis.";
        } else {
            pesan = "Pesananmu sudah masuk antrean.<br>"
                    + "Ambil saat kodemu muncul di kolom <b>Siap Diambil</b> pada tab Antrean.";
        }
        pesan = "<html><center>" + pesan + "</center></html>";
        JLabel labelPesan = Tema.label(pesan, Tema.BIASA, Tema.TEKS);
        labelPesan.setHorizontalAlignment(SwingConstants.CENTER);
        tambahTengah(isi, labelPesan);
        isi.add(Box.createVerticalStrut(16));

        JCheckBox cekIngat = new JCheckBox("Saya sudah mengingat kode " + pesanan.getKode());
        cekIngat.setFont(Tema.TEBAL);
        cekIngat.setOpaque(false);
        tambahTengah(isi, cekIngat);
        isi.add(Box.createVerticalStrut(10));

        TemaTombol tombolSelesai = new TemaTombol("Selesai");
        tombolSelesai.setEnabled(false);
        tombolSelesai.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tambahTengah(isi, tombolSelesai);

        cekIngat.addActionListener(e -> tombolSelesai.setEnabled(cekIngat.isSelected()));
        tombolSelesai.addActionListener(e -> dialog.dispose());
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                JOptionPane.showMessageDialog(dialog, "Pastikan kamu sudah mengingat kode " + pesanan.getKode()
                        + ",\nlalu centang kotak di bawahnya dan tekan Selesai.");
            }
        });

        dialog.setContentPane(isi);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void tambahTengah(JPanel panel, JComponent komponen) {
        komponen.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(komponen);
    }

    private JPanel buatTabAntrean() {
        JPanel tabAntrean = new JPanel(new BorderLayout(0, 10));
        tabAntrean.setBackground(Tema.LATAR);
        tabAntrean.setBorder(BorderFactory.createEmptyBorder(10, 4, 8, 4));

        modelDisiapkan = new DefaultListModel<>();
        modelSiap = new DefaultListModel<>();
        JPanel kolom = new JPanel(new GridLayout(1, 2, 12, 0));
        kolom.setOpaque(false);
        kolom.add(buatKolomAntrean("Sedang Disiapkan", modelDisiapkan, Tema.INFO));
        kolom.add(buatKolomAntrean("Siap Diambil", modelSiap, Tema.SUKSES));
        tabAntrean.add(kolom, BorderLayout.CENTER);

        labelInfoAntrean = Tema.label(" ", Tema.KECIL, Tema.TEKS_PUDAR);
        tabAntrean.add(labelInfoAntrean, BorderLayout.SOUTH);
        return tabAntrean;
    }

    private JPanel buatKolomAntrean(String judul, DefaultListModel<String> model, Color warna) {
        TemaPanel kartu = new TemaPanel(new BorderLayout(0, 10));
        JLabel labelJudul = Tema.label(judul, Tema.SUBJUDUL, warna);
        labelJudul.setHorizontalAlignment(SwingConstants.CENTER);
        kartu.add(labelJudul, BorderLayout.NORTH);

        JList<String> daftar = new JList<>(model);
        daftar.setFont(new Font("Segoe UI", Font.BOLD, 28));
        daftar.setForeground(warna);
        daftar.setFixedCellHeight(46);
        daftar.setFocusable(false);
        daftar.setSelectionBackground(Tema.KARTU);
        daftar.setSelectionForeground(warna);
        DefaultListCellRenderer renderer = (DefaultListCellRenderer) daftar.getCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);

        JScrollPane gulir = Tema.gulir(daftar);
        gulir.setBorder(null);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    private void muatAntrean() {
        try {
            pesananDAO.batalkanKedaluwarsa();
            ArrayList<Pesanan> daftar = pesananDAO.ambilPapanAntrean();
            SwingUtilities.invokeLater(() -> tampilkanAntrean(daftar));
        } catch (SQLException e) {
            SwingUtilities.invokeLater(() -> labelInfoAntrean.setText("Gagal memuat antrean: " + e.getMessage()));
        }
    }

    private void tampilkanAntrean(ArrayList<Pesanan> daftar) {
        modelDisiapkan.clear();
        modelSiap.clear();
        for (Pesanan p : daftar) {
            if (p.getStatusPesanan().equals("SIAP")) {
                modelSiap.addElement(p.getKode());
            } else {
                modelDisiapkan.addElement(p.getKode());
            }
        }
        labelInfoAntrean.setText("Diperbarui " + new SimpleDateFormat("HH:mm:ss").format(new Date()));
    }

    private JLabel buatFooter() {
        JLabel footer = Tema.label("Terima kasih sudah jajan di Kantin Teknik", Tema.KECIL, Tema.TEKS_PUDAR);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 10, 0));
        footer.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 3) {
                    bukaLoginStaf();
                }
            }
        });
        return footer;
    }

    private void bukaLoginStaf() {
        if (frameLogin == null || !frameLogin.isDisplayable()) {
            frameLogin = new FrameLogin();
        }
        frameLogin.setVisible(true);
        frameLogin.toFront();
    }
}
