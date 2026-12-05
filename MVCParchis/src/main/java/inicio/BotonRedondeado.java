package inicio;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Botón con fondo redondeado, usado tanto en la cabecera como en las acciones. */
final class BotonRedondeado extends JButton {
    private final Color colorNormal;
    private final Color colorResaltado;
    private final int radio;
    private boolean resaltado;
    private boolean pulsado;

    BotonRedondeado(String texto, Color color, int radio) {
        this(texto, color, color.brighter(), radio);
    }

    BotonRedondeado(String texto, Color color, Color colorResaltado, int radio) {
        super(texto);
        this.colorNormal = color;
        this.colorResaltado = colorResaltado;
        this.radio = radio;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.PLAIN, 22));
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                resaltado = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                resaltado = false;
                pulsado = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pulsado = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pulsado = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fondo = pulsado ? colorNormal.darker() : (resaltado ? colorResaltado : colorNormal);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
        super.paintComponent(g2);
        g2.dispose();
    }
}
