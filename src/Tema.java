import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class Tema {

    public static final Color UTAMA = new Color(232, 98, 44);
    public static final Color UTAMA_GELAP = new Color(196, 74, 26);
    public static final Color UTAMA_MUDA = new Color(253, 236, 226);
    public static final Color LATAR = new Color(247, 244, 239);
    public static final Color KARTU = Color.WHITE;
    public static final Color GARIS = new Color(229, 224, 216);
    public static final Color TEKS = new Color(43, 43, 43);
    public static final Color TEKS_PUDAR = new Color(125, 120, 112);
    public static final Color SUKSES = new Color(46, 139, 87);
    public static final Color BAHAYA = new Color(200, 60, 60);
    public static final Color INFO = new Color(52, 110, 190);
    public static final Color NETRAL = new Color(110, 110, 110);

    public static final Font JUMBO = new Font("Segoe UI", Font.BOLD, 54);
    public static final Font JUDUL_BESAR = new Font("Segoe UI", Font.BOLD, 34);
    public static final Font JUDUL = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SUBJUDUL = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font BIASA = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font TEBAL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font KECIL = new Font("Segoe UI", Font.PLAIN, 11);

    public static String rupiah(int nilai) {
        return "Rp" + String.format("%,d", nilai).replace(',', '.');
    }

    public static JLabel label(String teks, Font font, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(font);
        label.setForeground(warna);
        return label;
    }

    public static JTextField field(int kolom) {
        JTextField field = new JTextField(kolom);
        gayaField(field);
        return field;
    }

    public static void gayaField(JTextField field) {
        field.setFont(BIASA);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GARIS, 1), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    public static JPanel header(String judul, String keterangan, JButton tombolKanan) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UTAMA);
        bar.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(label(judul, JUDUL, Color.WHITE));
        kiri.add(label(keterangan, BIASA, new Color(255, 230, 215)));
        bar.add(kiri, BorderLayout.WEST);

        if (tombolKanan != null) {
            JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            kanan.setOpaque(false);
            kanan.add(tombolKanan);
            bar.add(kanan, BorderLayout.EAST);
        }
        return bar;
    }

    public static void gayaTabel(JTable tabel) {
        tabel.setFont(BIASA);
        tabel.setRowHeight(30);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(GARIS);
        tabel.setSelectionBackground(UTAMA_MUDA);
        tabel.setSelectionForeground(TEKS);
        tabel.setFillsViewportHeight(true);
        tabel.setDefaultEditor(Object.class, null);

        JTableHeader kepala = tabel.getTableHeader();
        kepala.setFont(TEBAL);
        kepala.setBackground(new Color(240, 235, 228));
        kepala.setForeground(TEKS);
        kepala.setPreferredSize(new Dimension(0, 32));
        kepala.setReorderingAllowed(false);
    }

    public static JScrollPane gulir(Component isi) {
        JScrollPane gulir = new JScrollPane(isi);
        gulir.setBorder(BorderFactory.createLineBorder(GARIS));
        gulir.getViewport().setBackground(KARTU);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        return gulir;
    }

    public static void sembunyikanKolom(JTable tabel, int indeksKolom) {
        tabel.removeColumn(tabel.getColumnModel().getColumn(indeksKolom));
    }

    public static void pilihUlang(JTable tabel, int idDipilih) {
        TableModel model = tabel.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            if ((int) model.getValueAt(i, 0) == idDipilih) {
                tabel.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    public static int idTerpilih(JTable tabel) {
        int baris = tabel.getSelectedRow();
        if (baris == -1) {
            return -1;
        }
        return (int) tabel.getModel().getValueAt(baris, 0);
    }

    public static DefaultTableCellRenderer rendererStatus() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih, boolean fokus, int baris, int kolom) {
                Component c = super.getTableCellRendererComponent(tabel, nilai, dipilih, fokus, baris, kolom);
                String teks = String.valueOf(nilai);
                setFont(TEBAL);
                if (teks.contains("Belum bayar")) {
                    c.setForeground(BAHAYA);
                } else if (teks.contains("Dibatalkan")) {
                    c.setForeground(TEKS_PUDAR);
                } else if (teks.contains("Lunas") || teks.equals("Siap diambil") || teks.equals("Selesai")) {
                    c.setForeground(SUKSES);
                } else if (teks.equals("Sedang dibuat")) {
                    c.setForeground(INFO);
                } else {
                    c.setForeground(UTAMA_GELAP);
                }
                return c;
            }
        };
    }
}