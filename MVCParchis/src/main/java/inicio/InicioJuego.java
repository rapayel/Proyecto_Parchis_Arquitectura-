package inicio;

import controlador.ControladorConfiguracion;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * punto de entrada de la pantalla de inicio
 *
 * aquí se inyectan las implementaciones de los casos de uso, en lo que se
 * agregan le puse un mensajito
 */
public final class InicioJuego {

    private InicioJuego() {
    }

    public static void main(String[] args) {
        ControladorConfiguracion configPerfil = new ControladorConfiguracion();
        SwingUtilities.invokeLater(() -> {
            ControladorInicio controlador = new ControladorInicio(
                    configPerfil::abrirConfigJugador,
                    () -> avisoTemporal("Unirse a partida"),
                    () -> avisoTemporal("Crear partida"),
                    () -> System.exit(0));
            new FrmInicio(controlador).setVisible(true);
        });
    }

    //borra esto cuando ya implementes el ultimo cu
    private static void avisoTemporal(String casoUso) {
        JOptionPane.showMessageDialog(
                null,
                "El caso de uso '" + casoUso + "' se integrará próximamente.",
                "Parchís",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
