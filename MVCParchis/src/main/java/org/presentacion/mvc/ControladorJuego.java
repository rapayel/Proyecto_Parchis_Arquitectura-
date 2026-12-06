package org.presentacion.mvc;

import org.presentacion.interfaces.IInterpretadorCliente;

/**
 * 
 * @author Equipo 1
 */
public class ControladorJuego {
    private final IInterpretadorCliente interpretador;

    public ControladorJuego(IInterpretadorCliente interpretador) {
        if (interpretador == null) {
            throw new IllegalArgumentException("El intérprete cliente es obligatorio.");
        }
        this.interpretador = interpretador;
    }

    public void lanzarDado() {
        interpretador.solicitarLanzarDado();
    }

    public void seleccionarFicha(int idFicha) {
        interpretador.solicitarSeleccionarFicha(idFicha);
    }

    public void unirsePartida(PerfilJugador perfil) {
        if (perfil != null) {
            interpretador.solicitarUnirsePartida(
                    perfil.getNombre(),
                    perfil.getAvatarId(),
                    perfil.getColorId());
        }
    }

    public void crearPartida(DatosCreacionPartida datos) {
        if (datos == null) {
            return;
        }
        PerfilJugador perfil = datos.getPerfil();
        interpretador.solicitarCrearPartida(
                perfil.getNombre(),
                perfil.getAvatarId(),
                perfil.getColorId(),
                datos.getFichasPorJugador(),
                datos.getCasillasSegurasPorAla(),
                datos.getNumeroSalidaDado());
    }

    public void responderSolicitudUnion(int idJugador, boolean aceptar) {
        interpretador.responderSolicitudUnion(idJugador, aceptar);
    }

    public void solicitarInicio() {
        interpretador.solicitarInicio();
    }

    public void confirmarInicio(boolean aceptar) {
        interpretador.confirmarInicio(aceptar);
    }

    /** CU Iniciar Partida: solicita el inicio al servidor. */
    public void iniciarPartida() {
        interpretador.solicitarIniciarPartida();
    }

    /** CU Iniciar Partida: envía la respuesta "listo" del jugador. */
    public void responderConfirmacion(boolean listo) {
        interpretador.enviarRespuestaConfirmacion(listo);
    }
}
