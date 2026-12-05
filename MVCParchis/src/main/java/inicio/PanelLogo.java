package inicio;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/** Tarjeta oscura redondeada con el logotipo del juego. */
final class PanelLogo extends JPanel {
    private static final Color FONDO = new Color(10, 15, 38);
    private static final int RADIO = 40;

    private final BufferedImage logo;

    PanelLogo() {
        setOpaque(false);
        setPreferredSize(new Dimension(688, 168));
        BufferedImage imagen = null;
        try {
            imagen = ImageIO.read(getClass().getResource("/logo_parchis.png"));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("No se pudo cargar el logotipo de inicio: " + e.getMessage());
        }
        this.logo = imagen;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = getWidth();
        int alto = getHeight();
        RoundRectangle2D forma = new RoundRectangle2D.Float(0, 0, ancho, alto, RADIO, RADIO);

        g2.setColor(FONDO);
        g2.fill(forma);
        if (logo != null) {
            g2.setClip(forma);
            g2.drawImage(logo, 0, 0, ancho, alto, this);
        }
        g2.dispose();
    }
}
