package org.presentacion.mvc;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import org.dtos.AsignacionJugadorDTO;
import org.dtos.DatosPartidaDTO;
import org.dtos.ErrorJuegoDTO;
import org.dtos.IDTO;
import org.dtos.ResultadoLanzarDadoDTO;
import org.dtos.ResultadoSeleccionarFichaDTO;
import org.presentacion.interfaces.EstadoUnion;
import org.presentacion.interfaces.IModeloLectura;
import org.presentacion.interfaces.Observador;

public class ModeloJuego implements IModeloLectura {

    private static final int ESPERA_BIENVENIDA_MS = 7000;
    private static final int ESPERA_SOLICITUD_MS = 5000;
    private static final int FICHAS_POR_JUGADOR_PREDETERMINADAS = 4;
    private static final String MENSAJE_INICIAL = "Escribe la dirección del servidor y busca la partida.";

    private final List<Observador> observadores = new CopyOnWriteArrayList<>();
    private EstadoUnion estadoUnion = EstadoUnion.SIN_CONEXION;
    private DatosPartidaDTO datosPartida;
    private Timer temporizadorEspera;
    private int numeroJugadores;
    private int idJugadorLocal = -1;
    private int idJugadorTurnoActual = 1;
    private int idJugadorUltimaJugada = -1;
    private int idJugadorGanador = -1;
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
    private boolean conexionActiva;
    private boolean dadoLanzadoEnTurno;
    private boolean solicitudPendiente;
    private String mensajeEstado = MENSAJE_INICIAL;
    private String mensajeError = "";
    private long versionMensajeError;

    public synchronized void recibirDTO(IDTO dto) {
        if (dto instanceof AsignacionJugadorDTO asignacion) {
            aplicarAsignacion(asignacion);
        } else if (dto instanceof DatosPartidaDTO datos) {
            aplicarDatosPartida(datos);
        } else if (dto instanceof ErrorJuegoDTO error) {
            registrarErrorJuego(error.getMensaje());
        } else if (idJugadorLocal == -1
                && (dto instanceof ResultadoLanzarDadoDTO || dto instanceof ResultadoSeleccionarFichaDTO)) {

            return;
        } else if (dto instanceof ResultadoLanzarDadoDTO resultado) {
            aplicarResultadoDado(resultado);
        } else if (dto instanceof ResultadoSeleccionarFichaDTO resultado) {
            aplicarResultadoSeleccion(resultado);
        } else {
            throw new IllegalArgumentException("Tipo de respuesta no reconocido.");
        }
        notificarEnEdt();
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

        numeroJugadores = asignacion.getNumeroJugadores();
        idJugadorLocal = asignacion.getIdJugador();
        partidaIniciada = asignacion.isPartidaIniciada();
        detenerEspera();
        actualizarEstadoInscrito();
    }

    private void aplicarDatosPartida(DatosPartidaDTO datos) {
        if (datos.getMaxJugadores() < 2 || datos.getMaxJugadores() > 4
                || datos.getJugadores().size() > datos.getMaxJugadores()) {
            throw new IllegalArgumentException("El servidor envió datos de partida inválidos.");
        }
        datosPartida = datos;
        conexionActiva = true;

        if (idJugadorLocal != -1) {
            actualizarEstadoInscrito();
        } else if (estadoUnion == EstadoUnion.CONECTANDO || estadoUnion == EstadoUnion.ERROR_CONEXION) {
            detenerEspera();
            estadoUnion = EstadoUnion.PARTIDA_ENCONTRADA;
            mensajeEstado = "Partida encontrada.";
        }
    }

    private void actualizarEstadoInscrito() {
        boolean salaCompleta = datosPartida != null && !datosPartida.tieneCupo();
        if (partidaIniciada && salaCompleta) {
            estadoUnion = EstadoUnion.PARTIDA_INICIADA;
            mensajeEstado = "Partida iniciada";
        } else {
            estadoUnion = EstadoUnion.EN_SALA;
            mensajeEstado = "Esperando a que se unan los demás jugadores...";
        }
    }

    public synchronized void prepararConexion() {
        reiniciarDatosUnion();
        estadoUnion = EstadoUnion.CONECTANDO;
        mensajeEstado = "Conectando con el servidor...";
        iniciarEspera(ESPERA_BIENVENIDA_MS);
        notificarEnEdt();
    }

    public synchronized void prepararSolicitudUnirse() {
        if (idJugadorLocal != -1) {
            throw new IllegalStateException("Ya estás inscrito en esta partida.");
        }
        if (!conexionActiva || datosPartida == null) {
            throw new IllegalStateException("Primero debes buscar una partida.");
        }
        if (estadoUnion != EstadoUnion.PARTIDA_ENCONTRADA && estadoUnion != EstadoUnion.RECHAZADA) {
            throw new IllegalStateException("Ya hay una solicitud en proceso.");
        }
        estadoUnion = EstadoUnion.SOLICITUD_ENVIADA;
        mensajeEstado = "Solicitud enviada. Esperando la respuesta del servidor...";
        iniciarEspera(ESPERA_SOLICITUD_MS);
        notificarEnEdt();
    }

    public synchronized void cancelarUnion() {
        reiniciarDatosUnion();
        estadoUnion = EstadoUnion.SIN_CONEXION;
        mensajeEstado = MENSAJE_INICIAL;
        notificarEnEdt();
    }

    private void reiniciarDatosUnion() {
        detenerEspera();
        datosPartida = null;
        idJugadorLocal = -1;
        numeroJugadores = 0;
        partidaIniciada = false;
        conexionActiva = false;
        solicitudPendiente = false;
    }

    private void iniciarEspera(int milisegundos) {
        detenerEspera();
        temporizadorEspera = new Timer(milisegundos, e -> alAgotarEspera());
        temporizadorEspera.setRepeats(false);
        temporizadorEspera.start();
    }

    private void detenerEspera() {
        if (temporizadorEspera != null) {
            temporizadorEspera.stop();
            temporizadorEspera = null;
        }
    }

    private synchronized void alAgotarEspera() {
        if (estadoUnion == EstadoUnion.SOLICITUD_ENVIADA) {
            estadoUnion = EstadoUnion.PARTIDA_ENCONTRADA;
            mensajeError = "El servidor no respondió. Puedes intentar de nuevo o cancelar.";
        } else if (estadoUnion == EstadoUnion.CONECTANDO) {
            estadoUnion = EstadoUnion.ERROR_CONEXION;
            mensajeError = "No se encontró una partida en esa dirección.";
        } else {
            return;
        }
        versionMensajeError++;
        notificarEnEdt();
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
        int fichasPorJugador = datosPartida == null
                ? FICHAS_POR_JUGADOR_PREDETERMINADAS
                : datosPartida.getFichasPorJugador();
        if (idFicha < idJugadorLocal * 10 + 1 || idFicha > idJugadorLocal * 10 + fichasPorJugador) {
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
        if (estadoUnion == EstadoUnion.SOLICITUD_ENVIADA) {
            detenerEspera();
            estadoUnion = EstadoUnion.PARTIDA_ENCONTRADA;
        }
        solicitudPendiente = false;
        idFichaSeleccionada = -1;
        idFichaRegresada = -1;
        idFichaCapturada = -1;
        mensajeError = mensaje;
        versionMensajeError++;
        notificarEnEdt();
    }

    private void registrarErrorJuego(String mensaje) {
        if (estadoUnion == EstadoUnion.CONECTANDO || estadoUnion == EstadoUnion.SOLICITUD_ENVIADA) {
            detenerEspera();
            estadoUnion = EstadoUnion.RECHAZADA;
        }
        solicitudPendiente = false;
        idFichaSeleccionada = -1;
        idFichaRegresada = -1;
        idFichaCapturada = -1;
        mensajeError = mensaje == null || mensaje.isBlank()
                ? "El servidor rechazó la solicitud."
                : mensaje;
        versionMensajeError++;
    }

    public synchronized void reportarErrorConexion(String mensaje) {
        boolean rechazadoAlConectar = estadoUnion == EstadoUnion.RECHAZADA && datosPartida == null;
        if (estadoUnion == EstadoUnion.PARTIDA_INICIADA) {
            conexionActiva = false;
            partidaIniciada = false;
            solicitudPendiente = false;
        } else {
            reiniciarDatosUnion();
        }
        if (rechazadoAlConectar) {
            notificarEnEdt();
            return;
        }
        estadoUnion = EstadoUnion.ERROR_CONEXION;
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
    public synchronized EstadoUnion getEstadoUnion() { return estadoUnion; }
    @Override
    public synchronized DatosPartidaDTO getDatosPartida() { return datosPartida; }
    @Override
    public synchronized List<String> getAvataresOcupados() {
        return datosPartida == null ? List.of() : datosPartida.getAvataresOcupados();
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
    public synchronized int getIdJugadorLocal() { return idJugadorLocal; }
    @Override
    public synchronized int getNumeroJugadores() { return numeroJugadores; }
    @Override
    public synchronized boolean isPartidaIniciada() { return partidaIniciada; }
    @Override
    public synchronized boolean isConexionActiva() { return conexionActiva; }
    @Override
    public synchronized boolean isSolicitudPendiente() { return solicitudPendiente; }
    @Override
    public synchronized String getMensajeEstado() { return mensajeEstado; }
    @Override
    public synchronized String getMensajeError() { return mensajeError; }
    @Override
    public synchronized long getVersionMensajeError() { return versionMensajeError; }
}
