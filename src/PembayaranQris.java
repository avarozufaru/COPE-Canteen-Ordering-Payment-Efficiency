public class PembayaranQris implements Pembayaran {

    @Override
    public String getMetode() {
        return "QRIS";
    }

    @Override
    public String getNamaTampil() {
        return "QRIS";
    }

    @Override
    public int getBatasMenit() {
        return 3;
    }

    @Override
    public String getStatusAwal() {
        return "LUNAS";
    }

    @Override
    public String getPetunjuk() {
        return "Pindai kode di atas dengan aplikasi e-wallet atau m-banking,<br>"
                + "bayar sesuai total, lalu tekan <b>Sudah Bayar</b>.";
    }
}
