public class ProdukMakanan extends Produk {

    public ProdukMakanan(int id, String nama, int harga, int stok, boolean aktif) {
        super(id, nama, harga, stok, aktif);
    }

    @Override
    public String getKategori() {
        return "MAKANAN";
    }

    @Override
    public String getSatuan() {
        return "porsi";
    }
}
