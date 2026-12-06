/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.dtos;

/**
 *
 * @author JeniferFl
 */
public class respuestaConfirmacionDTO implements IDTO{
    private static final long serialVersionUID = 1L;
    private int idJugador;
    private boolean respuesta;

    public respuestaConfirmacionDTO(int idJugador, boolean respuesta) {
        this.idJugador = idJugador;
        this.respuesta = respuesta;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public boolean isRespuesta() {
        return respuesta;
    }
   
}
