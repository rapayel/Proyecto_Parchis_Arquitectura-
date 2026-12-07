/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.dominio.entidades;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 
 * @author Equipo 1
 */
public class Jugador {
    private int id;
    private String nombre;
    private String avatar;
    private List<Ficha> fichas;
    private int puntos;

    public Jugador(int id, String nombre, String avatar, List<Ficha> fichas) {
        if (fichas == null || fichas.isEmpty()) {
            throw new IllegalArgumentException("El jugador debe crearse con sus fichas correspondientes.");
        }
        if (fichas.size() < 3 || fichas.size() > 6) {
            throw new IllegalArgumentException("El jugador debe contar entre 3 y 6 fichas.");
        }

        this.id = id;
        this.nombre = nombre;
        this.avatar = avatar;
        this.fichas = new ArrayList<>();

        for (Ficha ficha : fichas) {
            agregarFicha(ficha);
        }
    }

    private void agregarFicha(Ficha ficha) {
        if (ficha == null) {
            throw new IllegalArgumentException("La ficha no puede ser nula.");
        }
        ficha.setJugador(this);
        this.fichas.add(ficha);
    }

    public Ficha obtenerFicha(int idFicha) {
        for (Ficha ficha : fichas) {
            if (ficha.getId() == idFicha) {
                return ficha;
            }
        }
        return null;
    }

    public List<Ficha> getFichas() {
        return Collections.unmodifiableList(fichas);
    }

    public void configurarCantidadFichas(int cantidad) {
        if (cantidad < 3 || cantidad > 6) {
            throw new IllegalArgumentException("La cantidad de fichas debe estar entre 3 y 6.");
        }
        if (fichas.size() == cantidad) {
            return;
        }
        for (Ficha ficha : fichas) {
            if (!ficha.estaEnSalida()) {
                throw new IllegalStateException("No se puede cambiar la cantidad de fichas durante la partida.");
            }
        }

        List<Ficha> configuradas = new ArrayList<>(cantidad);
        for (int i = 0; i < cantidad; i++) {
            Ficha ficha = i < fichas.size()
                    ? fichas.get(i)
                    : new Ficha(id * 10 + i + 1, this);
            ficha.setJugador(this);
            configuradas.add(ficha);
        }
        fichas = configuradas;
    }

    public Ficha obtenerFichaEnJuegoDistintaDe(Ficha fichaExcluida) {
        for (Ficha ficha : fichas) {
            if (ficha.estaEnJuego() && ficha != fichaExcluida) {
                return ficha;
            }
        }
        return null;
    }

    public boolean tieneFichaEnJuego() {
        for (Ficha ficha : fichas) {
            if (ficha.estaEnJuego()) {
                return true;
            }
        }
        return false;
    }

    public boolean tieneFichasEnSalida() {
        for (Ficha ficha : fichas) {
            if (ficha.estaEnSalida()) {
                return true;
            }
        }
        return false;
    }

    public boolean todasLlegaronAMeta() {
        for (Ficha ficha : fichas) {
            if (!ficha.estaEnMeta()) {
                return false;
            }
        }
        return true;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPerfilCompleto() {
        return nombre + " (" + avatar + ")";
    }

    public int getPuntos() {
        return puntos;
    }

    public void agregarPuntos(int puntos) {
        if (puntos < 0) {
            throw new IllegalArgumentException("Los puntos agregados no pueden ser negativos.");
        }
        this.puntos = Math.addExact(this.puntos, puntos);
    }
}