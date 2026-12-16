public class ProdukMinuman extends Produk {

    public ProdukMinuman(int id, String nama, int harga, int stok, boolean aktif) {
        super(id, nama, harga, stok, aktif);
    }

    @Override
    public String getKategori() {
        return "MINUMAN";
    }

    @Override
    public String getSatuan() {
        if (getNama().toLowerCase().contains("botol") || getNama().toLowerCase().contains("mineral")) {
            return "botol";
        }
        return "gelas";
    }
}
