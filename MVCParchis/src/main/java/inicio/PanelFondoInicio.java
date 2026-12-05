package inicio;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import javax.swing.JPanel;

/** Fondo de la pantalla de inicio con degradado vertical morado. */
final class PanelFondoInicio extends JPanel {
    private static final Color SUPERIOR = new Color(137, 44, 180);
    private static final Color INFERIOR = new Color(87, 22, 120);

    PanelFondoInicio() {
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, SUPERIOR, 0, getHeight(), INFERIOR));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
