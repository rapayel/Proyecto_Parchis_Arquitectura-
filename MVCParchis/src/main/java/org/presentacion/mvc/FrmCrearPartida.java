package org.presentacion.mvc;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public final class FrmCrearPartida {
    private FrmCrearPartida() {
    }

    public static DatosCreacionPartida solicitarDatos() {
        PanelSeleccionPerfil perfil = new PanelSeleccionPerfil();
        perfil.setBorder(BorderFactory.createTitledBorder("Perfil del anfitrión"));
        JSpinner fichas = new JSpinner(new SpinnerNumberModel(4, 3, 6, 1));
        JSpinner seguras = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        JSpinner dadoSalida = new JSpinner(new SpinnerNumberModel(5, 1, 6, 1));
        JPanel configuracion = new JPanel(new GridLayout(3, 2, 8, 8));
        configuracion.setBorder(BorderFactory.createTitledBorder("Reglas de la partida"));
        configuracion.add(new JLabel("Fichas por jugador:"));
        configuracion.add(fichas);
        configuracion.add(new JLabel("Casillas seguras por ala:"));
        configuracion.add(seguras);
        configuracion.add(new JLabel("Dado necesario para salir:"));
        configuracion.add(dadoSalida);
        JPanel contenido = new JPanel(new BorderLayout(8, 8));
        contenido.add(perfil, BorderLayout.NORTH);
        contenido.add(configuracion, BorderLayout.SOUTH);

        while (true) {
            int opcion = JOptionPane.showConfirmDialog(
                    null,
                    contenido,
                    "Crear partida",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcion != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                return new DatosCreacionPartida(
                        perfil.obtenerPerfil(),
                        (int) fichas.getValue(),
                        (int) seguras.getValue(),
                        (int) dadoSalida.getValue());
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage(),
                        "Datos no válidos",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
