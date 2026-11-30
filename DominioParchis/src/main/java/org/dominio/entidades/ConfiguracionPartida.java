package org.dominio.entidades;

/**
 * Reglas que definió el Jugador Admin al crear la partida. Los invitados las
 * aceptan al unirse y no las pueden cambiar.
 *
 * @author Equipo 1
 */
public class ConfiguracionPartida {
    private final int fichasPorJugador;
    private final int casillasSegurasPorAla;
    private final int numeroParaSacarFicha;

    public ConfiguracionPartida(int fichasPorJugador, int casillasSegurasPorAla, int numeroParaSacarFicha) {
        if (fichasPorJugador < 3 || fichasPorJugador > 6) {
            throw new IllegalArgumentException("Cada jugador debe tener entre 3 y 6 fichas.");
        }
        if (casillasSegurasPorAla < 1 || casillasSegurasPorAla > 5) {
            throw new IllegalArgumentException("El número de casillas seguras debe estar entre 1 y 5.");
        }
        if (numeroParaSacarFicha < 1 || numeroParaSacarFicha > 6) {
            throw new IllegalArgumentException("El número para sacar ficha debe estar entre 1 y 6.");
        }
        this.fichasPorJugador = fichasPorJugador;
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        this.numeroParaSacarFicha = numeroParaSacarFicha;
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
}
