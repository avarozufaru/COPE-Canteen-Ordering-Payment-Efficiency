import javax.swing.*;

public class PenggunaPenjual extends Pengguna {

    public PenggunaPenjual(String username) {
        super(username);
    }

    @Override
    public JFrame buatDashboard() {
        return new FramePenjual(this);
    }
}