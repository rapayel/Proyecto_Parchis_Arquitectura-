/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.dtos;

/**
 *
 * @author JeniferFl
 */
public class solicitudConfirmacionDTO implements IDTO{
    private static final long serialVersionUID = 1L;
    private int idJugadorAdmin;
    private String idSala;

    public solicitudConfirmacionDTO(int idJugadorAdmin, String idSala) {
        this.idJugadorAdmin = idJugadorAdmin;
        this.idSala = idSala;
    }

    public int getIdJugadorAdmin() {
        return idJugadorAdmin;
    }

    public String getIdSala() {
        return idSala;
    }
    
    
}
