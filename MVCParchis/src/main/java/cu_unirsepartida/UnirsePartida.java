package cu_unirsepartida;

import cu_unirsepartida.controlador.ControladorUnirsePartida;
import cu_unirsepartida.interfaces.IConectorPartida;
import cu_unirsepartida.modelo.ModeloUnirsePartida;
import cu_unirsepartida.modelo.PerfilUnion;
import cu_unirsepartida.vistas.FrmUnirsePartida;
import java.util.ServiceLoader;
import java.util.function.Supplier;

/**
 * Entrada del CU Unirse a Partida para la pantalla de inicio: arma el modelo,
 * el controlador y la primera ventana (FrmUnirsePartida) y la muestra.
 *
 * @author Dario
 */
public final class UnirsePartida {
    private final Supplier<PerfilUnion> perfil;
    private final Runnable abrirConfigurarPerfil;
    private final Runnable alRegresar;

    /**
     * @param perfil                el perfil guardado en Configurar Perfil
     * @param abrirConfigurarPerfil abre la pantalla de Configurar Perfil (include)
     * @param alRegresar            vuelve a mostrar la pantalla de inicio
     */
    public UnirsePartida(Supplier<PerfilUnion> perfil, Runnable abrirConfigurarPerfil, Runnable alRegresar) {
        this.perfil = perfil;
        this.abrirConfigurarPerfil = abrirConfigurarPerfil;
        this.alRegresar = alRegresar;
    }

    public void abrir() {
        ModeloUnirsePartida modelo = new ModeloUnirsePartida();
        ControladorUnirsePartida controlador = new ControladorUnirsePartida(
                modelo, buscarConector(), perfil, abrirConfigurarPerfil, alRegresar);
        new FrmUnirsePartida(controlador, modelo).setVisible(true);
    }

    // La implementación está en el módulo InterpretadorCliente (ver IConectorPartida).
    private static IConectorPartida buscarConector() {
        return ServiceLoader.load(IConectorPartida.class).findFirst().orElse(null);
    }
}
