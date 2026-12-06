/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.dtos;

/**
 *
 * @author 52644
 */
public class resIniciarPartidaDTO implements IDTO{
    private static final long serialVersionUID = 1L;
    private boolean exito;
    private String mensaje;
    private int[] ordenTurnos; //Orden aleatorio para el primer turno
    private int idPrimerTurno;
    private int numeroJugadores;

    public resIniciarPartidaDTO(boolean exito, String mensaje, int[] ordenTurnos, int idPrimerTurno, int numeroJugadores) {
        this.exito = exito;
        this.mensaje = mensaje;
        this.ordenTurnos = ordenTurnos;
        this.idPrimerTurno = idPrimerTurno;
        this.numeroJugadores = numeroJugadores;
    }

    public boolean isExito() {
        return exito;
    }

    public String getMensaje() {
        return mensaje;
    }

    public int[] getOrdenTurnos() {
        return ordenTurnos;
    }

    public int getIdPrimerTurno() {
        return idPrimerTurno;
    }

    public int getNumeroJugadores() {
        return numeroJugadores;
    }
    
    
}
