public abstract class Produk {
    private int id;
    private String nama;
    private int harga;
    private int stok;
    private boolean aktif;

    public Produk(int id, String nama, int harga, int stok, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
        this.aktif = aktif;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getHarga() {
        return harga;
    }

    public int getStok() {
        return stok;
    }

    public boolean isAktif() {
        return aktif;
    }

    public boolean isTersedia() {
        return aktif && stok > 0;
    }

    public abstract String getKategori();

    public abstract String getSatuan();
}
