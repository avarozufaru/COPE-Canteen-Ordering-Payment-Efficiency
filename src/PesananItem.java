public class PesananItem {
    private int idProduk;
    private String namaProduk;
    private int hargaSatuan;
    private int jumlah;

    public PesananItem(int idProduk, String namaProduk, int hargaSatuan, int jumlah) {
        this.idProduk = idProduk;
        this.namaProduk = namaProduk;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
    }

    public int getIdProduk() {
        return idProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public int getHargaSatuan() {
        return hargaSatuan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public int getSubtotal() {
        return hargaSatuan * jumlah;
    }
}
