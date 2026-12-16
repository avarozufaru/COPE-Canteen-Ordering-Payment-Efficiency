import java.sql.Timestamp;
import java.util.ArrayList;

public class Pesanan {
    private int id;
    private String kode;
    private Timestamp waktu;
    private String metodeBayar;
    private String statusBayar;
    private String statusPesanan;
    private int totalTersimpan;
    private String ringkasan;
    private ArrayList<PesananItem> daftarItem = new ArrayList<>();

    public Pesanan() {
    }

    public Pesanan(int id, String kode, Timestamp waktu, int total, String metodeBayar,
                   String statusBayar, String statusPesanan, String ringkasan) {
        this.id = id;
        this.kode = kode;
        this.waktu = waktu;
        this.totalTersimpan = total;
        this.metodeBayar = metodeBayar;
        this.statusBayar = statusBayar;
        this.statusPesanan = statusPesanan;
        this.ringkasan = ringkasan;
    }

    public void tambahItem(Produk produk, int jumlah) {
        for (PesananItem item : daftarItem) {
            if (item.getIdProduk() == produk.getId()) {
                item.setJumlah(item.getJumlah() + jumlah);
                return;
            }
        }
        daftarItem.add(new PesananItem(produk.getId(), produk.getNama(), produk.getHarga(), jumlah));
    }

    public int jumlahProdukDiKeranjang(int idProduk) {
        for (PesananItem item : daftarItem) {
            if (item.getIdProduk() == idProduk) {
                return item.getJumlah();
            }
        }
        return 0;
    }

    public void kurangiItem(int index) {
        PesananItem item = daftarItem.get(index);
        if (item.getJumlah() > 1) {
            item.setJumlah(item.getJumlah() - 1);
        } else {
            daftarItem.remove(index);
        }
    }

    public void hapusItem(int index) {
        daftarItem.remove(index);
    }

    public void kosongkan() {
        daftarItem.clear();
    }

    public boolean isKosong() {
        return daftarItem.isEmpty();
    }

    public int jumlahBarang() {
        int jumlah = 0;
        for (PesananItem item : daftarItem) {
            jumlah += item.getJumlah();
        }
        return jumlah;
    }

    public ArrayList<PesananItem> getDaftarItem() {
        return daftarItem;
    }

    public int getTotal() {
        if (daftarItem.isEmpty()) {
            return totalTersimpan;
        }
        int total = 0;
        for (PesananItem item : daftarItem) {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public Timestamp getWaktu() {
        return waktu;
    }

    public String getStatusPesanan() {
        return statusPesanan;
    }

    public String getRingkasan() {
        return ringkasan;
    }

    public boolean isBelumBayar() {
        return statusBayar.equals("BELUM_BAYAR");
    }

    public String getTeksPembayaran() {
        String metode = "QRIS";
        if (metodeBayar.equals("TUNAI")) {
            metode = "Tunai";
        }
        if (statusBayar.equals("BELUM_BAYAR")) {
            return metode + " - Belum bayar";
        } else if (statusBayar.equals("LUNAS")) {
            return metode + " - Lunas";
        }
        return metode + " - Dibatalkan";
    }

    public String getTeksStatus() {
        if (statusPesanan.equals("MENUNGGU") && statusBayar.equals("BELUM_BAYAR")) {
            return "Menunggu bayar";
        } else if (statusPesanan.equals("MENUNGGU")) {
            return "Dalam antrean";
        } else if (statusPesanan.equals("DIPROSES")) {
            return "Sedang dibuat";
        } else if (statusPesanan.equals("SIAP")) {
            return "Siap diambil";
        } else if (statusPesanan.equals("SELESAI")) {
            return "Selesai";
        }
        return "Dibatalkan";
    }
}
