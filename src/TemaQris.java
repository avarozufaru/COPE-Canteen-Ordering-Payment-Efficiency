import java.awt.*;
import java.util.Random;
import javax.swing.*;

public class TemaQris extends JPanel {
    private static final int KOTAK = 25;
    private static final int UKURAN_MODUL = 7;
    private long bibit;

    public TemaQris(long bibit) {
        this.bibit = bibit;
        int sisi = KOTAK * UKURAN_MODUL + 24;
        setPreferredSize(new Dimension(sisi, sisi + 24));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int awalX = 12;
        int awalY = 30;

        String judul = "Scan QRIS";
        g2.setColor(Tema.UTAMA_GELAP);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        int judulX = (getWidth() - g2.getFontMetrics().stringWidth(judul)) / 2;
        g2.drawString(judul, judulX, 20);

        Random acak = new Random(bibit);
        g2.setColor(Color.BLACK);
        for (int baris = 0; baris < KOTAK; baris++) {
            for (int kolom = 0; kolom < KOTAK; kolom++) {
                if (acak.nextBoolean()) {
                    g2.fillRect(awalX + kolom * UKURAN_MODUL, awalY + baris * UKURAN_MODUL,
                            UKURAN_MODUL, UKURAN_MODUL);
                }
            }
        }

        gambarPenanda(g2, awalX, awalY);
        gambarPenanda(g2, awalX + (KOTAK - 7) * UKURAN_MODUL, awalY);
        gambarPenanda(g2, awalX, awalY + (KOTAK - 7) * UKURAN_MODUL);
    }

    private void gambarPenanda(Graphics2D g2, int x, int y) {
        int m = UKURAN_MODUL;
        g2.setColor(Color.WHITE);
        g2.fillRect(x - m, y - m, 9 * m, 9 * m);
        g2.setColor(Color.BLACK);
        g2.fillRect(x, y, 7 * m, 7 * m);
        g2.setColor(Color.WHITE);
        g2.fillRect(x + m, y + m, 5 * m, 5 * m);
        g2.setColor(Color.BLACK);
        g2.fillRect(x + 2 * m, y + 2 * m, 3 * m, 3 * m);
    }
}

