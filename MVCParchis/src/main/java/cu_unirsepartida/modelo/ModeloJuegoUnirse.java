package cu_unirsepartida.modelo;

import org.dtos.EstadoSalaDTO;
import org.dtos.IDTO;
import org.presentacion.mvc.ModeloJuego;

/**
 * El ModeloJuego del equipo, más la última sala que mandó el servidor.
 *
 * ModeloJuego guarda los datos de la sala pero no dice qué lugares están
 * ocupados; esta subclase conserva el EstadoSalaDTO completo para Unirse a
 * Partida sin cambiar la clase del equipo. El tablero la usa como un
 * ModeloJuego normal.
 *
 * @author Dario
 */
public class ModeloJuegoUnirse extends ModeloJuego {
    private volatile EstadoSalaDTO ultimaSala;
    private long versionBaseTablero;

    /**
     * Se llama al abrir el tablero: los avisos que ya se mostraron en Unirse a
     * Partida no se vuelven a mostrar ahí.
     */
    public synchronized void iniciarTablero() {
        versionBaseTablero = super.getVersionMensajeError();
    }

    @Override
    public synchronized long getVersionMensajeError() {
        return super.getVersionMensajeError() - versionBaseTablero;
    }

    @Override
    public synchronized void recibirDTO(IDTO dto) {
        if (dto instanceof EstadoSalaDTO sala) {
            ultimaSala = sala;
        }
        super.recibirDTO(dto);
    }

    public EstadoSalaDTO getUltimaSala() {
        return ultimaSala;
    }
}
