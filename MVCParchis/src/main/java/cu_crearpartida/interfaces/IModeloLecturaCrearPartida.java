package cu_crearpartida.interfaces;

/**
 * Lectura del modelo que necesita la pantalla de configuración.
 *
 * Es una vista reducida del modelo de juego: solo expone las reglas que se
 * configuran en este caso de uso y el estado "partida creada".
 */
public interface IModeloLecturaCrearPartida {

    int getFichasPorJugador();

    int getCasillasSegurasPorAla();

    int getNumeroSalidaDado();

    boolean isPartidaCreada();

    void registrarObservador(ObservadorCrearPartida observador);
}
