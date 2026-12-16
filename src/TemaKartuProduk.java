import java.awt.*;
import javax.swing.*;

public class TemaKartuProduk extends TemaPanel {
    private Produk produk;
    private JSpinner spinJumlah;
    private TemaTombol tombolTambah;

    public TemaKartuProduk(Produk produk) {
        super(new BorderLayout(0, 10));
        this.produk = produk;
        setPreferredSize(new Dimension(190, 140));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(Tema.label(produk.getNama(), Tema.SUBJUDUL, Tema.TEKS));
        info.add(Tema.label(Tema.rupiah(produk.getHarga()) + " / " + produk.getSatuan(), Tema.TEBAL, Tema.UTAMA));

        JLabel labelStok;
        if (produk.isTersedia()) {
            labelStok = Tema.label("Sisa " + produk.getStok(), Tema.KECIL, Tema.TEKS_PUDAR);
        } else {
            labelStok = Tema.label("Habis", Tema.TEBAL, Tema.BAHAYA);
        }
        info.add(labelStok);
        add(info, BorderLayout.CENTER);

        int maks = Math.max(produk.getStok(), 1);
        spinJumlah = new JSpinner(new SpinnerNumberModel(1, 1, maks, 1));
        spinJumlah.setFont(Tema.BIASA);
        spinJumlah.setPreferredSize(new Dimension(58, 34));

        tombolTambah = new TemaTombol("Tambah");

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        aksi.setOpaque(false);
        aksi.add(spinJumlah);
        aksi.add(tombolTambah);
        add(aksi, BorderLayout.SOUTH);

        if (!produk.isTersedia()) {
            spinJumlah.setEnabled(false);
            tombolTambah.setEnabled(false);
        }
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return (int) spinJumlah.getValue();
    }

    public void resetJumlah() {
        spinJumlah.setValue(1);
    }

    public TemaTombol getTombolTambah() {
        return tombolTambah;
    }
}
