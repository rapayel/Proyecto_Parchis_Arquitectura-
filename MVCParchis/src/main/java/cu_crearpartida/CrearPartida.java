package cu_crearpartida;

import cu_crearpartida.controlador.AdaptadorInterpretadorCrearPartida;
import cu_crearpartida.controlador.ControladorCrearPartida;
import cu_crearpartida.interfaces.IConectorCrearPartida;
import cu_crearpartida.modelo.ModeloCrearPartida;
import cu_crearpartida.modelo.PerfilAnfitrion;
import cu_crearpartida.vistas.FrmConfiguracionPartida;
import cu_iniciarpartida.vistas.SalaEspera;
import java.io.IOException;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import org.presentacion.interfaces.IInterpretadorCliente;

/**
 * Entrada del caso de uso Crear Partida, usada por la pantalla de inicio.
 *
 * Arma el modelo, el controlador y la ventana de configuración. La conexión
 * se obtiene con ServiceLoader, igual que en el caso de uso Unirse a Partida.
 * Host y puerto se pueden cambiar con -Dparchis.host y -Dparchis.puerto.
 *
 * @author Equipo 1
 */
public final class CrearPartida {

    private final Supplier<PerfilAnfitrion> perfil;
    private final Runnable alCancelar;
    private final String host;
    private final int puerto;

    public CrearPartida(
            Supplier<PerfilAnfitrion> perfil,
            Runnable alCancelar,
            Runnable alPartidaCreada) {
        this(
                perfil,
                alCancelar,
                System.getProperty("parchis.host", "localhost"),
                Integer.getInteger("parchis.puerto", 5000));
    }

    public CrearPartida(
            Supplier<PerfilAnfitrion> perfil,
            Runnable alCancelar,
            Runnable alPartidaCreada,
            String host,
            int puerto) {
        this(perfil, alCancelar, host, puerto);
    }

    public CrearPartida(
            Supplier<PerfilAnfitrion> perfil,
            Runnable alCancelar,
            String host,
            int puerto) {
        this.perfil = Objects.requireNonNull(perfil, "El proveedor del perfil es obligatorio.");
        this.alCancelar = Objects.requireNonNull(alCancelar, "La acción de cancelar es obligatoria.");
        this.host = host == null || host.isBlank() ? "localhost" : host.trim();
        this.puerto = puerto;
    }

    public void abrir() {
        IConectorCrearPartida conector = ServiceLoader.load(IConectorCrearPartida.class)
                .findFirst()
                .orElse(null);
        if (conector == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se encontró el conector del cliente. Ejecuta desde el módulo InterpretadorCliente.",
                    "Crear partida",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        ModeloCrearPartida modelo = new ModeloCrearPartida();
        IInterpretadorCliente interpretador;
        try {
            interpretador = conector.conectar(host, puerto, modelo);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo conectar con " + host + ":" + puerto + ". " + e.getMessage(),
                    "Crear partida",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Runnable abrirSalaEspera = () -> SalaEspera.crear(modelo, interpretador, alCancelar).setVisible(true);

        Consumer<String> errorPorDefecto = mensaje -> JOptionPane.showMessageDialog(
                null, mensaje, "Configuración de partida", JOptionPane.WARNING_MESSAGE);
        ControladorCrearPartida controlador = new ControladorCrearPartida(
                modelo,
                new AdaptadorInterpretadorCrearPartida(interpretador, perfil),
                errorPorDefecto,
                alCancelar,
                abrirSalaEspera,
                () -> conector.desconectar(interpretador));

        FrmConfiguracionPartida vista = new FrmConfiguracionPartida(modelo, controlador);
        controlador.setMostrarError(vista::mostrarError);
        vista.setVisible(true);
    }
}
