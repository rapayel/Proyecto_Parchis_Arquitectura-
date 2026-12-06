package cu_crearpartida.vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Panel oscuro con las tres reglas configurables de la partida.
 *
 * Cada fila tiene su etiqueta, el valor actual y dos botones circulares para
 * aumentar o disminuir el valor dentro de los rangos permitidos.
 */
final class PanelConfiguracionFichas extends JPanel {

    private static final Color NAVY = new Color(14, 18, 38);

    private final FilaCantidad fichas = new FilaCantidad("Fichas/Jugador", 3, 3, 6);
    private final FilaCantidad seguras = new FilaCantidad("Casillas seguras/ala", 2, 1, 5);
    private final FilaCantidad dado = new FilaCantidad("Para sacar una ficha\nse necesita un:", 5, 1, 6);

    PanelConfiguracionFichas() {
        setOpaque(false);
        setLayout(new GridBagLayout());

        JLabel titulo = new JLabel("<html><center>Configuración<br>de fichas</center></html>");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titulo.setForeground(Color.WHITE);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 1;
        c.anchor = GridBagConstraints.CENTER;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(8, 12, 4, 12);
        c.gridy = 0;
        add(titulo, c);

        for (FilaCantidad fila : new FilaCantidad[] {fichas, seguras, dado}) {
            c.gridy++;
            c.insets = new Insets(4, 8, 4, 8);
            add(fila, c);
        }
    }

    int getFichasPorJugador() {
        return fichas.getValor();
    }

    int getCasillasSegurasPorAla() {
        return seguras.getValor();
    }

    int getNumeroSalidaDado() {
        return dado.getValor();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(NAVY);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
        g2.dispose();
    }

    private static final class FilaCantidad extends JPanel {

        private final int minimo;
        private final int maximo;
        private int valorActual;
        private JLabel valor;

        private FilaCantidad(String etiqueta, int inicial, int minimo, int maximo) {
            this.minimo = minimo;
            this.maximo = maximo;
            this.valorActual = inicial;

            setOpaque(false);
            setLayout(new BorderLayout(0, 2));

            JLabel etiquetaLabel = new JLabel(
                    "<html><center>" + etiqueta.replace("\n", "<br>") + "</center></html>");
            etiquetaLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            etiquetaLabel.setForeground(Color.WHITE);
            etiquetaLabel.setHorizontalAlignment(SwingConstants.CENTER);
            add(etiquetaLabel, BorderLayout.NORTH);

            JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
            controles.setOpaque(false);
            JButton menos = new BotonCircular("−");
            valor = new JLabel(String.valueOf(inicial));
            valor.setFont(new Font("Segoe UI", Font.BOLD, 18));
            valor.setForeground(Color.WHITE);
            valor.setHorizontalAlignment(SwingConstants.CENTER);
            valor.setPreferredSize(new Dimension(34, 30));
            JButton mas = new BotonCircular("+");
            menos.addActionListener(e -> cambiar(-1));
            mas.addActionListener(e -> cambiar(1));
            controles.add(menos);
            controles.add(valor);
            controles.add(mas);
            add(controles, BorderLayout.CENTER);
            setBorder(BorderFactory.createEmptyBorder(0, 4, 2, 4));
        }

        private void cambiar(int delta) {
            valorActual = Math.max(minimo, Math.min(maximo, valorActual + delta));
            valor.setText(String.valueOf(valorActual));
        }

        private int getValor() {
            return valorActual;
        }
    }

    private static final class BotonCircular extends JButton {

        private BotonCircular(String texto) {
            super(texto);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder());
            setPreferredSize(new Dimension(28, 28));
            setFont(new Font("Segoe UI", Font.BOLD, 16));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(NAVY);
            Font fuente = getFont();
            java.awt.FontMetrics fm = g2.getFontMetrics(fuente);
            String texto = getText();
            int x = (getWidth() - fm.stringWidth(texto)) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 2;
            g2.setFont(fuente);
            g2.drawString(texto, x, y);
            g2.dispose();
        }
    }
}
