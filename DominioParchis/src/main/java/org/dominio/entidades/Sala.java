/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.dominio.entidades;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author JeniferFl
 */
public class Sala {
   
    private String idSala;
    private String estado;
    private List<Jugador> jugadores;

    public Sala(String idSala) {
        if (idSala == null || idSala.isBlank()) {
            throw new IllegalArgumentException("El id de la sala es obligatorio.");
        }
        this.idSala = idSala;
        this.estado = "EN_ESPERA";
        this.jugadores = new ArrayList<>();
    }

    public synchronized List<Jugador> obtenerListaJugadores() {
        return new ArrayList<>(jugadores);
    }

    public synchronized void cambiarEstado(String nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public synchronized void eliminarJugador(int idJugador) {
        jugadores.removeIf(j -> j.getId() == idJugador);
    }

    //necesarios para que la sala se pueda llenar (CU "Unirse")
    public synchronized void agregarJugador(Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo.");
        }
        if (jugadores.size() >= 4) {
            throw new IllegalStateException("La sala está completa.");
        }
        if (buscarJugador(jugador.getId()) != null) {
            throw new IllegalStateException("Ese jugador ya está en la sala.");
        }
        jugadores.add(jugador);
    }

    // necesarios para que FachadaJuego valide
    public String getIdSala() {
        return idSala;
    }

    public synchronized String getEstado() {
        return estado;
    }

    public synchronized int cantidadJugadores() {
        return jugadores.size();
    }

    public synchronized boolean puedeIniciar() {
        return jugadores.size() >= 2 && jugadores.size() <= 4;
    }

    private Jugador buscarJugador(int idJugador) {
        for (Jugador j : jugadores) {
            if (j.getId() == idJugador) return j;
        }
        return null;
    }        
}
