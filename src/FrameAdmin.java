import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.*;

public class FrameAdmin extends JFrame {
    private ProdukDAO produkDAO = new ProdukDAO();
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

}