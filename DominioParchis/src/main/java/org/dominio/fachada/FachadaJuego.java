/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.dominio.fachada;

import org.dominio.control.ControlPartida;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.dominio.entidades.Jugador;
import org.dominio.entidades.Partida;

import org.dominio.entidades.Sala;
import org.dtos.ClasificacionFinalDTO;
import org.dtos.ResultadoLanzarDadoDTO;
import org.dtos.SeleccionarFichaDTO;
import org.dtos.LanzarDadoDTO;
import org.dtos.ResultadoSeleccionarFichaDTO;
import org.dominio.entidades.Tablero;
import org.dtos.IniciarPartidaDTO;
import org.dtos.resIniciarPartidaDTO;

/**
 * 
 * @author Equipo 1
 */
public class FachadaJuego implements IFachadaJuego {
    private Tablero tablero;
    
    private static FachadaJuego instancia;
    private Sala sala;
    private ControlPartida controlPartida;
    private final Map<Integer, Boolean> confirmaciones = new HashMap<>();
    private int fichasPorJugador = 4;
    private int casillasSegurasPorAla = 1;
    private int numeroSalidaDado = 5;

    public FachadaJuego(Sala sala) {
        this.sala = sala;
        this.controlPartida = new ControlPartida(sala);
    }

    
    
    public FachadaJuego(Tablero tablero) {
        this.tablero = tablero;
        this.sala = null;
        this.controlPartida = null;
    }
    
    public static synchronized FachadaJuego getInstancia(Sala sala){
        if(instancia == null){
            instancia = new FachadaJuego(sala);
        }
        return instancia;
    }
    

    @Override
    public ResultadoLanzarDadoDTO lanzarDado(LanzarDadoDTO dto) {
        if (tablero == null) {
            throw new IllegalStateException("La partida todavía no ha iniciado.");
        }
        Tablero.ResultadoLanzarDadoDominio res = tablero.lanzarDado(dto.getIdJugador());
        
        return new ResultadoLanzarDadoDTO(
                res.idJugador(),
                res.resultadoDado(),
                res.puedeVolverATirar(),
                res.puedeSacarFicha(),
                res.tieneMovimientoValido(),
                res.idFichaRegresada()
        );
    }

    @Override
    public ResultadoSeleccionarFichaDTO seleccionarFicha(SeleccionarFichaDTO dto) {
        if (tablero == null) {
            throw new IllegalStateException("La partida todavía no ha iniciado.");
        }
        Tablero.ResultadoSeleccionarFichaDominio res = tablero.seleccionarFicha(dto.getIdJugador(), dto.getIdFicha());
        
        return new ResultadoSeleccionarFichaDTO(
                res.idJugador(),
                res.idFicha(),
                res.posicionFicha(),
                res.capturo(),
                res.idJugadorFichaCapturada(),
                res.idFichaCapturada(),
                res.llegoAMeta(),
                res.cambioTurno(),
                res.esGanador()
        );
    }

    @Override
    public ClasificacionFinalDTO obtenerClasificacionFinal() {
        if (tablero == null) {
            throw new IllegalStateException("La partida todavía no ha iniciado.");
        }
        List<Jugador> clasificacion = tablero.obtenerClasificacionFinal();
        int[] ids = new int[clasificacion.size()];
        int[] puntos = new int[clasificacion.size()];
        for (int i = 0; i < clasificacion.size(); i++) {
            ids[i] = clasificacion.get(i).getId();
            puntos[i] = clasificacion.get(i).getPuntos();
        }
        return new ClasificacionFinalDTO(ids, puntos);
    }

    @Override
    public synchronized void configurarPartida(
            int fichasPorJugador,
            int casillasSegurasPorAla,
            int numeroSalidaDado) {
        if (fichasPorJugador < 3 || fichasPorJugador > 6
                || casillasSegurasPorAla < 1 || casillasSegurasPorAla > 5
                || numeroSalidaDado < 1 || numeroSalidaDado > 6) {
            throw new IllegalArgumentException("La configuración de la partida no es válida.");
        }
        this.fichasPorJugador = fichasPorJugador;
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        this.numeroSalidaDado = numeroSalidaDado;
    }

    @Override
    public resIniciarPartidaDTO iniciarPartida(IniciarPartidaDTO dto) {
    if (dto == null) return new resIniciarPartidaDTO(false, "Solicitud inválida.", new int[0], -1, 0);
    if (sala == null) return new resIniciarPartidaDTO(false, "La sala no está disponible.", new int[0], -1, 0);
    if (!"EN_ESPERA".equals(sala.getEstado())) {
        return new resIniciarPartidaDTO(false, "La sala no está en espera.", new int[0], -1, 0);
    }

    var jugadores = sala.obtenerListaJugadores();
    if (jugadores.size() < 2) {
        return new resIniciarPartidaDTO(false, "Se necesitan al menos 2 jugadores.", new int[0], -1, 0);
    }
    int idAdmin = jugadores.get(0).getId(); // admin = primero en entrar
    if (dto.getIdJugadorAdmin() != idAdmin) {
        return new resIniciarPartidaDTO(false, "Solo el administrador puede iniciar la partida.", new int[0], -1, 0);
    }

    // Con 4 jugadores se inicia de inmediato, sin confirmación
    if (jugadores.size() == 4) {
        return iniciarPartidaAutomatica();
    }

    // 2 o 3 jugadores pide confirmación
    sala.cambiarEstado("CONFIRMANDO");
    confirmaciones.clear();
    confirmaciones.put(idAdmin, true); // el admin ya confirmó al pulsar iniciar
    return new resIniciarPartidaDTO(false, "SOLICITAR_CONFIRMACION", new int[0], -1, jugadores.size());
}

    /**
     * Inicia la partida sin pedir confirmación. Se usa cuando la sala se llena
     * con los 4 jugadores (autoinicio) o cuando el admin inicia con 4 presentes.
     */
    @Override
    public synchronized resIniciarPartidaDTO iniciarPartidaAutomatica() {
        if (sala == null) {
            return new resIniciarPartidaDTO(false, "La sala no está disponible.", new int[0], -1, 0);
        }
        // Se permite iniciar automáticamente si la sala está esperando o si
        // ya se estaba pidiendo confirmación (llega el cuarto jugador).
        String estado = sala.getEstado();
        if (!"EN_ESPERA".equals(estado) && !"CONFIRMANDO".equals(estado)) {
            return new resIniciarPartidaDTO(false, "La sala no está en espera.", new int[0], -1, 0);
        }

        var jugadores = sala.obtenerListaJugadores();
        if (jugadores.size() < 2) {
            return new resIniciarPartidaDTO(false, "Se necesitan al menos 2 jugadores.", new int[0], -1, 0);
        }

        // Si había una confirmación en curso, el cuarto jugador la cancela.
        confirmaciones.clear();

        Partida partida = controlPartida.iniciarPartida(
                sala.obtenerListaJugadores(),
                numeroSalidaDado,
                casillasSegurasPorAla,
                fichasPorJugador);
        this.tablero = partida.getTablero();
        return new resIniciarPartidaDTO(true, "Partida iniciada",
                partida.getOrdenTurnos(),
                partida.getIdJugadorTurnoActual(),
                jugadores.size());
    }

    @Override
    public synchronized boolean registrarConfirmacion(int idJugador, boolean res) {
    if (sala == null) return false;
    // Si la partida ya no está esperando confirmaciones (por ejemplo, ya
    // arrancó automáticamente con el cuarto jugador), se ignora la respuesta.
    if (!"CONFIRMANDO".equals(sala.getEstado())) return true;
    if (!res) {
        confirmaciones.clear();
        sala.cambiarEstado("EN_ESPERA");
        return false; // cancelada
    }
    confirmaciones.put(idJugador, true);
    return true;
}

    public synchronized boolean validarConfirmaciones() {
        if (sala == null) return false;
        for (org.dominio.entidades.Jugador j : sala.obtenerListaJugadores()) {
            if (!Boolean.TRUE.equals(confirmaciones.get(j.getId()))) return false;
        }
        return true;
    }
    
    public synchronized resIniciarPartidaDTO confirmarEIniciarSiCorresponde() {
    // Evita reiniciar una partida que ya arrancó (por ejemplo, autoinicio con 4).
    if (sala == null || !"CONFIRMANDO".equals(sala.getEstado())) {
        return new resIniciarPartidaDTO(false, "ESPERANDO_CONFIRMACIONES", new int[0], -1, 0);
    }
    if (!validarConfirmaciones()) {
        return new resIniciarPartidaDTO(false, "ESPERANDO_CONFIRMACIONES", new int[0], -1, 0);
    }
    Partida partida = controlPartida.iniciarPartida(
            sala.obtenerListaJugadores(),
            numeroSalidaDado,
            casillasSegurasPorAla,
            fichasPorJugador);
    this.tablero = partida.getTablero();
    return new resIniciarPartidaDTO(true, "Partida iniciada",
            partida.getOrdenTurnos(),
            partida.getIdJugadorTurnoActual(),
            sala.obtenerListaJugadores().size());
    }    
    
}