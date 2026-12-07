package cu_iniciarpartida.interfaces;

/** Vista de lectura del modelo para el caso de uso (según diagrama). */
public interface ModeloLectura {
    int getIdJugadorTurnoAct();
    String getEstadoSala();
    boolean isPartidaIniciada();
}
