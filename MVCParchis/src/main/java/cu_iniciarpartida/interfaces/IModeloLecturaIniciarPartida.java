package cu_iniciarpartida.interfaces;

public interface IModeloLecturaIniciarPartida {
    int getIdJugadorLocal();
    int getIdJugadorTurnoAct();
    int getNumeroJugadores();
    boolean isPartidaIniciada();
    boolean isConexionActiva();
    String getMensajeEstado();
    int getVersionSolicitudConfirmacion();

    void registrarObservador(ObservadorIniciarPartida observador);
}
