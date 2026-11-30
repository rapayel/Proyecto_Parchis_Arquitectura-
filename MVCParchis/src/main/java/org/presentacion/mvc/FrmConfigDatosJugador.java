package org.presentacion.mvc;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import org.presentacion.mvc.paneles.RecursosVista;

/**
 * Versión provisional de la pantalla del caso de uso Configurar Perfil, que
 * Unirse a Partida incluye. Se sustituye por la de ese caso de uso, que debe
 * conservar mostrarModal, getNombre y getAvatar.
 *
 * @author Equipo 1
 */
public class FrmConfigDatosJugador extends JDialog {
    private static final int MAX_LETRAS_NOMBRE = 20;
    private static final int TAMANO_AVATAR = 72;

    private final JTextField txtNombre = new JTextField(20);
    private final JLabel lblAviso = new JLabel(" ");
    private final JPanel panelAvatares = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
    private String avatar;
    private boolean confirmado;

    public FrmConfigDatosJugador(Window ventana) {
        super(ventana, "Configurar perfil", Dialog.ModalityType.APPLICATION_MODAL);

        JPanel panelNombre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelNombre.add(new JLabel("Nombre:"));
        panelNombre.add(txtNombre);

        lblAviso.setForeground(new Color(160, 30, 30));
        JButton btnAceptar = new JButton("Aceptar");
        btnAceptar.addActionListener(e -> aceptar());
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(lblAviso);
        panelBotones.add(btnAceptar);
        panelBotones.add(btnCancelar);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        contenido.add(panelNombre, BorderLayout.NORTH);
        contenido.add(panelAvatares, BorderLayout.CENTER);
        contenido.add(panelBotones, BorderLayout.SOUTH);
        setContentPane(contenido);
        getRootPane().setDefaultButton(btnAceptar);
    }

    /**
     * Pide el perfil al jugador. Los avatares ocupados no se pueden elegir.
     *
     * @return true si el jugador confirmó su perfil
     */
    public boolean mostrarModal(List<String> avataresOcupados) {
        confirmado = false;
        avatar = null;
        ButtonGroup grupo = new ButtonGroup();
        panelAvatares.removeAll();
        for (String opcion : RecursosVista.getAvatares()) {
            JToggleButton boton = new JToggleButton(crearIcono(opcion));
            boton.setName(opcion);
            boton.setEnabled(!avataresOcupados.contains(opcion));
            boton.setToolTipText(boton.isEnabled() ? "Avatar libre" : "Avatar ocupado");
            boton.addActionListener(e -> avatar = opcion);
            grupo.add(boton);
            panelAvatares.add(boton);
        }
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return confirmado;
    }

    public String getNombre() {
        return txtNombre.getText().trim();
    }

    public String getAvatar() {
        return avatar;
    }

    private void aceptar() {
        if (getNombre().isEmpty() || getNombre().length() > MAX_LETRAS_NOMBRE) {
            lblAviso.setText("Escribe un nombre de 1 a " + MAX_LETRAS_NOMBRE + " letras.");
        } else if (avatar == null) {
            lblAviso.setText("Elige un avatar.");
        } else {
            confirmado = true;
            dispose();
            return;
        }
        pack();
    }

    private static ImageIcon crearIcono(String avatar) {
        BufferedImage imagen = RecursosVista.cargarAvatar(avatar);
        return imagen == null ? null : new ImageIcon(
                imagen.getScaledInstance(TAMANO_AVATAR, TAMANO_AVATAR, Image.SCALE_SMOOTH));
    }
}
