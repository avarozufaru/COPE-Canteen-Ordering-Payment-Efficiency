import javax.swing.*;

public class FramePenjual extends JFrame {

    public FramePenjual(PenggunaPenjual penjual) {
        super("COPE - Penjual");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1060, 700);
        setLocationRelativeTo(null);
    }
}