import javax.swing.*;

public abstract class Pengguna {
    private String username;

    public Pengguna(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public abstract JFrame buatDashboard();
}