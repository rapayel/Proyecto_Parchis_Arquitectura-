package cu_crearpartida.modelo;

import cu_crearpartida.interfaces.IModeloLecturaCrearPartida;
import cu_crearpartida.interfaces.ObservadorCrearPartida;
import org.presentacion.mvc.ModeloJuego;

/**
 * Modelo del caso de uso Crear Partida.
 *
 * Extiende ModeloJuego para que las respuestas del servidor
 * (PartidaCreadaDTO) se apliquen al mismo modelo que usa el resto del juego,
 * y expone solo la parte que le interesa a esta pantalla.
 */
public final class ModeloCrearPartida extends ModeloJuego implements IModeloLecturaCrearPartida {

    public static final int MIN_FICHAS = 3;
    public static final int MAX_FICHAS = 6;
    public static final int MIN_SEGURAS = 1;
    public static final int MAX_SEGURAS = 5;
    public static final int MIN_DADO = 1;
    public static final int MAX_DADO = 6;

    /** Valida los rangos antes de enviar la solicitud al servidor. */
    public boolean validarRangosConfiguracion(DatosConfiguracionPartida datos) {
        if (datos == null) {
            return false;
        }
        return datos.fichasPorJugador() >= MIN_FICHAS && datos.fichasPorJugador() <= MAX_FICHAS
                && datos.casillasSegurasPorAla() >= MIN_SEGURAS
                && datos.casillasSegurasPorAla() <= MAX_SEGURAS
                && datos.numeroSalidaDado() >= MIN_DADO && datos.numeroSalidaDado() <= MAX_DADO;
    }

    @Override
    public boolean isPartidaCreada() {
        return isConfigurada();
    }

    @Override
    public void registrarObservador(ObservadorCrearPartida observador) {
        if (observador != null) {
            super.registrarObservador(modelo -> observador.update(this));
        }
    }
}
