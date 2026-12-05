package org.presentacion.mvc;

import javax.swing.JOptionPane;

public final class FrmPerfilJugador {
    private FrmPerfilJugador() {
    }

    public static PerfilJugador solicitarPerfil() {
        PanelSeleccionPerfil panel = new PanelSeleccionPerfil();
        while (true) {
            int opcion = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "Unirse a la partida",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                return panel.obtenerPerfil();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage(),
                        "Perfil no válido",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
