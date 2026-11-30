package org.dtos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estado de la partida y de su sala. El servidor lo manda como bienvenida al
 * conectarse un cliente y a todos cada vez que cambia la sala.
 *
 * @author Equipo 1
 */
public class DatosPartidaDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final String estado;
    private final int maxJugadores;
    private final int fichasPorJugador;
    private final int casillasSegurasPorAla;
    private final int numeroParaSacarFicha;
    // Se guarda como ArrayList porque es la única lista que permite el filtro de CodeDesc.
    private final ArrayList<JugadorSalaDTO> jugadores;

    public DatosPartidaDTO(
            String estado,
            int maxJugadores,
            int fichasPorJugador,
            int casillasSegurasPorAla,
            int numeroParaSacarFicha,
            List<JugadorSalaDTO> jugadores) {
        this.estado = estado;
        this.maxJugadores = maxJugadores;
        this.fichasPorJugador = fichasPorJugador;
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        this.numeroParaSacarFicha = numeroParaSacarFicha;
        this.jugadores = new ArrayList<>(jugadores);
    }

    public String getEstado() {
        return estado;
    }

    public int getMaxJugadores() {
        return maxJugadores;
    }

    public int getFichasPorJugador() {
        return fichasPorJugador;
    }

    public int getCasillasSegurasPorAla() {
        return casillasSegurasPorAla;
    }

    public int getNumeroParaSacarFicha() {
        return numeroParaSacarFicha;
    }

    public List<JugadorSalaDTO> getJugadores() {
        return Collections.unmodifiableList(jugadores);
    }

    public List<String> getAvataresOcupados() {
        List<String> ocupados = new ArrayList<>();
        for (JugadorSalaDTO jugador : jugadores) {
            ocupados.add(jugador.getAvatar());
        }
        return ocupados;
    }

    public boolean tieneCupo() {
        return jugadores.size() < maxJugadores;
    }
}
