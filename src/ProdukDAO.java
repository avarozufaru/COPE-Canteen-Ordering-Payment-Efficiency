import java.sql.*;
import java.util.ArrayList;

public class ProdukDAO {

    public ArrayList<Produk> ambilSemua(boolean hanyaAktif) throws SQLException {
        ArrayList<Produk> daftar = new ArrayList<>();
        String sql = "SELECT * FROM produk";
        if (hanyaAktif) {
            sql += " WHERE aktif = 1";
        }
        sql += " ORDER BY FIELD(kategori, 'MAKANAN', 'MINUMAN', 'GORENGAN'), id";

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(buatProduk(rs));
            }
        }
        return daftar;
    }

    private Produk buatProduk(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        int harga = rs.getInt("harga");
        int stok = rs.getInt("stok");
        boolean aktif = rs.getBoolean("aktif");
        String kategori = rs.getString("kategori");

        if (kategori.equals("MAKANAN")) {
            return new ProdukMakanan(id, nama, harga, stok, aktif);
        } else if (kategori.equals("MINUMAN")) {
            return new ProdukMinuman(id, nama, harga, stok, aktif);
        } else {
            return new ProdukGorengan(id, nama, harga, stok, aktif);
        }
    }

    public void tambah(String nama, String kategori, int harga) throws SQLException {
        String sql = "INSERT INTO produk (nama, kategori, harga) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, kategori);
            ps.setInt(3, harga);
            ps.executeUpdate();
        }
    }

    public void ubah(int id, String nama, String kategori, int harga) throws SQLException {
        String sql = "UPDATE produk SET nama = ?, kategori = ?, harga = ? WHERE id = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, kategori);
            ps.setInt(3, harga);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public boolean hapus(int id) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi()) {
            String sqlCek = "SELECT COUNT(*) FROM detail_pesanan WHERE id_produk = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCek)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }
            String sqlHapus = "DELETE FROM produk WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlHapus)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return true;
        }
    }

    public void ubahAktif(int id, boolean aktif) throws SQLException {
        String sql = "UPDATE produk SET aktif = ? WHERE id = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void ubahStok(int id, int stok) throws SQLException {
        String sql = "UPDATE produk SET stok = ? WHERE id = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stok);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
