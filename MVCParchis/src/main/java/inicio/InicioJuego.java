package inicio;

import controlador.ControladorConfiguracion;
import cu_crearpartida.CrearPartida;
import cu_crearpartida.modelo.PerfilAnfitrion;
import cu_unirsepartida.UnirsePartida;
import cu_unirsepartida.modelo.PerfilUnion;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import modelos.PerfilJugador;
import org.presentacion.mvc.AvataresCompartidos;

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
            // CU Crear Partida: usa el perfil guardado y el primer color de la paleta
            CrearPartida crearPartida = new CrearPartida(
                    () -> perfilParaCrear(configPerfil),
                    () -> ventanaInicio[0].setVisible(true),
                    () -> JOptionPane.showMessageDialog(
                            null,
                            "Partida creada. La sala de espera se abre en el siguiente caso de uso.",
                            "Parchís",
                            JOptionPane.INFORMATION_MESSAGE));
            ControladorInicio controlador = new ControladorInicio(
                    configPerfil::abrirConfigJugador,
                    () -> {
                        ventanaInicio[0].setVisible(false);
                        unirsePartida.abrir();
                    },
                    () -> {
                        ventanaInicio[0].setVisible(false);
                        crearPartida.abrir();
                    },
                    () -> System.exit(0));
            ventanaInicio[0] = new FrmInicio(controlador);
            ventanaInicio[0].setVisible(true);
        });
    }

    private static PerfilUnion perfilParaUnirse(ControladorConfiguracion configPerfil) {
        PerfilJugador perfil = configPerfil.getPerfil();
        return new PerfilUnion(
                perfil.getUsername(),
                avatarIdSeguro(perfil.getAvatar() == null ? 0 : perfil.getAvatar().getIdAvatar()));
    }

    private static PerfilAnfitrion perfilParaCrear(ControladorConfiguracion configPerfil) {
        PerfilJugador perfil = configPerfil.getPerfil();
        int avatarId = avatarIdSeguro(
                perfil.getAvatar() == null ? 0 : perfil.getAvatar().getIdAvatar());
        int colorId = configPerfil.getColoresJuego().getColores().get(0).getIdColor();
        return new PerfilAnfitrion(perfil.getUsername(), avatarId, colorId);
    }

    /** El id debe existir en el catálogo de Configurar Perfil. */
    private static int avatarIdSeguro(int avatarId) {
        return avatarId >= 1 && avatarId <= AvataresCompartidos.cantidad() ? avatarId : 1;
    }
}
