package cu_unirsepartida.controlador;

import cu_unirsepartida.interfaces.IConectorPartida;
import cu_unirsepartida.modelo.ModeloJuegoUnirse;
import cu_unirsepartida.modelo.ModeloUnirsePartida;
import cu_unirsepartida.modelo.PerfilUnion;
import java.io.IOException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;
import org.presentacion.interfaces.IInterpretadorCliente;
import org.presentacion.mvc.ColoresCompartidos;
import org.presentacion.mvc.ControladorJuego;
import org.presentacion.mvc.ModeloJuego;

/**
 * Recibe las acciones de las pantallas de Unirse a Partida y las pasa al
 * modelo y al intérprete cliente.
 *
 * @author Dario
 */
public class ControladorUnirsePartida {
    private final ModeloUnirsePartida modelo;
    private final IConectorPartida conector;
    private final Supplier<PerfilUnion> perfil;
    private final Runnable abrirConfigurarPerfil;
    private final Runnable alRegresar;
    private IInterpretadorCliente interpretador;
    // Identifica la última búsqueda: una conexión que llegue tarde de una búsqueda anterior se cierra.
    private int intentoActual;

    public ControladorUnirsePartida(
            ModeloUnirsePartida modelo,
            IConectorPartida conector,
            Supplier<PerfilUnion> perfil,
            Runnable abrirConfigurarPerfil,
            Runnable alRegresar) {
        if (modelo == null || perfil == null || abrirConfigurarPerfil == null || alRegresar == null) {
            throw new IllegalArgumentException("El modelo, el perfil y las acciones de regreso son obligatorios.");
        }
        this.modelo = modelo;
        this.conector = conector;
        this.perfil = perfil;
        this.abrirConfigurarPerfil = abrirConfigurarPerfil;
        this.alRegresar = alRegresar;
    }

    public void buscarPartida(String host, int puerto) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Escribe la dirección del servidor.");
        }
        if (puerto < 1 || puerto > 65535) {
            throw new IllegalArgumentException("El puerto debe estar entre 1 y 65535.");
        }
        if (conector == null) {
            modelo.reportarErrorConexion("No se encontró el componente de conexión. "
                    + "Ejecuta el juego con InicioCliente del módulo InterpretadorCliente.");
            return;
        }
        int intento = ++intentoActual;
        desconectar();
        modelo.prepararConexion();
        String direccion = host.trim();
        // Abrir la conexión puede tardar 5 s: se hace en otro hilo para no congelar la pantalla.
        Thread hilo = new Thread(() -> abrirConexion(intento, direccion, puerto), "Unirse-Conexion");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void abrirConexion(int intento, String host, int puerto) {
        ModeloJuegoUnirse modeloJuego = new ModeloJuegoUnirse();
        try {
            IInterpretadorCliente nuevo = conector.conectar(host, puerto, modeloJuego);
            SwingUtilities.invokeLater(() -> {
                if (intento != intentoActual) {
                    conector.desconectar(nuevo);
                    return;
                }
                interpretador = nuevo;
                modelo.conexionAbierta(modeloJuego, this::desconectar);
            });
        } catch (IOException | RuntimeException e) {
            // Si la conexión se abrió y el servidor la cerró enseguida, es que ya no había lugar.
            boolean sinLugar = e instanceof IOException && !(e instanceof ConnectException
                    || e instanceof SocketTimeoutException || e instanceof UnknownHostException
                    || e instanceof NoRouteToHostException);
            SwingUtilities.invokeLater(() -> {
                if (intento != intentoActual) {
                    return;
                }
                if (sinLugar) {
                    modelo.reportarSinLugar();
                } else {
                    modelo.reportarErrorConexion("No se encontró una partida en " + host + ":" + puerto + ".");
                }
            });
        }
    }

    /** Devuelve el perfil guardado en Configurar Perfil. */
    public PerfilUnion obtenerPerfil() {
        return perfil.get();
    }

    /** Incluye Configurar Perfil: abre su pantalla para crear o cambiar el perfil. */
    public void configurarPerfil() {
        abrirConfigurarPerfil.run();
    }

    public void solicitarUnirse() {
        PerfilUnion actual = perfil.get();
        if (actual == null || !actual.estaCompleto()) {
            modelo.avisar("Primero configura tu perfil (nombre y avatar) y vuelve a solicitar.");
            configurarPerfil();
            return;
        }
        if (modelo.getNombresOcupados().stream().anyMatch(n -> n.equalsIgnoreCase(actual.nombre()))) {
            modelo.avisar("El nombre \"" + actual.nombre() + "\" ya está en uso. Cambia tu perfil.");
            return;
        }
        if (modelo.getAvataresOcupados().contains(actual.avatarId())) {
            modelo.avisar("Tu avatar ya está en uso en la sala. Cambia tu perfil.");
            return;
        }
        try {
            modelo.prepararSolicitudUnirse();
            interpretador.solicitarUnirsePartida(
                    actual.nombre(), actual.avatarId(), modelo.getColorLibre(ColoresCompartidos.ids()));
        } catch (RuntimeException e) {
            modelo.avisar(e.getMessage());
        }
    }

    /** Cancelar antes de entrar a la sala: cierra la conexión y regresa al inicio. */
    public void cancelar() {
        intentoActual++;
        desconectar();
        modelo.cancelarUnion();
        alRegresar.run();
    }

    /** La partida inició: el tablero sigue con la misma conexión. */
    public ControladorJuego crearControladorJuego() {
        modelo.terminar();
        modelo.getModeloJuego().iniciarTablero();
        return new ControladorJuego(interpretador);
    }

    public ModeloJuego obtenerModeloJuego() {
        return modelo.getModeloJuego();
    }

    // Provisional, del CU Iniciar Partida: se quita cuando ese caso de uso se conecte.
    public void solicitarInicio() {
        if (interpretador != null) {
            interpretador.solicitarInicio();
        }
    }

    // Respuesta del jugador al CU Iniciar Partida: el servidor espera el DTO
    // respuestaConfirmacionDTO para contar el voto y difundir el tablero.
    public void confirmarInicio(boolean aceptar) {
        if (interpretador != null) {
            interpretador.enviarRespuestaConfirmacion(aceptar);
            modelo.marcarConfirmacionRespondida();
        }
    }

    private void desconectar() {
        if (interpretador != null) {
            conector.desconectar(interpretador);
            interpretador = null;
        }
    }
}
