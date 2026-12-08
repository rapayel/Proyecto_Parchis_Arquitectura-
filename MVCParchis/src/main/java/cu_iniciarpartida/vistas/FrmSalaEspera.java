package cu_iniciarpartida.vistas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.imageio.ImageIO;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import org.presentacion.interfaces.IModeloLectura;
import org.presentacion.interfaces.Observador;
import org.presentacion.mvc.AvataresCompartidos;
import org.presentacion.mvc.ColoresCompartidos;
import org.presentacion.mvc.ControladorJuego;
import org.presentacion.mvc.MainJuego;
import org.presentacion.mvc.ModeloJuego;

/**
 * Sala de espera del anfitrión.
 * Se muestra después de crear la partida para que los jugadores se conecten
 * y el admin pueda iniciar (con 2 o 3 jugadores se pedirá confirmación).
 */
public final class FrmSalaEspera extends JFrame implements Observador {

    private static final Color COLOR_TITULO = new Color(0xFFAA00);
    private static final Color COLOR_FONDO_1 = new Color(0xA04AD6);
    private static final Color COLOR_FONDO_2 = new Color(0x71187C);
    private static final Color VERDE = new Color(32, 140, 60);
    private static final Color ROJO = new Color(220, 60, 60);
    private static final Color GRIS = new Color(150, 150, 160);

    private final ModeloJuego modelo;
    private final ControladorJuego controlador;
    private final Runnable alVolverInicio;
    private final JLabel lblEstado = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblJugadores = new JLabel("Jugadores conectados: 0/4", SwingConstants.CENTER);
    private final JPanel panelJugadores = new JPanel(new GridLayout(2, 2, 12, 12));
    private final JPanel panelSolicitud = new JPanel(new BorderLayout(10, 6));
    private final JLabel lblSolicitud = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnAceptar = crearBoton("Aceptar", VERDE);
    private final JButton btnRechazar = crearBoton("Rechazar", ROJO);
    private final JButton btnIniciar = crearBoton("Iniciar partida", VERDE);
    private final JButton btnSalir = crearBoton("Salir", GRIS);
    private boolean tableroAbierto;
    private long versionMensajeErrorMostrada;
    private int versionSolicitudConfirmacionMostrada;

    public FrmSalaEspera(ModeloJuego modelo, ControladorJuego controlador, Runnable alVolverInicio) {
        this.modelo = modelo;
        this.controlador = controlador;
        this.alVolverInicio = alVolverInicio;

        ColoresCompartidos.recargar();
        setTitle("Sala de espera");
        construirVentana();
        modelo.registrarObservador(this);
        actualizar(modelo);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                salir();
            }
        });
    }

    private void construirVentana() {
        JPanel fondo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, COLOR_FONDO_1, 0, getHeight(), COLOR_FONDO_2));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        fondo.setLayout(new BorderLayout(0, 16));
        fondo.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        setContentPane(fondo);

        // Misma cabecera que la sala del invitado: logo y título a la izquierda.
        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        cabecera.setOpaque(false);
        try {
            Image logo = ImageIO.read(getClass().getResource("/logo.png"));
            if (logo != null) {
                cabecera.add(new JLabel(new ImageIcon(logo.getScaledInstance(
                        230, 66, Image.SCALE_SMOOTH))));
            }
        } catch (java.io.IOException e) {
            System.err.println("No se pudo cargar el logo de la sala: " + e.getMessage());
        }
        JLabel titulo = new JLabel("Sala de espera");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(COLOR_TITULO);
        cabecera.add(titulo);
        fondo.add(cabecera, BorderLayout.NORTH);

        // Panel claro redondeado, igual que la tarjeta de Unirse a Partida.
        JPanel tarjeta = new JPanel(new BorderLayout(12, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 235));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.setColor(new Color(220, 220, 220));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.dispose();
            }
        };
        tarjeta.setOpaque(false);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        lblJugadores.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblJugadores.setForeground(new Color(40, 40, 40));

        JPanel norte = new JPanel(new BorderLayout(6, 6));
        norte.setOpaque(false);
        norte.add(lblJugadores, BorderLayout.NORTH);
        norte.add(crearPanelSolicitud(), BorderLayout.SOUTH);
        tarjeta.add(norte, BorderLayout.NORTH);

        panelJugadores.setOpaque(false);
        tarjeta.add(panelJugadores, BorderLayout.CENTER);

        lblEstado.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblEstado.setForeground(new Color(40, 40, 40));

        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);
        sur.add(lblEstado, BorderLayout.NORTH);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        acciones.setOpaque(false);
        btnIniciar.addActionListener(e -> controlador.iniciarPartida());
        btnSalir.addActionListener(e -> {
            dispose();
            salir();
        });
        acciones.add(btnIniciar);
        acciones.add(btnSalir);
        sur.add(acciones, BorderLayout.SOUTH);
        tarjeta.add(sur, BorderLayout.SOUTH);
        fondo.add(tarjeta, BorderLayout.CENTER);

        setSize(1000, 620);
        setLocationRelativeTo(null);
    }

    /** Panel que aparece solo cuando un jugador pide unirse y el admin debe responder. */
    private JPanel crearPanelSolicitud() {
        panelSolicitud.setOpaque(true);
        panelSolicitud.setBackground(new Color(240, 230, 245));
        panelSolicitud.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        lblSolicitud.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblSolicitud.setForeground(new Color(40, 40, 40));
        lblSolicitud.setHorizontalAlignment(SwingConstants.LEFT);
        panelSolicitud.add(lblSolicitud, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        btnAceptar.setPreferredSize(new Dimension(130, 38));
        btnRechazar.setPreferredSize(new Dimension(130, 38));
        btnAceptar.addActionListener(e -> responderSolicitud(true));
        btnRechazar.addActionListener(e -> responderSolicitud(false));
        botones.add(btnAceptar);
        botones.add(btnRechazar);
        panelSolicitud.add(botones, BorderLayout.EAST);

        panelSolicitud.setVisible(false);
        return panelSolicitud;
    }

    private void responderSolicitud(boolean aceptar) {
        controlador.responderSolicitudUnion(modelo.getIdSolicitudUnion(), aceptar);
    }

    private static JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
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
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        boton.setFont(new Font("SansSerif", Font.BOLD, 15));
        boton.setPreferredSize(new Dimension(180, 44));
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return boton;
    }

    @Override
    public void update(IModeloLectura m) {
        SwingUtilities.invokeLater(() -> actualizar(m));
    }

    private void actualizar(IModeloLectura m) {
        if (tableroAbierto) {
            return;
        }
        // Igual que en la sala del invitado: se cuentan los nombres recibidos
        // en el EstadoSalaDTO, no la capacidad de la sala.
        int inscritos = contarInscritos(m);
        lblJugadores.setText("Jugadores inscritos: " + inscritos + "/4");
        reconstruirJugadores(m);

        boolean esAdmin = m.getIdJugadorLocal() == 1;
        boolean haySolicitud = esAdmin && m.isSolicitudUnionPendiente();
        panelSolicitud.setVisible(haySolicitud);
        if (haySolicitud) {
            lblSolicitud.setText("Solicitud de "
                    + m.getNombreSolicitudUnion()
                    + " (avatar " + m.getAvatarSolicitudUnion() + ") quiere unirse.");
            lblSolicitud.setIcon(iconoAvatar(m.getAvatarSolicitudUnion(), 40));
        }
        boolean puedeIniciar = esAdmin
                && !m.isPartidaIniciada()
                && !haySolicitud
                && m.isConexionActiva()
                && inscritos >= 2
                && inscritos <= 4;
        btnIniciar.setVisible(esAdmin);
        btnIniciar.setEnabled(puedeIniciar);

        String estado = m.getMensajeEstado();
        if (estado == null || estado.isBlank()) {
            estado = "Esperando jugadores...";
        }
        if (haySolicitud) {
            estado = "Hay una solicitud para unirse. Acepta o rechaza antes de iniciar.";
        } else if (esAdmin && !m.isPartidaIniciada() && inscritos >= 2 && inscritos < 4) {
            estado = "Hay " + inscritos + " jugadores. Puedes iniciar la partida (se pedirá confirmación).";
        } else if (esAdmin && !m.isPartidaIniciada() && inscritos < 2) {
            estado = "Esperando a que se conecten más jugadores (mínimo 2)...";
        }
        lblEstado.setText(estado);

        if (m.getVersionMensajeError() > versionMensajeErrorMostrada) {
            versionMensajeErrorMostrada = m.getVersionMensajeError();
            JOptionPane.showMessageDialog(this, m.getMensajeError(), "Aviso", JOptionPane.WARNING_MESSAGE);
        }

        // El servidor pide confirmación a los jugadores (no al administrador).
        // La respuesta se envía con respuestaConfirmacionDTO para que el servidor
        // pueda iniciar la partida y difundir el tablero a todos.
        if (m.getVersionSolicitudConfirmacion() > versionSolicitudConfirmacionMostrada) {
            versionSolicitudConfirmacionMostrada = m.getVersionSolicitudConfirmacion();
            if (m.getIdJugadorLocal() != 1 && !m.isPartidaIniciada()) {
                int respuesta = JOptionPane.showConfirmDialog(
                        this,
                        "El administrador quiere iniciar la partida. ¿Estás listo?",
                        "Confirmar inicio",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                controlador.responderConfirmacion(respuesta == JOptionPane.YES_OPTION);
            }
        }

        if (m.isPartidaIniciada()) {
            abrirTablero();
        }
    }

    /** Avatar del catálogo, recortado en círculo y escalado. */
    private static ImageIcon iconoAvatar(int avatarId, int lado) {
        BufferedImage imagen = AvataresCompartidos.obtener(avatarId);
        if (imagen == null) {
            return null;
        }
        BufferedImage circular = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = circular.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setClip(new Ellipse2D.Float(0, 0, lado, lado));
        g.drawImage(imagen, 0, 0, lado, lado, null);
        g.dispose();
        return new ImageIcon(circular);
    }

    private static int contarInscritos(IModeloLectura m) {
        int total = 0;
        for (int i = 1; i <= 4; i++) {
            if (m.isJugadorRegistrado(i)) {
                total++;
            }
        }
        return total;
    }

    /** Punto de color igual al que muestra la sala del invitado. */
    private static JPanel crearPuntoColor(int colorId) {
        Color color = colorId >= 1
                ? ColoresCompartidos.obtener(colorId)
                : new Color(180, 180, 185);
        JPanel punto = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
            }
        };
        punto.setOpaque(false);
        punto.setPreferredSize(new Dimension(14, 14));
        return punto;
    }

    /**
     * Misma información que recibe la sala del invitado: nombre, avatar y color
     * del EstadoSalaDTO. Antes se mostraba "Jugador N" y se deducía el avatar
     * del índice, por eso las dos ventanas no coincidían.
     */
    private void reconstruirJugadores(IModeloLectura m) {
        panelJugadores.removeAll();
        for (int i = 1; i <= 4; i++) {
            boolean ocupado = m.isJugadorRegistrado(i);
            StringBuilder texto = new StringBuilder();
            if (ocupado) {
                texto.append(m.getNombreJugador(i));
                if (i == 1) {
                    texto.append(" (admin)");
                }
                if (i == m.getIdJugadorLocal()) {
                    texto.append(" (tú)");
                }
            } else {
                texto.append("Lugar libre");
            }

            JLabel etiqueta = new JLabel(
                    texto.toString(),
                    ocupado ? iconoAvatar(m.getAvatarJugador(i), 48) : null,
                    ocupado ? SwingConstants.LEFT : SwingConstants.CENTER);
            etiqueta.setHorizontalTextPosition(SwingConstants.RIGHT);
            etiqueta.setVerticalTextPosition(SwingConstants.CENTER);
            etiqueta.setIconTextGap(12);
            etiqueta.setForeground(new Color(40, 40, 40));
            etiqueta.setFont(new Font("SansSerif", Font.BOLD, 16));

            JPanel tarjeta = new JPanel(new BorderLayout(10, 0));
            tarjeta.setOpaque(true);
            tarjeta.setBackground(ocupado ? new Color(255, 255, 255, 235) : new Color(255, 255, 255, 120));
            tarjeta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                    BorderFactory.createEmptyBorder(16, 12, 16, 12)));
            tarjeta.add(etiqueta, BorderLayout.CENTER);
            if (ocupado) {
                JPanel punto = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
                punto.setOpaque(false);
                punto.add(crearPuntoColor(m.getColorJugador(i)));
                tarjeta.add(punto, BorderLayout.EAST);
            }
            panelJugadores.add(tarjeta);
        }
        panelJugadores.revalidate();
        panelJugadores.repaint();
    }

    private void abrirTablero() {
        if (tableroAbierto) {
            return;
        }
        tableroAbierto = true;
        modelo.removerObservador(this);
        dispose();
        JFrame tablero = MainJuego.crearVentana(controlador, modelo);
        tablero.setVisible(true);
    }

    private void salir() {
        if (tableroAbierto) {
            return;
        }
        modelo.removerObservador(this);
        if (alVolverInicio != null) {
            alVolverInicio.run();
        }
    }
}

