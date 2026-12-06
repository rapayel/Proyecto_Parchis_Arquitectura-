package cu_crearpartida.controlador;

import cu_crearpartida.interfaces.IInterpretadorCrearPartida;
import cu_crearpartida.modelo.DatosConfiguracionPartida;
import cu_crearpartida.modelo.ModeloCrearPartida;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Controlador del caso de uso Crear Partida.
 *
 * Recibe los datos del panel, valida los rangos y delega el envío al
 * intérprete. La sala de espera es responsabilidad de otro caso de uso: aquí
 * solo se avisa mediante el Runnable alPartidaCreada.
 */
public final class ControladorCrearPartida {

    private final ModeloCrearPartida modelo;
    private final IInterpretadorCrearPartida interpretador;
    private Consumer<String> mostrarError;
    private final Runnable alCancelar;
    private final Runnable alPartidaCreada;
    private final Runnable alDesconectar;
    private boolean solicitudEnviada;

    public ControladorCrearPartida(
            ModeloCrearPartida modelo,
            IInterpretadorCrearPartida interpretador,
            Consumer<String> mostrarError,
            Runnable alCancelar,
            Runnable alPartidaCreada,
            Runnable alDesconectar) {
        this.modelo = Objects.requireNonNull(modelo, "El modelo es obligatorio.");
        this.interpretador = Objects.requireNonNull(interpretador, "El intérprete es obligatorio.");
        this.mostrarError = Objects.requireNonNull(mostrarError, "La acción de mostrar errores es obligatoria.");
        this.alCancelar = Objects.requireNonNull(alCancelar, "La acción de cancelar es obligatoria.");
        this.alPartidaCreada = Objects.requireNonNull(alPartidaCreada, "La acción de abrir la sala es obligatoria.");
        this.alDesconectar = Objects.requireNonNull(alDesconectar, "La acción de desconectar es obligatoria.");
    }

    /** Permite a la ventana enrutar los errores a su propio diálogo. */
    public void setMostrarError(Consumer<String> mostrarError) {
        this.mostrarError = Objects.requireNonNull(mostrarError, "La acción de mostrar errores es obligatoria.");
    }

    public void crearPartida(DatosConfiguracionPartida datos) {
        if (!modelo.validarRangosConfiguracion(datos)) {
            mostrarError.accept("Revisa los valores: fichas 3-6, seguras 1-5 y dado 1-6.");
            return;
        }
        if (solicitudEnviada) {
            return;
        }
        try {
            interpretador.enviarCrearPartida(
                    datos.fichasPorJugador(),
                    datos.casillasSegurasPorAla(),
                    datos.numeroSalidaDado());
            solicitudEnviada = true;
        } catch (RuntimeException e) {
            mostrarError.accept(e.getMessage());
        }
    }

    public void cancelar() {
        alDesconectar.run();
        alCancelar.run();
    }

    /** Avisa de que el servidor confirmó la partida (lo observa la ventana). */
    public void abrirSalaEspera() {
        alPartidaCreada.run();
    }

    public ModeloCrearPartida getModelo() {
        return modelo;
    }
}
