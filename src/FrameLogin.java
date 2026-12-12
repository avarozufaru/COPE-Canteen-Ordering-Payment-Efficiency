import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class FrameLogin extends JFrame {
    private JTextField fieldUsername;
    private JPasswordField fieldPassword;
    private PenggunaDAO penggunaDAO = new PenggunaDAO();

    public FrameLogin() {
        super("COPE - Masuk Staf");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 430);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel latar = new JPanel(new GridBagLayout());
        latar.setBackground(Tema.LATAR);

        TemaPanel kartu = new TemaPanel(new GridBagLayout());
        kartu.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        kartu.setPreferredSize(new Dimension(340, 350));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.insets = new Insets(0, 0, 2, 0);
        kartu.add(Tema.label("Masuk Staf", Tema.JUDUL, Tema.TEKS), c);
        c.insets = new Insets(0, 0, 22, 0);
        kartu.add(Tema.label("Khusus penjual dan admin kantin", Tema.BIASA, Tema.TEKS_PUDAR), c);

        c.insets = new Insets(0, 0, 4, 0);
        kartu.add(Tema.label("Username", Tema.TEBAL, Tema.TEKS), c);
        fieldUsername = Tema.field(18);
        c.insets = new Insets(0, 0, 14, 0);
        kartu.add(fieldUsername, c);

        c.insets = new Insets(0, 0, 4, 0);
        kartu.add(Tema.label("Password", Tema.TEBAL, Tema.TEKS), c);
        fieldPassword = new JPasswordField(18);
        Tema.gayaField(fieldPassword);
        c.insets = new Insets(0, 0, 22, 0);
        kartu.add(fieldPassword, c);

        TemaTombol tombolMasuk = new TemaTombol("Masuk");
        c.insets = new Insets(0, 0, 8, 0);
        kartu.add(tombolMasuk, c);
        TemaTombol tombolBatal = new TemaTombol("Batal", Tema.NETRAL);
        c.insets = new Insets(0, 0, 0, 0);
        kartu.add(tombolBatal, c);

        latar.add(kartu);
        setContentPane(latar);

        tombolMasuk.addActionListener(e -> masuk());
        tombolBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(tombolMasuk);
    }

    private void masuk() {
        String username = fieldUsername.getText().trim();
        String password = new String(fieldPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.");
            return;
        }

        try {
            Pengguna pengguna = penggunaDAO.login(username, password);
            if (pengguna == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah.",
                        "Gagal Masuk", JOptionPane.WARNING_MESSAGE);
                return;
            }
            pengguna.buatDashboard().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat terhubung ke database.\nPastikan MySQL sudah berjalan.\n\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}