/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package modelos;

import interfaces.IObservador;
import interfaces.ISujetoObservado;
import java.util.ArrayList;
import java.util.List;

/**
 * Los modelos heredan de esta clase y notifican a sus
 * observadores cada vez que cambian
 *
 * @author Edgar Urias
 */
public abstract class SujetoObservado implements ISujetoObservado {

    private final List<IObservador> observadores;

    protected SujetoObservado() {
        this.observadores = new ArrayList<>();
    }

    @Override
    public void agregarObservador(IObservador obs) {
        if (obs != null && !observadores.contains(obs)) {
            observadores.add(obs);
        }
    }

    @Override
    public void eliminarObservador(IObservador obs) {
        observadores.remove(obs);
    }

    @Override
    public void notificarObservadores() {
        // copia para evitar errores si un observador
        // se da de baja mientras se recorre la lista
        //lo cual podria ser raro
        for (IObservador obs : new ArrayList<>(observadores)) {
            obs.actualizar();
        }
    }
}
