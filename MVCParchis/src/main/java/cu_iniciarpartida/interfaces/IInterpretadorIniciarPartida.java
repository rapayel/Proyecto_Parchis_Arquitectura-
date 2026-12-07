package cu_iniciarpartida.interfaces;

/**
 * Salida del caso de uso Iniciar Partida.
 * El administrador solicita iniciar y los invitados responden la confirmación.
 */
public interface IInterpretadorIniciarPartida {
    void solicitarIniciarPartida();

    void enviarRespuestaConfirmacion(boolean listo);
}
