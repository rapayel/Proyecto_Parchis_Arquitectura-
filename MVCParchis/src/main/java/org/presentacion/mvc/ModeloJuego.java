package org.presentacion.mvc;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.SwingUtilities;
import org.dtos.AsignacionJugadorDTO;
import org.dtos.ClasificacionFinalDTO;
import org.dtos.EstadoSalaDTO;
import org.dtos.ErrorJuegoDTO;
import org.dtos.IDTO;
import org.dtos.PartidaCreadaDTO;
import org.dtos.ResultadoSolicitudUnionDTO;
import org.dtos.ResultadoLanzarDadoDTO;
import org.dtos.ResultadoSeleccionarFichaDTO;
import org.dtos.SolicitudUnionDTO;
import org.dtos.resIniciarPartidaDTO;
import org.dtos.solicitudConfirmacionDTO;
import org.presentacion.interfaces.IModeloLectura;
import org.presentacion.interfaces.Observador;

public class ModeloJuego implements IModeloLectura {
    private final List<Observador> observadores = new CopyOnWriteArrayList<>();
    private int numeroJugadores;
    private int fichasPorJugador = 4;
    private int casillasSegurasPorAla = 1;
    private int numeroSalidaDado = 5;
    private int idJugadorLocal = -1;
    private int idJugadorTurnoActual = 1;
    private int idJugadorUltimaJugada = -1;
    private int idJugadorGanador = -1;
    private int[] idsClasificacionFinal = new int[0];
    private int[] puntosClasificacionFinal = new int[0];
    private int idFichaSeleccionada = -1;
    private int posicionFicha = -1;
    private int idFichaRegresada = -1;
    private int idJugadorFichaCapturada = -1;
    private int idFichaCapturada = -1;
    private int valorDado;
    private boolean puedeVolverATirar;
    private boolean puedeSacarFicha;
    private boolean tieneMovimientoValido;
    private boolean capturo;
    private boolean llegoAMeta;
    private boolean cambioTurno;
    private boolean juegoTerminado;
    private boolean partidaIniciada;
    private boolean conexionActiva = true;
    private boolean dadoLanzadoEnTurno;
    private boolean solicitudPendiente;
    private String mensajeEstado = "Conectando con el servidor...";
    private String mensajeError = "";
    private long versionMensajeError;
    private String[] nombresJugadores = new String[0];
    private int[] avataresJugadores = new int[0];
    private int[] coloresJugadores = new int[0];
    private int[] votosInicio = new int[0];
    private boolean configurada;
    private boolean inicioPendiente;
    private boolean solicitudUnionPendiente;
    private boolean solicitudUnionEnviada;
    private int idAnfitrion;
    private int idSolicitudUnion;
    private String nombreSolicitudUnion = "";
    private int avatarSolicitudUnion;
    private int colorSolicitudUnion;
    private int solicitanteInicio;
    private int versionSolicitudConfirmacion;

    public synchronized void recibirDTO(IDTO dto) {
        if (dto instanceof AsignacionJugadorDTO asignacion) {
            aplicarAsignacion(asignacion);
        } else if (dto instanceof PartidaCreadaDTO creada) {
            aplicarConfiguracionPartida(creada);
        } else if (dto instanceof EstadoSalaDTO estadoSala) {
            aplicarEstadoSala(estadoSala);
        } else if (dto instanceof SolicitudUnionDTO solicitudUnion) {
            aplicarSolicitudUnion(solicitudUnion);
        } else if (dto instanceof ResultadoSolicitudUnionDTO resultadoUnion) {
            aplicarResultadoSolicitudUnion(resultadoUnion);
        } else if (dto instanceof ErrorJuegoDTO error) {
            registrarErrorJuego(error.getMensaje());
        } else if (dto instanceof ResultadoLanzarDadoDTO resultado) {
            aplicarResultadoDado(resultado);
        } else if (dto instanceof ResultadoSeleccionarFichaDTO resultado) {
            aplicarResultadoSeleccion(resultado);
        } else if (dto instanceof ClasificacionFinalDTO clasificacion) {
            aplicarClasificacionFinal(clasificacion);
        } else if (dto instanceof solicitudConfirmacionDTO solicitud) {
            aplicarSolicitudConfirmacion(solicitud);
        } else if (dto instanceof resIniciarPartidaDTO inicio) {
            aplicarInicioPartida(inicio);
        } else {
            throw new IllegalArgumentException("Tipo de respuesta no reconocido.");
        }
        notificarEnEdt();
    }

    private void aplicarConfiguracionPartida(PartidaCreadaDTO creada) {
        fichasPorJugador = creada.getFichasPorJugador();
        casillasSegurasPorAla = creada.getCasillasSegurasPorAla();
        numeroSalidaDado = creada.getNumeroSalidaDado();
        numeroJugadores = creada.getNumeroJugadores();
        configurada = true;
        mensajeEstado = "Partida configurada. Esperando jugadores...";
    }

    private void aplicarSolicitudConfirmacion(solicitudConfirmacionDTO solicitud) {
        // El administrador ya confirmó al pulsar "Iniciar partida";
        // los demás jugadores deben ver el diálogo de "Listo".
        if (idJugadorLocal <= 0 || solicitud.getIdJugadorAdmin() == idJugadorLocal) {
            return;
        }
        versionSolicitudConfirmacion++;
        mensajeEstado = "El administrador quiere iniciar la partida.";
    }

    private void aplicarInicioPartida(resIniciarPartidaDTO inicio) {
        if (!inicio.isExito()) {
            registrarErrorJuego(inicio.getMensaje());
            return;
        }
        partidaIniciada = true;
        if (inicio.getNumeroJugadores() >= 2 && inicio.getNumeroJugadores() <= 4) {
            numeroJugadores = inicio.getNumeroJugadores();
        }
        if (inicio.getIdPrimerTurno() >= 1) {
            idJugadorTurnoActual = inicio.getIdPrimerTurno();
        }
        valorDado = 0;
        dadoLanzadoEnTurno = false;
        solicitudPendiente = false;
        juegoTerminado = false;
        mensajeEstado = "Partida iniciada";
    }

    private void aplicarAsignacion(AsignacionJugadorDTO asignacion) {
        if (asignacion.getNumeroJugadores() < 2 || asignacion.getNumeroJugadores() > 4
                || asignacion.getIdJugador() < 1
                || asignacion.getIdJugador() > asignacion.getNumeroJugadores()) {
            throw new IllegalArgumentException("El servidor envió una asignación de jugador inválida.");
        }
        if (idJugadorLocal != -1 && idJugadorLocal != asignacion.getIdJugador()) {
            throw new IllegalStateException("El servidor cambió el jugador asignado a esta conexión.");
        }

        idJugadorLocal = asignacion.getIdJugador();
        fichasPorJugador = asignacion.getFichasPorJugador();
        casillasSegurasPorAla = asignacion.getCasillasSegurasPorAla();
        numeroSalidaDado = asignacion.getNumeroSalidaDado();

        // Al iniciar, la asignación sigue llevando la capacidad de la sala;
        // el número real de participantes viene del estado y del inicio.
        boolean yaIniciada = partidaIniciada || asignacion.isPartidaIniciada();
        partidaIniciada = yaIniciada;
        if (!yaIniciada) {
            numeroJugadores = asignacion.getNumeroJugadores();
            nombresJugadores = new String[numeroJugadores];
            avataresJugadores = new int[numeroJugadores];
            coloresJugadores = new int[numeroJugadores];
            votosInicio = new int[numeroJugadores];
            mensajeEstado = "Conectado. Registra tu perfil para unirte a la sala.";
        } else {
            int registrados = numeroRegistrados();
            if (registrados >= 2 && registrados <= 4) {
                numeroJugadores = registrados;
            }
            mensajeEstado = "Partida iniciada";
        }
    }

    private void aplicarEstadoSala(EstadoSalaDTO estado) {
        int capacidad = estado.getCapacidad();
        String[] nuevosNombres = estado.getNombres();
        int[] nuevosAvatares = estado.getAvatares();
        int[] nuevosColores = estado.getColores();
        int[] nuevosVotos = estado.getVotosInicio();
        if (capacidad < 2 || capacidad > 4
                || nuevosNombres.length != capacidad
                || nuevosAvatares.length != capacidad
                || nuevosColores.length != capacidad
                || nuevosVotos.length != capacidad) {
            throw new IllegalArgumentException("El servidor envió un estado de sala inválido.");
        }
        if (numeroJugadores != 0 && numeroJugadores != capacidad) {
            throw new IllegalStateException("El servidor cambió la capacidad de la sala.");
        }
        numeroJugadores = capacidad;
        nombresJugadores = nuevosNombres;
        avataresJugadores = nuevosAvatares;
        coloresJugadores = nuevosColores;
        votosInicio = nuevosVotos;
        configurada = estado.isConfigurada();
        fichasPorJugador = estado.getFichasPorJugador();
        casillasSegurasPorAla = estado.getCasillasSegurasPorAla();
        numeroSalidaDado = estado.getNumeroSalidaDado();
        partidaIniciada = estado.isPartidaIniciada();
        inicioPendiente = estado.getSolicitanteInicio() > 0;
        solicitanteInicio = estado.getSolicitanteInicio();
        idAnfitrion = estado.getIdAnfitrion();
        if (isJugadorRegistrado()) {
            solicitudUnionEnviada = false;
        }
        if (partidaIniciada) {
            numeroJugadores = numeroRegistrados();
            inicioPendiente = false;
            mensajeEstado = "Partida iniciada.";
        } else if (inicioPendiente) {
            mensajeEstado = "El jugador " + solicitanteInicio
                    + " solicitó iniciar. Esperando confirmaciones.";
        } else if (configurada) {
            mensajeEstado = "Partida configurada. Jugadores: "
                    + numeroRegistrados() + "/" + capacidad + ".";
        } else {
            mensajeEstado = "Sala abierta. Jugadores: "
                    + numeroRegistrados() + "/" + capacidad
                    + ". Esperando que alguien configure la partida.";
        }
        solicitudPendiente = false;
    }

    private void aplicarSolicitudUnion(SolicitudUnionDTO solicitud) {
        idSolicitudUnion = solicitud.getIdJugador();
        nombreSolicitudUnion = solicitud.getNombre();
        avatarSolicitudUnion = solicitud.getAvatarId();
        colorSolicitudUnion = solicitud.getColorId();
        solicitudUnionPendiente = true;
        mensajeEstado = "Solicitud de " + nombreSolicitudUnion
                + " (avatar " + avatarSolicitudUnion
                + ", " + ColoresPerfil.nombre(colorSolicitudUnion) + ").";
    }

    private void aplicarResultadoSolicitudUnion(ResultadoSolicitudUnionDTO resultado) {
        if (resultado.getIdJugador() == idSolicitudUnion) {
            limpiarSolicitudUnion();
        }
    }

    private void limpiarSolicitudUnion() {
        solicitudUnionPendiente = false;
        idSolicitudUnion = 0;
        nombreSolicitudUnion = "";
        avatarSolicitudUnion = 0;
        colorSolicitudUnion = 0;
    }

    private int numeroRegistrados() {
        int total = 0;
        for (String nombre : nombresJugadores) {
            if (nombre != null) {
                total++;
            }
        }
        return total;
    }

    private void aplicarResultadoDado(ResultadoLanzarDadoDTO resultado) {
        validarJugadorEnPartida(resultado.getIdJugador());
        idJugadorUltimaJugada = resultado.getIdJugador();
        idFichaSeleccionada = -1;
        idFichaRegresada = resultado.getIdFichaRegresada();
        idJugadorFichaCapturada = -1;
        idFichaCapturada = -1;
        capturo = false;
        llegoAMeta = false;
        cambioTurno = false;
        valorDado = resultado.getResultadoDado();
        puedeVolverATirar = resultado.isPuedeVolverATirar();
        puedeSacarFicha = resultado.isPuedeSacarFicha();
        tieneMovimientoValido = resultado.isTieneMovimientoValido();
        solicitudPendiente = false;

        if (tieneMovimientoValido) {
            idJugadorTurnoActual = resultado.getIdJugador();
            dadoLanzadoEnTurno = true;
        } else {
            idJugadorTurnoActual = siguienteJugador(resultado.getIdJugador());
            dadoLanzadoEnTurno = false;
        }
    }

    private void aplicarResultadoSeleccion(ResultadoSeleccionarFichaDTO resultado) {
        validarJugadorEnPartida(resultado.getIdJugador());
        idJugadorUltimaJugada = resultado.getIdJugador();
        idFichaSeleccionada = resultado.getIdFicha();
        posicionFicha = resultado.getPosicionFicha();
        idFichaRegresada = -1;
        capturo = resultado.isCapturo();
        idJugadorFichaCapturada = resultado.getIdJugadorFichaCapturada();
        idFichaCapturada = resultado.getIdFichaCapturada();
        llegoAMeta = resultado.isLlegoAMeta();
        cambioTurno = resultado.isCambioTurno();
        juegoTerminado = resultado.isGanador();
        solicitudPendiente = false;
        dadoLanzadoEnTurno = false;

        if (juegoTerminado) {
            idJugadorGanador = resultado.getIdJugador();
            mensajeEstado = "Ganó el jugador " + idJugadorGanador;
        } else if (cambioTurno) {
            idJugadorTurnoActual = siguienteJugador(resultado.getIdJugador());
        } else {
            idJugadorTurnoActual = resultado.getIdJugador();
        }
    }

    private void aplicarClasificacionFinal(ClasificacionFinalDTO clasificacion) {
        int[] nuevosIds = clasificacion.getIdsPorPuesto();
        int[] nuevosPuntos = clasificacion.getPuntosPorPuesto();
        if (!juegoTerminado
                || nuevosIds.length != numeroJugadores
                || nuevosPuntos.length != numeroJugadores
                || nuevosIds[0] != idJugadorGanador) {
            throw new IllegalArgumentException("El servidor envió una clasificación final inválida.");
        }
        boolean[] jugadoresIncluidos = new boolean[numeroJugadores];
        for (int i = 0; i < nuevosIds.length; i++) {
            int idJugador = nuevosIds[i];
            if (idJugador < 1 || idJugador > numeroJugadores
                    || jugadoresIncluidos[idJugador - 1] || nuevosPuntos[i] < 0) {
                throw new IllegalArgumentException("El servidor envió una clasificación final inválida.");
            }
            jugadoresIncluidos[idJugador - 1] = true;
        }
        idsClasificacionFinal = nuevosIds;
        puntosClasificacionFinal = nuevosPuntos;
    }

    private void validarJugadorEnPartida(int idJugador) {
        if (!partidaIniciada || idJugador < 1 || idJugador > numeroJugadores) {
            throw new IllegalStateException("Se recibió una jugada antes de iniciar la partida o de un jugador inválido.");
        }
    }

    private int siguienteJugador(int idJugador) {
        return idJugador % numeroJugadores + 1;
    }

    public synchronized void prepararLanzamiento() {
        validarConexionYPartida();
        if (idJugadorTurnoActual != idJugadorLocal || dadoLanzadoEnTurno || solicitudPendiente) {
            throw new IllegalStateException("No puedes lanzar el dado en este momento.");
        }
        idFichaSeleccionada = -1;
        solicitudPendiente = true;
        notificarEnEdt();
    }

    public synchronized void prepararSeleccion(int idFicha) {
        validarConexionYPartida();
        if (idJugadorTurnoActual != idJugadorLocal || !dadoLanzadoEnTurno || solicitudPendiente) {
            throw new IllegalStateException("No puedes seleccionar una ficha en este momento.");
        }
        if (idFicha < idJugadorLocal * 10 + 1
                || idFicha > idJugadorLocal * 10 + fichasPorJugador) {
            throw new IllegalArgumentException("La ficha seleccionada no pertenece a este jugador.");
        }
        idFichaSeleccionada = -1;
        solicitudPendiente = true;
        notificarEnEdt();
    }

    private void validarConexionYPartida() {
        if (!conexionActiva) {
            throw new IllegalStateException("No hay conexión activa con el servidor.");
        }
        if (!partidaIniciada) {
            throw new IllegalStateException(mensajeEstado);
        }
        if (juegoTerminado) {
            throw new IllegalStateException("La partida ya terminó.");
        }
    }

    public synchronized void cancelarSolicitud(String mensaje) {
        solicitudPendiente = false;
        solicitudUnionEnviada = false;
        idFichaSeleccionada = -1;
        idFichaRegresada = -1;
        idFichaCapturada = -1;
        mensajeError = mensaje;
        versionMensajeError++;
        notificarEnEdt();
    }

    private void registrarErrorJuego(String mensaje) {
        solicitudPendiente = false;
        solicitudUnionEnviada = false;
        idFichaSeleccionada = -1;
        idFichaRegresada = -1;
        idFichaCapturada = -1;
        mensajeError = mensaje == null || mensaje.isBlank()
                ? "El servidor rechazó la solicitud."
                : mensaje;
        versionMensajeError++;
    }

    public synchronized void reportarErrorConexion(String mensaje) {
        conexionActiva = false;
        partidaIniciada = false;
        solicitudPendiente = false;
        solicitudUnionEnviada = false;
        mensajeError = mensaje;
        mensajeEstado = "Conexión con el servidor interrumpida";
        versionMensajeError++;
        notificarEnEdt();
    }

    private void notificarEnEdt() {
        Runnable notificar = () -> {
            for (Observador observador : observadores) {
                observador.update(this);
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            notificar.run();
        } else {
            SwingUtilities.invokeLater(notificar);
        }
    }

    @Override
    public void registrarObservador(Observador observador) {
        if (observador != null) {
            observadores.add(observador);
        }
    }

    @Override
    public void removerObservador(Observador observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificarObservadores() {
        notificarEnEdt();
    }

    @Override
    public synchronized int getValorDado() { return valorDado; }
    @Override
    public synchronized boolean puedeVolverATirar() { return puedeVolverATirar; }
    @Override
    public synchronized boolean puedeSacarFicha() { return puedeSacarFicha; }
    @Override
    public synchronized boolean tieneMovimientoValido() { return tieneMovimientoValido; }
    @Override
    public synchronized int getIdFichaSeleccionada() { return idFichaSeleccionada; }
    @Override
    public synchronized int getPosicionFicha() { return posicionFicha; }
    @Override
    public synchronized boolean isCapturo() { return capturo; }
    @Override
    public synchronized boolean isLlegoAMeta() { return llegoAMeta; }
    @Override
    public synchronized boolean isCambioTurno() { return cambioTurno; }
    @Override
    public synchronized int getIdJugadorTurnoActual() { return idJugadorTurnoActual; }
    @Override
    public synchronized boolean isDadoLanzadoEnTurno() { return dadoLanzadoEnTurno; }
    @Override
    public synchronized int getIdJugadorUltimaJugada() { return idJugadorUltimaJugada; }
    @Override
    public synchronized int getIdFichaRegresada() { return idFichaRegresada; }
    @Override
    public synchronized int getIdJugadorFichaCapturada() { return idJugadorFichaCapturada; }
    @Override
    public synchronized int getIdFichaCapturada() { return idFichaCapturada; }
    @Override
    public synchronized boolean isJuegoTerminado() { return juegoTerminado; }
    @Override
    public synchronized int getIdJugadorGanador() { return idJugadorGanador; }
    @Override
    public synchronized int[] getIdsClasificacionFinal() { return idsClasificacionFinal.clone(); }
    @Override
    public synchronized int[] getPuntosClasificacionFinal() { return puntosClasificacionFinal.clone(); }
    @Override
    public synchronized int getIdJugadorLocal() { return idJugadorLocal; }
    @Override
    public synchronized int getNumeroJugadores() { return numeroJugadores; }
    @Override
    public synchronized int getFichasPorJugador() { return fichasPorJugador; }
    @Override
    public synchronized int getCasillasSegurasPorAla() { return casillasSegurasPorAla; }
    @Override
    public synchronized int getNumeroSalidaDado() { return numeroSalidaDado; }
    @Override
    public synchronized boolean isPartidaIniciada() { return partidaIniciada; }
    @Override
    public synchronized boolean isJugadorRegistrado() {
        return isJugadorRegistrado(idJugadorLocal);
    }

    @Override
    public synchronized boolean isJugadorRegistrado(int idJugador) {
        return idJugador > 0
                && idJugador <= nombresJugadores.length
                && nombresJugadores[idJugador - 1] != null
                && !nombresJugadores[idJugador - 1].isBlank();
    }
    @Override
    public synchronized boolean isSolicitudUnionEnviada() { return solicitudUnionEnviada; }
    public synchronized void prepararSolicitudUnion() {
        if (!puedeSolicitarUnion() || solicitudUnionEnviada) {
            throw new IllegalStateException("No puedes solicitar unirte en este momento.");
        }
        solicitudUnionEnviada = true;
        mensajeEstado = "Solicitud enviada al anfitrión. Esperando respuesta.";
        notificarEnEdt();
    }
    @Override
    public synchronized boolean isConfigurada() { return configurada; }
    @Override
    public synchronized int getIdAnfitrion() { return idAnfitrion; }
    @Override
    public synchronized boolean isSolicitudUnionPendiente() {
        return solicitudUnionPendiente && idSolicitudUnion > 0;
    }
    @Override
    public synchronized int getIdSolicitudUnion() { return idSolicitudUnion; }
    @Override
    public synchronized String getNombreSolicitudUnion() { return nombreSolicitudUnion; }
    @Override
    public synchronized int getAvatarSolicitudUnion() { return avatarSolicitudUnion; }
    @Override
    public synchronized int getColorSolicitudUnion() { return colorSolicitudUnion; }
    @Override
    public synchronized boolean isInicioPendiente() { return inicioPendiente; }
    @Override
    public synchronized int getSolicitanteInicio() { return solicitanteInicio; }
    @Override
    public synchronized boolean isConfirmacionPendienteLocal() {
        return inicioPendiente
                && isJugadorRegistrado()
                && idJugadorLocal != solicitanteInicio
                && votosInicio[idJugadorLocal - 1] == 0;
    }
    @Override
    public synchronized boolean puedeCrearPartida() {
        return idJugadorLocal == 1
                && idAnfitrion == 0
                && !configurada
                && !partidaIniciada
                && conexionActiva;
    }
    @Override
    public synchronized boolean puedeSolicitarUnion() {
        return idJugadorLocal > 1
                && idAnfitrion > 0
                && configurada
                && !isJugadorRegistrado()
                && !partidaIniciada
                && !inicioPendiente
                && conexionActiva;
    }
    @Override
    public synchronized boolean puedeSolicitarInicio() {
        return isJugadorRegistrado()
                && configurada
                && numeroRegistrados() >= 2
                && !partidaIniciada
                && !inicioPendiente
                && conexionActiva;
    }
    @Override
    public synchronized String getNombreJugador(int idJugador) {
        return idJugador > 0 && idJugador <= nombresJugadores.length
                && nombresJugadores[idJugador - 1] != null
                ? nombresJugadores[idJugador - 1]
                : "Jugador " + idJugador;
    }
    @Override
    public synchronized int getAvatarJugador(int idJugador) {
        return idJugador > 0 && idJugador <= avataresJugadores.length
                && avataresJugadores[idJugador - 1] > 0
                ? avataresJugadores[idJugador - 1]
                : idJugador;
    }
    @Override
    public synchronized int getColorJugador(int idJugador) {
        return idJugador > 0 && idJugador <= coloresJugadores.length
                && coloresJugadores[idJugador - 1] > 0
                ? coloresJugadores[idJugador - 1]
                : idJugador;
    }
    @Override
    public synchronized boolean isConexionActiva() { return conexionActiva; }
    @Override
    public synchronized boolean isSolicitudPendiente() { return solicitudPendiente; }
    @Override
    public synchronized int getVersionSolicitudConfirmacion() { return versionSolicitudConfirmacion; }
    @Override
    public synchronized String getMensajeEstado() { return mensajeEstado; }
    @Override
    public synchronized String getMensajeError() { return mensajeError; }
    @Override
    public synchronized long getVersionMensajeError() { return versionMensajeError; }
}
