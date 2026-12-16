public class ProdukGorengan extends Produk {

    public ProdukGorengan(int id, String nama, int harga, int stok, boolean aktif) {
        super(id, nama, harga, stok, aktif);
    }

    @Override
    public String getKategori() {
        return "GORENGAN";
    }

    @Override
    public String getSatuan() {
        return "biji";
    }
}
