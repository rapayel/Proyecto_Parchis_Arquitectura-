package inicio;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JFrame;

/**
 * Pantalla de inicio del juego: cabecera con configuración y salida, logotipo
 * central y accesos a crear partida y unirse a partida.
 *
 * @author Equipo 1
 */
public final class FrmInicio extends JFrame {
    private static final Color AMARILLO = new Color(255, 166, 0);
    private static final Color ROJO = new Color(226, 42, 42);
    private static final Color VERDE = new Color(32, 140, 60);
    private static final Color AZUL = new Color(23, 104, 195);

    public FrmInicio(ControladorInicio controlador) {
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de inicio es obligatorio.");
        }

        setTitle("Parchís");
        PanelFondoInicio contenido = new PanelFondoInicio();
        contenido.setLayout(null);
        setContentPane(contenido);

        contenido.add(crearBotonSuperior("Config", AMARILLO, 32, 13, controlador::configurarPerfil));
        contenido.add(crearBotonSuperior("Salir", ROJO, 855, 15, controlador::salir));

        PanelLogo logo = new PanelLogo();
        logo.setBounds(136, 152, 688, 168);
        contenido.add(logo);

        BotonRedondeado crear = new BotonRedondeado("+  Crear partida", VERDE, 62);
        crear.setBounds(92, 385, 348, 125);
        crear.addActionListener(e -> controlador.crearPartida());
        contenido.add(crear);

        BotonRedondeado unirse = new BotonRedondeado("Unirse a partida", AZUL, 62);
        unirse.setBounds(524, 385, 386, 125);
        unirse.addActionListener(e -> controlador.unirsePartida());
        contenido.add(unirse);

        setSize(960, 640);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private static BotonRedondeado crearBotonSuperior(
            String texto, Color color, int x, int tamanoFuente, Runnable accion) {
        BotonRedondeado boton = new BotonRedondeado(texto, color, 24);
        boton.setBounds(x, 13, 74, 74);
        boton.setFont(new Font("Segoe UI", Font.BOLD, tamanoFuente));
        boton.addActionListener(e -> accion.run());
        return boton;
    }
}
