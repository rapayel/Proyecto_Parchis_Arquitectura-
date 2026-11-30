package org.dtos;

import java.io.Serializable;

/**
 * Datos visibles de un jugador inscrito en la sala de espera.
 *
 * @author Equipo 1
 */
public class JugadorSalaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int idJugador;
    private final String nombre;
    private final String avatar;

    public JugadorSalaDTO(int idJugador, String nombre, String avatar) {
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.avatar = avatar;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public String getNombre() {
        return nombre;
    }

    public String getAvatar() {
        return avatar;
    }
}
