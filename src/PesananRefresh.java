public class PesananRefresh extends Thread {
    private Runnable tugas;
    private int jedaMilidetik;
    private boolean berjalan = true;

    public PesananRefresh(Runnable tugas, int jedaMilidetik) {
        this.tugas = tugas;
        this.jedaMilidetik = jedaMilidetik;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (berjalan) {
            tugas.run();
            try {
                Thread.sleep(jedaMilidetik);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void hentikan() {
        berjalan = false;
        interrupt();
    }
}
