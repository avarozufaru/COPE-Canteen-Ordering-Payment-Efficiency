public class PembayaranTunai implements Pembayaran {

    @Override
    public String getMetode() {
        return "TUNAI";
    }

    @Override
    public String getNamaTampil() {
        return "Tunai (Cash)";
    }

    @Override
    public int getBatasMenit() {
        return 5;
    }

    @Override
    public String getStatusAwal() {
        return "BELUM_BAYAR";
    }

    @Override
    public String getPetunjuk() {
        return "Datang ke tempat pembayaran, sebutkan kode dan nominal di atas,<br>" + "lalu tunggu pesananmu dipanggil.";
    }
}
