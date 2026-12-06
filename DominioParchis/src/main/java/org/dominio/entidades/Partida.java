/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.dominio.entidades;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;
import java.util.List;

/**
 *
 * @author JeniferFl
 */
public class Partida {
    private String idPartida;
    private String estado;
    private Tablero tablero;
    private List<Jugador> jugadores;
    private int idJugadorTurnoAct;

    public Partida(List<Jugador> jugadores) {
        if (jugadores == null || jugadores.size() < 2 || jugadores.size() > 4) {
            throw new IllegalArgumentException("La partida requiere entre 2 y 4 jugadores.");
        }
        this.idPartida = UUID.randomUUID().toString();
        this.estado = "EN_ESPERA";
        this.jugadores = new ArrayList<>(jugadores);
    }

    public Tablero inicializarTablero() {
        Collections.shuffle(this.jugadores); // orden aleatorio de turnos
        this.tablero = new Tablero(this.jugadores, 5, 1);
        return this.tablero;
    }

    public int asignarPrimerTurno() {
        if (tablero == null) {
            throw new IllegalStateException("El tablero no está inicializado.");
        }
        this.idJugadorTurnoAct = tablero.getJugadorTurnoActual().getId();
        return idJugadorTurnoAct;
    }

    public void cambiarEstado(String nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public int getIdJugadorTurnoActual() {
        return idJugadorTurnoAct;
    }
    
    public int[] getOrdenTurnos() {
    int[] orden = new int[jugadores.size()];
    for (int i = 0; i < jugadores.size(); i++) {
        orden[i] = jugadores.get(i).getId();
    }
    return orden;
}
}