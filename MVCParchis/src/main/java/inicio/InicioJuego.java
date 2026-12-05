package inicio;

import controlador.ControladorConfiguracion;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la pantalla de inicio.
 *
 * Aquí se inyectan las implementaciones de los casos de uso. Mientras se
 * añaden, se usan acciones temporales que muestran un aviso; al incorporarlos
 * basta con sustituir esas expresiones lambda por las instancias reales, sin
 * modificar la vista ni el controlador.
 */
public final class InicioJuego {
    
    private static ControladorConfiguracion c;
    
    private InicioJuego() {
        this.c = new ControladorConfiguracion();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ControladorInicio controlador = new ControladorInicio(
                    () -> c.abrirConfigJugador(),
                    () -> avisoTemporal("Unirse a partida"),
                    () -> avisoTemporal("Crear partida"),
                    () -> System.exit(0));
            new FrmInicio(controlador).setVisible(true);
        });
    }

    private static void avisoTemporal(String casoUso) {
        JOptionPane.showMessageDialog(
                null,
                "El caso de uso '" + casoUso + "' se integrará próximamente.",
                "Parchís",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
