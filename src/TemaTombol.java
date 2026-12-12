import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class TemaTombol extends JButton {
    private Color warna;
    private Color warnaHover;
    private boolean diatas = false;

    public TemaTombol(String teks) {
        this(teks, Tema.UTAMA);
    }

    public TemaTombol(String teks, Color warna) {
        super(teks);
        this.warna = warna;
        this.warnaHover = warna.darker();

        setFont(Tema.TEBAL);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                diatas = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                diatas = false;
                repaint();
            }
        });
    }

    public void setWarna(Color warna) {
        this.warna = warna;
        this.warnaHover = warna.darker();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!isEnabled()) {
            g2.setColor(new Color(200, 196, 190));
        } else if (diatas || getModel().isPressed()) {
            g2.setColor(warnaHover);
        } else {
            g2.setColor(warna);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();

        super.paintComponent(g);
    }
}