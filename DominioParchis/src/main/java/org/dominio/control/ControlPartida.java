/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.dominio.control;

import java.util.List;
import org.dominio.entidades.Jugador;
import org.dominio.entidades.Partida;
import org.dominio.entidades.Sala;

/**
 *
 * @author JeniferFl
 */
public class ControlPartida {
    private Partida partida;
    private Sala sala;
    
    public ControlPartida(Sala sala){
        if(sala == null){
            throw new IllegalArgumentException("La sala es obligatoria");
        }
        this.sala = sala;
    }
    
    public synchronized Partida iniciarPartida(List<Jugador> jugadores){
        this.partida = new Partida(jugadores);
        this.partida.inicializarTablero();
        this.partida.asignarPrimerTurno();
        this.partida.cambiarEstado("EN_CURSO");
        this.sala.cambiarEstado("EN_CURSO");
        return this.partida;
    }

    public Partida getPartida() {
        return partida;
    }
}
