import java.sql.*;

public class PenggunaDAO {

    public Pengguna login(String username, String password) throws SQLException {
        String sql = "SELECT username, peran FROM pengguna WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String user = rs.getString("username");
                if (rs.getString("peran").equals("PENJUAL")) {
                    return new PenggunaPenjual(user);
                }
                return new PenggunaAdmin(user);
            }
        }
    }
}