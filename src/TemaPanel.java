import java.awt.*;
import javax.swing.*;

public class TemaPanel extends JPanel {
    private Color warnaLatar;
    private int radius = 18;

    public TemaPanel(LayoutManager layout) {
        this(layout, Tema.KARTU);
    }

    public TemaPanel(LayoutManager layout, Color warnaLatar) {
        super(layout);
        this.warnaLatar = warnaLatar;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warnaLatar);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        g2.setColor(Tema.GARIS);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}