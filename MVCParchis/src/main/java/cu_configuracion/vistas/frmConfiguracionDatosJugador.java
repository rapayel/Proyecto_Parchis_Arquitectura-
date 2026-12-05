/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package vistas;

import controlador.ControladorConfiguracion;
import entidades.Avatar;
import entidades.Color;
import interfaces.IObservador;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import modelos.ColoresJuego;
import modelos.PerfilJugador;

/**
 * 
 *
 * @author Edgar Urias
 */
public class frmConfiguracionDatosJugador extends javax.swing.JFrame implements IObservador {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(frmConfiguracionDatosJugador.class.getName());

    public Avatar AvatarElegido;
    private ControladorConfiguracion controlador;
    private javax.swing.JTextField txtUsername;
    private javax.swing.JLabel lblAvatarImagen;
    private javax.swing.JPanel pnlColoresJuego;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JButton btnCambiarColores;

    /**
     * Creates new form frmConfiguracionDatosJugador
     */
    public frmConfiguracionDatosJugador() {
        this(null);
    }

    public frmConfiguracionDatosJugador(ControladorConfiguracion controlador) {
        this.controlador = controlador;
        initComponents();
        construirInterfaz();

        if (controlador != null) {
            controlador.agregarObservador(this);
            actualizarPerfil(controlador.getPerfil());
            cargarColores(controlador.getColoresJuego());
        }

        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    /** Interfaz del storyboard, agregada por codigo para no tocar el .form. */
    private void construirInterfaz() {
        java.awt.Container raiz = getContentPane();
        raiz.removeAll();
        raiz.setLayout(new BorderLayout());

        JPanel fondo = EstiloInterfaz.panelConFondo();
        raiz.add(fondo, BorderLayout.CENTER);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(EstiloInterfaz.AZUL);
        cabecera.setPreferredSize(new Dimension(0, 100));
        JLabel titulo = EstiloInterfaz.titulo("Perfil y configuración", 42);
        titulo.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 0));
        cabecera.add(titulo, BorderLayout.CENTER);
        fondo.add(cabecera, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setOpaque(false);
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.gridx = 0;
        gbc.gridy = 0;
        contenido.add(crearPanelPerfil(), gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 40, 0, 0);
        contenido.add(crearPanelColores(), gbc);
        fondo.add(contenido, BorderLayout.CENTER);
    }

    //crear el panel con el avatar y username
    private JPanel crearPanelPerfil() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(380, 420));

        lblAvatarImagen = new JLabel();
        lblAvatarImagen.setHorizontalAlignment(SwingConstants.CENTER);
        lblAvatarImagen.setOpaque(true);
        lblAvatarImagen.setBackground(EstiloInterfaz.AZUL);
        lblAvatarImagen.setBorder(BorderFactory.createLineBorder(EstiloInterfaz.AZUL, 5));
        Dimension tamañoImagen = new Dimension(200, 200);
        lblAvatarImagen.setPreferredSize(tamañoImagen);
        lblAvatarImagen.setMinimumSize(tamañoImagen);
        lblAvatarImagen.setMaximumSize(tamañoImagen);
        lblAvatarImagen.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblAvatarImagen);

        panel.add(Box.createVerticalStrut(14));
        JButton btnVerCatalogo = EstiloInterfaz.botonRedondeado("Ver catálogo", EstiloInterfaz.NEGRO, 170, 42);
        btnVerCatalogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnVerCatalogo.addActionListener(evt -> elegirAvatar());
        panel.add(btnVerCatalogo);

        panel.add(Box.createVerticalStrut(18));
        JLabel lblIngresa = EstiloInterfaz.etiqueta("Ingresa tu nombre de usuario", 14, false);
        lblIngresa.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblIngresa);

        panel.add(Box.createVerticalStrut(8));
        txtUsername = new JTextField(14);
        txtUsername.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        txtUsername.setBackground(java.awt.Color.WHITE);
        txtUsername.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        Dimension tamañoCampo = new Dimension(200, 38);
        txtUsername.setPreferredSize(tamañoCampo);
        txtUsername.setMaximumSize(tamañoCampo);
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        //Boton junto al campo para guardar el nombre sin cerrar el frame
        JButton btnGuardarNombre = EstiloInterfaz.botonRedondeado(
                "Guardar nombre", EstiloInterfaz.AZUL_CLARO, 130, 38);
        btnGuardarNombre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        btnGuardarNombre.addActionListener(evt -> guardarNombreUsuario());

        JPanel filaNombre = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaNombre.setOpaque(false);
        filaNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaNombre.add(txtUsername);
        filaNombre.add(Box.createHorizontalStrut(8));
        filaNombre.add(btnGuardarNombre);
        panel.add(filaNombre);

        panel.add(Box.createVerticalGlue());

        JButton btnGuardar = EstiloInterfaz.botonRedondeado("Guardar y salir", EstiloInterfaz.VERDE, 175, 46);
        btnGuardar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGuardar.addActionListener(evt -> this.dispose());
        panel.add(btnGuardar);

        panel.add(Box.createVerticalStrut(10));
        lblMensaje = EstiloInterfaz.etiqueta(" ", 12, false);
        lblMensaje.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblMensaje);

        return panel;
    }

    private JPanel crearPanelColores() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(EstiloInterfaz.AZUL);
        panel.setPreferredSize(new Dimension(360, 400));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel tituloColores = EstiloInterfaz.etiqueta("Configuración de colores", 20, false);
        panel.add(tituloColores, BorderLayout.NORTH);

        //panel de la derecha con los colores
        pnlColoresJuego = new JPanel(new GridLayout(4, 1, 0, 10));
        pnlColoresJuego.setBackground(EstiloInterfaz.AZUL);
        pnlColoresJuego.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));
        panel.add(pnlColoresJuego, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pie.setOpaque(false);
        btnCambiarColores = EstiloInterfaz.botonRedondeado(
                "Cambiar colores", java.awt.Color.WHITE, EstiloInterfaz.AZUL, 200, 44);
        btnCambiarColores.addActionListener(evt -> {
            if (controlador != null) {
                controlador.abrirConfigColores();
            }
        });
        pie.add(btnCambiarColores);
        panel.add(pie, BorderLayout.SOUTH);

        return panel;
    }


    public void guardarPerfil() {
        if (controlador == null) {
            return;
        }
        if (controlador.guardarPerfil(txtUsername.getText(), controlador.getIdAvataSeleccionado())) {
            mostrarMensaje("Perfil guardado correctamente.");
            this.dispose();
        } else {
            mostrarMensaje("El nombre debe tener de 3 a 16 caracteres");
        }
    }

    //guarda username en el archivo
    public void guardarNombreUsuario() {
        if (controlador == null) {
            return;
        }
        if (controlador.guardarNombre(txtUsername.getText())) {
            mostrarMensaje("Nombre guardado.");
        } else {
            mostrarMensaje("El nombre debe tener de 3 a 15 caracteres (letras y numeros)");
        }
    }

    public void elegirAvatar() {
        if (controlador != null) {
            controlador.verCatalogoAvatares();
        }
    }

    public void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    public void actualizarPerfil(PerfilJugador perfil) {
        if (perfil == null) {
            return;
        }
        //No sobrescribe lo que el usuario esta escribiendo si aun no lo guarda
        if (!txtUsername.isFocusOwner()
                && !txtUsername.getText().equals(perfil.getUsername())) {
            txtUsername.setText(perfil.getUsername());
        }
        AvatarElegido = perfil.getAvatar();
        lblAvatarImagen.setIcon(AvatarElegido == null
                ? null : EstiloInterfaz.iconoEscalado(AvatarElegido.getUrlAvatar(), 190));
    }

    public void cargarColores(ColoresJuego coloresJuego) {
        pnlColoresJuego.removeAll();
        if (coloresJuego != null) {
            int jugador = 1;
            for (Color color : coloresJuego.getColores()) {
                JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
                fila.setOpaque(false);
                fila.add(EstiloInterfaz.cuadradoColor(
                        new java.awt.Color(Integer.parseInt(color.getCodHex(), 16)), 60, false));
                fila.add(EstiloInterfaz.etiqueta("Jugador " + jugador, 20, false));
                pnlColoresJuego.add(fila);
                jugador++;
            }
        }
        pnlColoresJuego.revalidate();
        pnlColoresJuego.repaint();
    }

    @Override
    public void actualizar() {
        if (controlador != null) {
            actualizarPerfil(controlador.getPerfil());
            cargarColores(controlador.getColoresJuego());
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 775, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 512, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new ControladorConfiguracion().abrirConfigJugador());
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
