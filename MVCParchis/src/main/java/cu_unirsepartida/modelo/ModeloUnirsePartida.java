package cu_unirsepartida.modelo;

import cu_unirsepartida.interfaces.EstadoUnion;
import cu_unirsepartida.interfaces.IModeloLecturaUnirse;
import cu_unirsepartida.interfaces.ObservadorUnirse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.Timer;
import org.dtos.EstadoSalaDTO;
import org.presentacion.mvc.ColoresPerfil;
import org.presentacion.interfaces.IModeloLectura;
import org.presentacion.interfaces.Observador;

/**
 * Modelo de Unirse a Partida: guarda en qué etapa va el jugador y avisa a la
 * vista (Observer).
 *
 * Las respuestas del servidor llegan al ModeloJuego del equipo; este modelo lo
 * observa y traduce cada cambio a un EstadoUnion. Todos sus métodos corren en
 * el hilo de Swing.
 *
 * @author Dario
 */
public class ModeloUnirsePartida implements IModeloLecturaUnirse, Observador {
    // 5 s que tarda como máximo en abrir la conexión y 2 s más para la bienvenida.
    private static final int ESPERA_BIENVENIDA_MS = 7000;
    private static final String MENSAJE_INICIAL = "Escribe la dirección del servidor y busca la partida.";

    private final List<ObservadorUnirse> observadores = new CopyOnWriteArrayList<>();
    private EstadoUnion estadoUnion = EstadoUnion.SIN_CONEXION;
    private ModeloJuegoUnirse modeloJuego;
    private Runnable cerrarConexion;
    private boolean bienvenidaRecibida;
    private long versionErrorJuegoVista;
    private String mensajeEstado = MENSAJE_INICIAL;
    private String mensajeError = "";
    private long versionMensajeError;
    private Timer temporizadorEspera;
    private boolean confirmacionRespondida;

    public void prepararConexion() {
        soltarModeloJuego();
        estadoUnion = EstadoUnion.CONECTANDO;
        mensajeEstado = "Conectando con el servidor...";
        iniciarEspera();
        notificarObservadores();
    }

    /**
     * La conexión ya está abierta: desde ahora se observa al ModeloJuego, que es
     * quien recibe las respuestas del servidor.
     */
    public void conexionAbierta(ModeloJuegoUnirse modeloJuego, Runnable cerrarConexion) {
        this.modeloJuego = modeloJuego;
        this.cerrarConexion = cerrarConexion;
        versionErrorJuegoVista = modeloJuego.getVersionMensajeError();
        modeloJuego.registrarObservador(this);
        update(modeloJuego);
    }

    public void reportarErrorConexion(String mensaje) {
        soltarModeloJuego();
        estadoUnion = EstadoUnion.ERROR_CONEXION;
        mensajeEstado = "No hay conexión con el servidor.";
        registrarError(mensaje);
        notificarObservadores();
    }

    /** El servidor del equipo cierra la conexión sin explicar cuando ya no hay lugar. */
    public void reportarSinLugar() {
        soltarModeloJuego();
        estadoUnion = EstadoUnion.RECHAZADA;
        mensajeEstado = "No hay conexión con el servidor.";
        registrarError("No fue posible entrar: la sala está llena o la partida ya inició.");
        notificarObservadores();
    }

    public void prepararSolicitudUnirse() {
        if (!puedeSolicitarUnirse()) {
            throw new IllegalStateException("No puedes solicitar unirte en este momento.");
        }
        estadoUnion = EstadoUnion.SOLICITUD_ENVIADA;
        mensajeEstado = "Solicitud enviada. Esperando a que el anfitrión la acepte...";
        notificarObservadores();
    }

    /** Muestra un aviso sin cambiar de etapa (por ejemplo, falta configurar el perfil). */
    public void avisar(String mensaje) {
        registrarError(mensaje);
        notificarObservadores();
    }

    public void cancelarUnion() {
        soltarModeloJuego();
        estadoUnion = EstadoUnion.SIN_CONEXION;
        mensajeEstado = MENSAJE_INICIAL;
        notificarObservadores();
    }

    /** El tablero ya se abrió: deja de observar sin cerrar la conexión. */
    public void terminar() {
        detenerEspera();
        if (modeloJuego != null) {
            modeloJuego.removerObservador(this);
        }
    }

    /** Llega cada vez que el ModeloJuego cambia (Observer del equipo). */
    @Override
    public void update(IModeloLectura m) {
        if (m != modeloJuego) {
            return;
        }
        boolean errorNuevo = m.getVersionMensajeError() > versionErrorJuegoVista;
        versionErrorJuegoVista = m.getVersionMensajeError();
        String error = m.getMensajeError();

        if (!m.isConexionActiva()) {
            perderConexion();
            return;
        }
        if (!bienvenidaRecibida && m.getIdJugadorLocal() > 0 && modeloJuego.getUltimaSala() != null) {
            bienvenidaRecibida = true;
            detenerEspera();
        }
        if (!bienvenidaRecibida) {
            return;
        }
        // El servidor del equipo solo deja crear la partida a la conexión 1. Si este
        // cliente quedó como 1 es que todavía no hay anfitrión: se suelta el lugar.
        if (m.getIdJugadorLocal() == 1 && !m.isConfigurada()) {
            Runnable cerrar = cerrarConexion;
            soltarModeloJuego();
            if (cerrar != null) {
                cerrar.run();
            }
            estadoUnion = EstadoUnion.ERROR_CONEXION;
            mensajeEstado = "No hay conexión con el servidor.";
            registrarError("Todavía no hay una partida creada en esa dirección.");
            notificarObservadores();
            return;
        }

        if (m.isJugadorRegistrado()) {
            estadoUnion = m.isPartidaIniciada() ? EstadoUnion.PARTIDA_INICIADA : EstadoUnion.EN_SALA;
        } else if (estadoUnion == EstadoUnion.SOLICITUD_ENVIADA && errorNuevo) {
            estadoUnion = EstadoUnion.RECHAZADA;
        } else if (estadoUnion == EstadoUnion.CONECTANDO || estadoUnion == EstadoUnion.ERROR_CONEXION) {
            estadoUnion = EstadoUnion.PARTIDA_ENCONTRADA;
        }
        if (errorNuevo) {
            registrarError(error);
        }
        mensajeEstado = describirEstado(m);
        notificarObservadores();
    }

    private void perderConexion() {
        if (estadoUnion == EstadoUnion.PARTIDA_INICIADA) {
            return;
        }
        if (!bienvenidaRecibida) {
            reportarSinLugar();
            return;
        }
        soltarModeloJuego();
        estadoUnion = EstadoUnion.ERROR_CONEXION;
        mensajeEstado = "No hay conexión con el servidor.";
        registrarError("Se perdió la conexión con el servidor.");
        notificarObservadores();
    }

    private String describirEstado(IModeloLectura m) {
        EstadoSalaDTO sala = modeloJuego.getUltimaSala();
        return switch (estadoUnion) {
            case EN_SALA -> m.isInicioPendiente()
                    ? m.getNombreJugador(m.getSolicitanteInicio()) + " pidió iniciar la partida."
                    : "Esperando a que se unan los demás jugadores...";
            case PARTIDA_INICIADA -> "Partida iniciada";
            case SOLICITUD_ENVIADA -> "Solicitud enviada. Esperando a que el anfitrión la acepte...";
            default -> {
                if (sala == null || !sala.isConfigurada()) {
                    yield "Esperando a que el anfitrión cree la partida.";
                }
                if (sala.isPartidaIniciada() || m.isInicioPendiente()) {
                    yield "La partida ya no acepta jugadores.";
                }
                yield registrados(sala) >= sala.getCapacidad() ? "La sala está llena." : "Partida encontrada.";
            }
        };
    }

    private void soltarModeloJuego() {
        detenerEspera();
        if (modeloJuego != null) {
            modeloJuego.removerObservador(this);
        }
        modeloJuego = null;
        cerrarConexion = null;
        bienvenidaRecibida = false;
    }

    private void iniciarEspera() {
        detenerEspera();
        temporizadorEspera = new Timer(ESPERA_BIENVENIDA_MS, e -> alAgotarEspera());
        temporizadorEspera.setRepeats(false);
        temporizadorEspera.start();
    }

    private void detenerEspera() {
        if (temporizadorEspera != null) {
            temporizadorEspera.stop();
            temporizadorEspera = null;
        }
    }

    private void alAgotarEspera() {
        if (estadoUnion != EstadoUnion.CONECTANDO) {
            return;
        }
        Runnable cerrar = cerrarConexion;
        soltarModeloJuego();
        if (cerrar != null) {
            cerrar.run();
        }
        estadoUnion = EstadoUnion.ERROR_CONEXION;
        mensajeEstado = "No hay conexión con el servidor.";
        registrarError("No se encontró una partida en esa dirección.");
        notificarObservadores();
    }

    private void registrarError(String mensaje) {
        mensajeError = mensaje == null || mensaje.isBlank() ? "El servidor rechazó la solicitud." : mensaje;
        versionMensajeError++;
    }

    private static int registrados(EstadoSalaDTO sala) {
        int total = 0;
        for (String nombre : sala.getNombres()) {
            if (nombre != null) {
                total++;
            }
        }
        return total;
    }

    private void notificarObservadores() {
        for (ObservadorUnirse observador : observadores) {
            observador.update(this);
        }
    }

    @Override
    public void registrarObservador(ObservadorUnirse observador) {
        if (observador != null) {
            observadores.add(observador);
        }
    }

    @Override
    public void removerObservador(ObservadorUnirse observador) {
        observadores.remove(observador);
    }

    @Override
    public EstadoUnion getEstadoUnion() {
        return estadoUnion;
    }

    @Override
    public EstadoSalaDTO getSala() {
        return modeloJuego == null ? null : modeloJuego.getUltimaSala();
    }

    public ModeloJuegoUnirse getModeloJuego() {
        return modeloJuego;
    }

    @Override
    public int getIdJugadorLocal() {
        return modeloJuego == null ? -1 : modeloJuego.getIdJugadorLocal();
    }

    @Override
    public boolean isConexionActiva() {
        return modeloJuego != null && modeloJuego.isConexionActiva();
    }

    @Override
    public boolean puedeSolicitarUnirse() {
        return (estadoUnion == EstadoUnion.PARTIDA_ENCONTRADA || estadoUnion == EstadoUnion.RECHAZADA)
                && modeloJuego != null
                && modeloJuego.puedeSolicitarUnion();
    }

    @Override
    public List<String> getNombresOcupados() {
        List<String> ocupados = new ArrayList<>();
        EstadoSalaDTO sala = getSala();
        if (sala != null) {
            for (String nombre : sala.getNombres()) {
                if (nombre != null) {
                    ocupados.add(nombre);
                }
            }
        }
        return ocupados;
    }

    @Override
    public List<Integer> getAvataresOcupados() {
        List<Integer> ocupados = new ArrayList<>();
        EstadoSalaDTO sala = getSala();
        if (sala != null) {
            String[] nombres = sala.getNombres();
            int[] avatares = sala.getAvatares();
            for (int i = 0; i < nombres.length; i++) {
                if (nombres[i] != null) {
                    ocupados.add(avatares[i]);
                }
            }
        }
        return ocupados;
    }

    /** Primer color de fichas que nadie usa en la sala (el servidor exige que no se repita). */
    public int getColorLibre(int totalColores) {
        EstadoSalaDTO sala = getSala();
        List<Integer> usados = new ArrayList<>();
        if (sala != null) {
            String[] nombres = sala.getNombres();
            int[] colores = sala.getColores();
            for (int i = 0; i < nombres.length; i++) {
                if (nombres[i] != null) {
                    usados.add(colores[i]);
                }
            }
        }
        for (int color = 1; color <= totalColores; color++) {
            if (!usados.contains(color)) {
                return color;
            }
        }
        return 1;
    }

    /** Elige el primer color libre de la paleta configurada en Configurar Colores. */
    public int getColorLibre(List<Integer> candidatos) {
        EstadoSalaDTO sala = getSala();
        List<Integer> usados = new ArrayList<>();
        if (sala != null) {
            String[] nombres = sala.getNombres();
            int[] colores = sala.getColores();
            for (int i = 0; i < nombres.length; i++) {
                if (nombres[i] != null) {
                    usados.add(colores[i]);
                }
            }
        }
        if (candidatos != null) {
            for (Integer color : candidatos) {
                if (color != null && !usados.contains(color)) {
                    return color;
                }
            }
        }
        return getColorLibre(ColoresPerfil.cantidad());
    }

    @Override
    public String getMensajeEstado() {
        return mensajeEstado;
    }

    @Override
    public String getMensajeError() {
        return mensajeError;
    }

    @Override
    public long getVersionMensajeError() {
        return versionMensajeError;
    }

    @Override
    public boolean puedeSolicitarInicio() {
        return modeloJuego != null && modeloJuego.puedeSolicitarInicio();
    }

    @Override
    public boolean isConfirmacionInicioPendiente() {
        return modeloJuego != null
                && !confirmacionRespondida
                && (modeloJuego.isConfirmacionPendienteLocal()
                    || (modeloJuego.getVersionSolicitudConfirmacion() > 0
                        && modeloJuego.getIdJugadorLocal() != 1));
    }

    @Override
    public int getVersionSolicitudConfirmacion() {
        return modeloJuego == null ? 0 : modeloJuego.getVersionSolicitudConfirmacion();
    }

    /** La vista/controlador ya envió respuestaConfirmacionDTO. */
    public void marcarConfirmacionRespondida() {
        confirmacionRespondida = true;
    }
}
