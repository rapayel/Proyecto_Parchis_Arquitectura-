package cu_crearpartida.controlador;

import cu_crearpartida.interfaces.IInterpretadorCrearPartida;
import cu_crearpartida.modelo.PerfilAnfitrion;
import java.util.Objects;
import java.util.function.Supplier;
import org.presentacion.interfaces.IInterpretadorCliente;

/**
 * Adapta la salida del caso de uso al contrato del intérprete cliente.
 *
 * El intérprete necesita también el perfil del anfitrión; se lo entrega el
 * caso de uso Configurar Perfil a través de un Supplier, sin que la pantalla
 * de configuración tenga que conocerlo.
 */
public final class AdaptadorInterpretadorCrearPartida implements IInterpretadorCrearPartida {

    private final IInterpretadorCliente interpretador;
    private final Supplier<PerfilAnfitrion> perfil;

    public AdaptadorInterpretadorCrearPartida(
            IInterpretadorCliente interpretador, Supplier<PerfilAnfitrion> perfil) {
        this.interpretador = Objects.requireNonNull(interpretador, "El intérprete es obligatorio.");
        this.perfil = Objects.requireNonNull(perfil, "El proveedor del perfil es obligatorio.");
    }

    @Override
    public void enviarCrearPartida(int fichasPorJugador, int casillasSegurasPorAla, int numeroSalidaDado) {
        PerfilAnfitrion anfitrion = perfil.get();
        if (anfitrion == null || anfitrion.nombre() == null || anfitrion.nombre().isBlank()) {
            throw new IllegalStateException("Configura tu perfil antes de crear la partida.");
        }
        interpretador.solicitarCrearPartida(
                anfitrion.nombre(),
                anfitrion.avatarId(),
                anfitrion.colorId(),
                fichasPorJugador,
                casillasSegurasPorAla,
                numeroSalidaDado);
    }
}
