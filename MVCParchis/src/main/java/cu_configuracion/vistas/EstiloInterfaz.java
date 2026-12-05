/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * componentes que comparten los frames como el fondo, cabeceras y botones
 *
 * @author Edgar Urias
 */
public final class EstiloInterfaz {

    public static final Color AZUL = new Color(4, 10, 45);
    public static final Color VERDE = new Color(27, 163, 74);
    public static final Color ROJO = new Color(231, 76, 47);
    public static final Color NEGRO = new Color(0, 0, 0);
    public static final Color AZUL_CLARO = new Color(14, 116, 221);

    private static final Image FONDO = cargarFondo();
    private static final Map<String, ImageIcon> ICONOS = new HashMap<>();

    private EstiloInterfaz() {
    }

    private static Image cargarFondo() {
        URL url = EstiloInterfaz.class.getResource("/fondoparchis.png");
        return url == null ? null : new ImageIcon(url).getImage();
    }

    //para dibujar el fondo
    public static JPanel panelConFondo() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (FONDO != null) {
                    g.drawImage(FONDO, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    public static JLabel titulo(String texto, int tamano) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamano));
        etiqueta.setForeground(Color.WHITE);
        return etiqueta;
    }

    public static JLabel etiqueta(String texto, int tamano, boolean negrita) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font(Font.SANS_SERIF, negrita ? Font.BOLD : Font.PLAIN, tamano));
        etiqueta.setForeground(Color.WHITE);
        return etiqueta;
    }

    //boton
    public static JButton botonRedondeado(String texto, Color fondo, int ancho, int alto) {
        return botonRedondeado(texto, fondo, Color.WHITE, ancho, alto);
    }

    public static JButton botonRedondeado(String texto, Color fondo, Color colorTexto, int ancho, int alto) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setForeground(colorTexto);
        boton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        boton.setPreferredSize(new Dimension(ancho, alto));
        return boton;
    }

    //cuadrados
    public static JButton cuadradoColor(Color color, int lado, boolean seleccionado) {
        JButton boton = new JButton();
        boton.setBackground(color);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(true);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(
                seleccionado ? Color.WHITE : new Color(255, 255, 255, 60), seleccionado ? 3 : 1));
        Dimension tamaño = new Dimension(lado, lado);
        boton.setPreferredSize(tamaño);
        boton.setMinimumSize(tamaño);
        boton.setMaximumSize(tamaño);
        return boton;
    }

    //escalar una imagen
    public static ImageIcon iconoEscalado(String urlImagen, int lado) {
        if (urlImagen == null) {
            return null;
        }
        String clave = urlImagen + "@" + lado;
        ImageIcon enCache = ICONOS.get(clave);
        if (enCache != null) {
            return enCache;
        }
        URL url = resolverUrl(urlImagen);
        if (url == null) {
            return null;
        }
        try {
            ImageIcon original = new ImageIcon(url);
            int ancho = original.getIconWidth();
            int alto = original.getIconHeight();
            if (ancho <= 0 || alto <= 0) {
                return null;
            }
            double escala = Math.min((double) lado / ancho, (double) lado / alto);
            ImageIcon escalado = new ImageIcon(original.getImage().getScaledInstance(
                    (int) Math.round(ancho * escala), (int) Math.round(alto * escala), Image.SCALE_SMOOTH));
            ICONOS.put(clave, escalado);
            return escalado;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * acepta tanto rutas de recursos ("/avatar.png" o "avatar.png") como URLs
     * completas ("file:/.../avatar.png"), para que las imagenes sigan cargando
     * aunque cambie la ubicacion del proyecto
     */
    private static URL resolverUrl(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        String recurso = ruta.startsWith("/") ? ruta : "/" + ruta;
        URL url = EstiloInterfaz.class.getResource(recurso);
        if (url != null) {
            return url;
        }
        try {
            return new URI(ruta).toURL();
        } catch (URISyntaxException | MalformedURLException e) {
            return null;
        }
    }
}
