import java.sql.*;
import java.util.ArrayList;

public class PesananDAO {

    private static final String SELECT_PESANAN =
        "SELECT p.*, GROUP_CONCAT(CONCAT(pr.nama, ' x', d.jumlah) ORDER BY d.id SEPARATOR ', ') AS ringkasan "
        + "FROM pesanan p "
        + "JOIN detail_pesanan d ON d.id_pesanan = p.id "
        + "JOIN produk pr ON pr.id = d.id_produk ";

    public void simpan(Pesanan keranjang, Pembayaran pembayaran) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                String sqlStok = "UPDATE produk SET stok = stok - ? WHERE id = ? AND aktif = 1 AND stok >= ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                    for (PesananItem item : keranjang.getDaftarItem()) {
                        ps.setInt(1, item.getJumlah());
                        ps.setInt(2, item.getIdProduk());
                        ps.setInt(3, item.getJumlah());
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Stok " + item.getNamaProduk() + " tidak mencukupi.");
                        }
                    }
                }

                String kode;
                String sqlHitung = "SELECT COUNT(*), MONTH(CURDATE()) FROM pesanan WHERE DATE(waktu) = CURDATE()";
                try (PreparedStatement ps = conn.prepareStatement(sqlHitung);
                     ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    char hurufBulan = (char) ('A' + rs.getInt(2) - 1);
                    kode = String.format("%c-%03d", hurufBulan, rs.getInt(1) + 1);
                }

                String batas = "NULL";
                if (pembayaran.getStatusAwal().equals("BELUM_BAYAR")) {
                    batas = "NOW() + INTERVAL " + pembayaran.getBatasMenit() + " MINUTE";
                }
                String sqlPesanan = "INSERT INTO pesanan (kode, total, metode_bayar, status_bayar, batas_bayar) "
                        + "VALUES (?, ?, ?, ?, " + batas + ")";
                int idPesanan;
                try (PreparedStatement ps = conn.prepareStatement(sqlPesanan, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, kode);
                    ps.setInt(2, keranjang.getTotal());
                    ps.setString(3, pembayaran.getMetode());
                    ps.setString(4, pembayaran.getStatusAwal());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idPesanan = rs.getInt(1);
                    }
                }

                String sqlDetail = "INSERT INTO detail_pesanan (id_pesanan, id_produk, jumlah, harga_satuan) "
                        + "VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                    for (PesananItem item : keranjang.getDaftarItem()) {
                        ps.setInt(1, idPesanan);
                        ps.setInt(2, item.getIdProduk());
                        ps.setInt(3, item.getJumlah());
                        ps.setInt(4, item.getHargaSatuan());
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                keranjang.setId(idPesanan);
                keranjang.setKode(kode);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public ArrayList<Pesanan> ambilPapanAntrean() throws SQLException {
        String sql = SELECT_PESANAN
                + "WHERE p.status_bayar = 'LUNAS' AND p.status_pesanan IN ('MENUNGGU', 'DIPROSES', 'SIAP') "
                + "AND DATE(p.waktu) = CURDATE() "
                + "GROUP BY p.id ORDER BY p.waktu ASC, p.id ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return bacaDaftar(ps);
        }
    }

    public ArrayList<Pesanan> ambilAntrean() throws SQLException {
        String sql = SELECT_PESANAN
                + "WHERE p.status_bayar <> 'DIBATALKAN' AND p.status_pesanan IN ('MENUNGGU', 'DIPROSES', 'SIAP') "
                + "GROUP BY p.id ORDER BY p.waktu ASC, p.id ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return bacaDaftar(ps);
        }
    }

    public boolean terimaTunai(int idPesanan) throws SQLException {
        String sql = "UPDATE pesanan SET status_bayar = 'LUNAS', status_pesanan = 'DIPROSES', batas_bayar = NULL "
                + "WHERE id = ? AND status_bayar = 'BELUM_BAYAR'";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPesanan);
            return ps.executeUpdate() > 0;
        }
    }

    public void ubahStatus(int idPesanan, String statusLama, String statusBaru) throws SQLException {
        String sql = "UPDATE pesanan SET status_pesanan = ? "
                + "WHERE id = ? AND status_pesanan = ? AND status_bayar = 'LUNAS'";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idPesanan);
            ps.setString(3, statusLama);
            ps.executeUpdate();
        }
    }

    public void batalkan(int idPesanan) throws SQLException {
        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false);
            try {
                String sqlBatal = "UPDATE pesanan SET status_bayar = 'DIBATALKAN', status_pesanan = 'DIBATALKAN', "
                        + "batas_bayar = NULL WHERE id = ? AND status_bayar = 'BELUM_BAYAR'";
                int berubah;
                try (PreparedStatement ps = conn.prepareStatement(sqlBatal)) {
                    ps.setInt(1, idPesanan);
                    berubah = ps.executeUpdate();
                }

                if (berubah > 0) {
                    String sqlStok = "UPDATE produk pr JOIN detail_pesanan d ON d.id_produk = pr.id "
                            + "SET pr.stok = pr.stok + d.jumlah WHERE d.id_pesanan = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlStok)) {
                        ps.setInt(1, idPesanan);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void batalkanKedaluwarsa() throws SQLException {
        ArrayList<Integer> daftarId = new ArrayList<>();
        String sql = "SELECT id FROM pesanan WHERE status_bayar = 'BELUM_BAYAR' AND batas_bayar < NOW()";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftarId.add(rs.getInt("id"));
            }
        }
        for (int id : daftarId) {
            batalkan(id);
        }
    }

    public ArrayList<Pesanan> ambilRiwayat(String periode) throws SQLException {
        String sql = SELECT_PESANAN
                + "WHERE DATE_FORMAT(p.waktu, '%Y-%m-%d') LIKE ? "
                + "GROUP BY p.id ORDER BY p.waktu DESC, p.id DESC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, periode + "%");
            return bacaDaftar(ps);
        }
    }

    public ArrayList<Object[]> ambilLaporanProduk(String periode) throws SQLException {
        ArrayList<Object[]> hasil = new ArrayList<>();
        String sql = "SELECT pr.nama, SUM(d.jumlah) AS terjual, "
                + "SUM(d.jumlah * d.harga_satuan) AS pendapatan "
                + "FROM detail_pesanan d "
                + "JOIN pesanan p ON p.id = d.id_pesanan "
                + "JOIN produk pr ON pr.id = d.id_produk "
                + "WHERE p.status_bayar = 'LUNAS' AND DATE_FORMAT(p.waktu, '%Y-%m-%d') LIKE ? "
                + "GROUP BY pr.id, pr.nama "
                + "ORDER BY terjual DESC, pr.nama";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, periode + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Object[] {
                        rs.getString("nama"),
                        rs.getInt("terjual"),
                        rs.getInt("pendapatan")
                    });
                }
            }
        }
        return hasil;
    }

    public int[] ambilRingkasan(String periode) throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(total), 0) FROM pesanan "
                + "WHERE status_bayar = 'LUNAS' AND DATE_FORMAT(waktu, '%Y-%m-%d') LIKE ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, periode + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new int[] {rs.getInt(1), rs.getInt(2)};
            }
        }
    }

    private ArrayList<Pesanan> bacaDaftar(PreparedStatement ps) throws SQLException {
        ArrayList<Pesanan> daftar = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Pesanan(
                    rs.getInt("id"),
                    rs.getString("kode"),
                    rs.getTimestamp("waktu"),
                    rs.getInt("total"),
                    rs.getString("metode_bayar"),
                    rs.getString("status_bayar"),
                    rs.getString("status_pesanan"),
                    rs.getString("ringkasan")
                ));
            }
        }
        return daftar;
    }
}
