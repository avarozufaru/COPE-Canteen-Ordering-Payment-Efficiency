import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.*;

public class FramePembeli extends JFrame {
    private ProdukDAO produkDAO = new ProdukDAO();
    private Pesanan keranjang = new Pesanan();

    private JTabbedPane tab;
    private JPanel panelMenu;
    private JLabel labelInfoMenu;

    private DefaultTableModel modelKeranjang;
    private JTable tabelKeranjang;
    private JLabel labelTotal;
    private JRadioButton pilihQris;
    private JRadioButton pilihTunai;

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
        tab.addChangeListener(e -> {
            if (tab.getSelectedIndex() == 0) {
                muatMenu();
            }
        });
        isi.add(tab, BorderLayout.CENTER);
        setContentPane(isi);

        muatMenu();
        perbaruiKeranjang();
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

}
