package cu_crearpartida.vistas;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

/** Fondo morado con degradado vertical del frame de configuración. */
final class PanelFondoCrearPartida extends JPanel {

    private static final Color ARRIBA = new Color(137, 44, 180);
    private static final Color ABAJO = new Color(87, 22, 120);

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, ARRIBA, 0, getHeight(), ABAJO));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
