package inicio;

import controlador.ControladorConfiguracion;
import cu_unirsepartida.UnirsePartida;
import cu_unirsepartida.modelo.PerfilUnion;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import modelos.PerfilJugador;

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
            FrmInicio[] ventanaInicio = new FrmInicio[1];
            // CU Unirse a Partida (Dario): usa el perfil guardado en Configurar Perfil
            UnirsePartida unirsePartida = new UnirsePartida(
                    () -> perfilParaUnirse(configPerfil),
                    configPerfil::abrirConfigJugador,
                    () -> ventanaInicio[0].setVisible(true));
            ControladorInicio controlador = new ControladorInicio(
                    configPerfil::abrirConfigJugador,
                    () -> {
                        ventanaInicio[0].setVisible(false);
                        unirsePartida.abrir();
                    },
                    () -> avisoTemporal("Crear partida"),
                    () -> System.exit(0));
            ventanaInicio[0] = new FrmInicio(controlador);
            ventanaInicio[0].setVisible(true);
        });
    }

    private static PerfilUnion perfilParaUnirse(ControladorConfiguracion configPerfil) {
        PerfilJugador perfil = configPerfil.getPerfil();
        return new PerfilUnion(
                perfil.getUsername(),
                perfil.getAvatar() == null ? 0 : perfil.getAvatar().getIdAvatar());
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
