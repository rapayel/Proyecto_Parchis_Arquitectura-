package org.dominio.entidades;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Partida a la que se unen los jugadores. Decide quién puede entrar y crea el
 * tablero cuando se completa el cupo.
 *
 * @author Equipo 1
 */
public class Partida {
    private static final int MAX_LETRAS_NOMBRE = 20;

    private EstadoPartida estado;
    private final ConfiguracionPartida configuracion;
    private final List<Jugador> jugadores;
    private final int maxJugadores;
    private Tablero tablero;

    public Partida(ConfiguracionPartida configuracion, int maxJugadores) {
        if (configuracion == null) {
            throw new IllegalArgumentException("La partida debe tener una configuración.");
        }
        if (maxJugadores < 2 || maxJugadores > 4) {
            throw new IllegalArgumentException("La partida requiere entre 2 y 4 jugadores.");
        }
        this.configuracion = configuracion;
        this.maxJugadores = maxJugadores;
        this.jugadores = new ArrayList<>();
        this.estado = EstadoPartida.EN_ESPERA;
    }

    /**
     * Inscribe a un jugador. Si con él se completa el cupo, la partida inicia.
     */
    public ResultadoUnirseDominio agregarJugador(int idJugador, String nombre, String avatar) {
        if (!estaEnEspera()) {
            throw new IllegalStateException("La partida ya inició.");
        }
        if (!tieneCupo()) {
            throw new IllegalStateException("La partida está llena.");
        }
        if (idJugador < 1 || idJugador > maxJugadores) {
            throw new IllegalArgumentException("El identificador del jugador no es válido.");
        }
        if (buscarJugador(idJugador) != null) {
            throw new IllegalStateException("Ya estás inscrito en esta partida.");
        }
        validarPerfil(nombre, avatar);

        jugadores.add(new Jugador(idJugador, nombre.trim(), avatar, crearFichas(idJugador)));
        // El turno y la casilla de salida dependen de la posición en la lista,
        // por eso se ordena por id y no por el orden de inscripción.
        jugadores.sort(Comparator.comparingInt(Jugador::getId));

        if (estaCompleta()) {
            iniciar();
        }
        return new ResultadoUnirseDominio(idJugador, maxJugadores, estado == EstadoPartida.EN_CURSO);
    }

    /**
     * Saca de la sala a un jugador que se desconectó antes de iniciar.
     */
    public boolean retirarJugador(int idJugador) {
        if (!estaEnEspera()) {
            return false;
        }
        return jugadores.removeIf(jugador -> jugador.getId() == idJugador);
    }

    public boolean estaEnEspera() {
        return estado == EstadoPartida.EN_ESPERA;
    }

    public boolean tieneCupo() {
        return jugadores.size() < maxJugadores;
    }

    public boolean estaCompleta() {
        return jugadores.size() == maxJugadores;
    }

    private void validarPerfil(String nombre, String avatar) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio.");
        }
        if (nombre.trim().length() > MAX_LETRAS_NOMBRE) {
            throw new IllegalArgumentException(
                    "El nombre no puede tener más de " + MAX_LETRAS_NOMBRE + " letras.");
        }
        if (avatar == null || avatar.isBlank()) {
            throw new IllegalArgumentException("El avatar del jugador es obligatorio.");
        }
        for (Jugador inscrito : jugadores) {
            if (inscrito.getNombre().equalsIgnoreCase(nombre.trim())) {
                throw new IllegalStateException("El nombre \"" + nombre.trim() + "\" ya está en uso.");
            }
            if (inscrito.getAvatar().equals(avatar)) {
                throw new IllegalStateException("El avatar elegido ya está en uso.");
            }
        }
    }

    private List<Ficha> crearFichas(int idJugador) {
        List<Ficha> fichas = new ArrayList<>();
        for (int numeroFicha = 1; numeroFicha <= configuracion.getFichasPorJugador(); numeroFicha++) {
            fichas.add(new Ficha(idJugador * 10 + numeroFicha, null));
        }
        return fichas;
    }

    private void iniciar() {
        tablero = new Tablero(
                jugadores,
                configuracion.getNumeroParaSacarFicha(),
                configuracion.getCasillasSegurasPorAla());
        estado = EstadoPartida.EN_CURSO;
    }

    private Jugador buscarJugador(int idJugador) {
        for (Jugador jugador : jugadores) {
            if (jugador.getId() == idJugador) {
                return jugador;
            }
        }
        return null;
    }

    public List<Jugador> getJugadores() {
        return Collections.unmodifiableList(jugadores);
    }

    public int getMaxJugadores() {
        return maxJugadores;
    }

    public ConfiguracionPartida getConfiguracion() {
        return configuracion;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public Tablero getTablero() {
        return tablero;
    }
}
