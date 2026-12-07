package cu_unirsepartida.interfaces;

import java.util.List;
import org.dtos.EstadoSalaDTO;

/**
 * Lo que la vista puede leer del modelo de Unirse a Partida.
 *
 * @author Dario
 */
public interface IModeloLecturaUnirse {
    void registrarObservador(ObservadorUnirse observador);
    void removerObservador(ObservadorUnirse observador);

    EstadoUnion getEstadoUnion();
    EstadoSalaDTO getSala();
    int getIdJugadorLocal();
    boolean isConexionActiva();
    boolean puedeSolicitarUnirse();
    List<String> getNombresOcupados();
    List<Integer> getAvataresOcupados();
    String getMensajeEstado();
    String getMensajeError();
    long getVersionMensajeError();

    // Provisional, del CU Iniciar Partida: se quita cuando ese caso de uso se conecte.
    boolean puedeSolicitarInicio();
    boolean isConfirmacionInicioPendiente();
    int getVersionSolicitudConfirmacion();
}
