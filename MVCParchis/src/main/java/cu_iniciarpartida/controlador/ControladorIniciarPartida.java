package cu_iniciarpartida.controlador;

import cu_iniciarpartida.interfaces.IInterpretadorIniciarPartida;
import cu_iniciarpartida.modelo.ModeloIniciarPartida;
import java.util.Objects;
import java.util.function.Consumer;
import org.presentacion.interfaces.IInterpretadorCliente;

/**
 * Controlador del caso de uso Iniciar Partida.
 *
 * El admin solicita iniciar y los demás jugadores responden la confirmación.
 * La validación de reglas (mínimo de jugadores, quién es admin, 4 automáticos)
 * la realiza el servidor/dominio; aquí solo se envía la intención.
 */
public final class ControladorIniciarPartida {

    private final ModeloIniciarPartida modelo;
    private final IInterpretadorIniciarPartida interpretador;
    private final Consumer<String> mostrarError;

    public ControladorIniciarPartida(
            ModeloIniciarPartida modelo,
            IInterpretadorIniciarPartida interpretador,
            Consumer<String> mostrarError) {
        this.modelo = Objects.requireNonNull(modelo, "El modelo es obligatorio.");
        this.interpretador = Objects.requireNonNull(interpretador, "El intérprete es obligatorio.");
        this.mostrarError = Objects.requireNonNull(mostrarError, "La acción de mostrar errores es obligatoria.");
    }

    public void solicitarIniciarPartida() {
        try {
            if (!modelo.isConexionActiva()) {
                throw new IllegalStateException("No hay conexión activa con el servidor.");
            }
            if (modelo.isPartidaIniciada()) {
                throw new IllegalStateException("La partida ya fue iniciada.");
            }
            if (modelo.getIdJugadorLocal() != 1) {
                throw new IllegalStateException("Solo el administrador puede iniciar la partida.");
            }
            if (modelo.getNumeroJugadores() < 2) {
                throw new IllegalStateException("Se necesitan al menos 2 jugadores para iniciar.");
            }
            interpretador.solicitarIniciarPartida();
        } catch (RuntimeException e) {
            mostrarError.accept(e.getMessage());
        }
    }

    public void responderConfirmacion(boolean listo) {
        try {
            interpretador.enviarRespuestaConfirmacion(listo);
        } catch (RuntimeException e) {
            mostrarError.accept(e.getMessage());
        }
    }

    public ModeloIniciarPartida getModelo() {
        return modelo;
    }

    /**
     * Adaptador al intérprete cliente real del proyecto.
     */
    public static IInterpretadorIniciarPartida adaptar(IInterpretadorCliente interpretadorCliente) {
        Objects.requireNonNull(interpretadorCliente, "El intérprete cliente es obligatorio.");
        return new IInterpretadorIniciarPartida() {
            @Override
            public void solicitarIniciarPartida() {
                interpretadorCliente.solicitarIniciarPartida();
            }

            @Override
            public void enviarRespuestaConfirmacion(boolean listo) {
                interpretadorCliente.enviarRespuestaConfirmacion(listo);
            }
        };
    }
}
