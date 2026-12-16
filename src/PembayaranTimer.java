import javax.swing.*;

public class PembayaranTimer extends Thread {
    private int sisaDetik;
    private JLabel labelWaktu;
    private Runnable saatHabis;
    private boolean berjalan = true;

    public PembayaranTimer(int sisaDetik, JLabel labelWaktu, Runnable saatHabis) {
        this.sisaDetik = sisaDetik;
        this.labelWaktu = labelWaktu;
        this.saatHabis = saatHabis;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (berjalan && sisaDetik > 0) {
            String teks = String.format("Sisa waktu %02d:%02d", sisaDetik / 60, sisaDetik % 60);
            SwingUtilities.invokeLater(() -> labelWaktu.setText(teks));
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }
            sisaDetik--;
        }
        if (berjalan) {
            SwingUtilities.invokeLater(saatHabis);
        }
    }

    public void hentikan() {
        berjalan = false;
        interrupt();
    }
}
