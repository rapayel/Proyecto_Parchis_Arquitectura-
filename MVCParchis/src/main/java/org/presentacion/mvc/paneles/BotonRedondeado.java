package org.presentacion.mvc.paneles;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/**
 * Botón con el mismo estilo que "Lanzar Dado" de PanelControles.
 *
 * @author Equipo 1
 */
public class BotonRedondeado extends JButton {
    public static final Color NARANJA = new Color(245, 120, 20);
    public static final Color GRIS = new Color(150, 150, 160);

    private final Color color;

    public BotonRedondeado(String texto, Color color, int ancho) {
        super(texto);
        this.color = color;
        setFont(new Font("SansSerif", Font.BOLD, 15));
        setPreferredSize(new Dimension(ancho, 44));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (!isEnabled()) {
            g2.setColor(new Color(200, 200, 205));
        } else if (getModel().isPressed()) {
            g2.setColor(color.darker());
        } else if (getModel().isRollover()) {
            g2.setColor(color.brighter());
        } else {
            g2.setColor(color);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

        g2.setColor(Color.WHITE);
        g2.setFont(getFont());
        FontMetrics medidas = g2.getFontMetrics();
        g2.drawString(
                getText(),
                (getWidth() - medidas.stringWidth(getText())) / 2,
                (getHeight() + medidas.getAscent() - medidas.getDescent()) / 2);
        g2.dispose();
    }
}
