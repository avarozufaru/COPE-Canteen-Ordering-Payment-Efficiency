import javax.swing.*;

public class PenggunaAdmin extends Pengguna {

    public PenggunaAdmin(String username) {
        super(username);
    }

    @Override
    public JFrame buatDashboard() {
        return new FrameAdmin(this);
    }
}