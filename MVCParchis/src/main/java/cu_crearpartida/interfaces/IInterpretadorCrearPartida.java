package cu_crearpartida.interfaces;

/**
 * Salida del caso de uso: envía la solicitud de creación al servidor.
 *
 * El perfil del anfitrión lo aporta el adaptador, por lo que la vista y el
 * controlador solo trabajan con las tres reglas de la partida.
 */
@FunctionalInterface
public interface IInterpretadorCrearPartida {
    void enviarCrearPartida(int fichasPorJugador, int casillasSegurasPorAla, int numeroSalidaDado);
}
