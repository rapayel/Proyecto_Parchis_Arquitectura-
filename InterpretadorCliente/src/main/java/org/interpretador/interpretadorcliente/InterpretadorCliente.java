package org.interpretador.interpretadorcliente;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import org.code_desc.CodeDesc;
import org.dtos.IDTO;
import org.dtos.LanzarDadoDTO;
import org.dtos.SeleccionarFichaDTO;
import org.dtos.SolicitudUnirseDTO;
import org.presentacion.interfaces.IInterpretadorCliente;
import org.presentacion.mvc.ControladorUnirsePartida;
import org.presentacion.mvc.FrmUnirsePartida;
import org.presentacion.mvc.ModeloJuego;
import org.salida.ConexionClienteTCP;

public final class InterpretadorCliente implements IInterpretadorCliente, AutoCloseable {
    private static final int PUERTO_PREDETERMINADO = 5000;
    private static final String HOST_PREDETERMINADO = "localhost";

    private final ModeloJuego modelo;
    private ConexionClienteTCP conexion;
    // Identifica la última conexión pedida: lo que llegue de una anterior se ignora.
    private int intentoActual;

    public InterpretadorCliente(ModeloJuego modelo) {
        if (modelo == null) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
        }
        this.modelo = modelo;
    }

    public static void main(String[] args) {
        if (args.length > 2) {
            mostrarError("Uso: InterpretadorCliente [host del servidor] [puerto].");
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            mostrarError("El cliente necesita una pantalla para mostrar el juego.");
            return;
        }

        String host = args.length >= 1 ? args[0] : HOST_PREDETERMINADO;
        int puerto;
        try {
            puerto = args.length == 2 ? Integer.parseInt(args[1]) : PUERTO_PREDETERMINADO;
        } catch (NumberFormatException e) {
            mostrarError("El puerto debe ser un número válido.");
            return;
        }

        ModeloJuego modelo = new ModeloJuego();
        InterpretadorCliente interpretador = new InterpretadorCliente(modelo);
        SwingUtilities.invokeLater(() -> {
            FrmUnirsePartida ventana = new FrmUnirsePartida(
                    new ControladorUnirsePartida(interpretador),
                    modelo);
            ventana.setDireccion(host, puerto);
            ventana.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    interpretador.close();
                }
            });
            ventana.setVisible(true);
        });
    }

    private static void mostrarError(String mensaje) {
        System.err.println(mensaje);
        if (!GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(null, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void conectar(String host, int puerto) {
        int intento = iniciarIntento();
        modelo.prepararConexion();
        // Abrir la conexión puede tardar 5 s: se hace en otro hilo para no congelar la pantalla.
        Thread hilo = new Thread(() -> abrirConexion(intento, host, puerto), "Cliente-Conexion");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void abrirConexion(int intento, String host, int puerto) {
        try {
            ConexionClienteTCP nueva = new ConexionClienteTCP(
                    host,
                    puerto,
                    bytes -> {
                        if (esIntentoActual(intento)) {
                            procesarRespuesta(bytes);
                        }
                    },
                    error -> reportarError(intento, error.getMessage()));
            if (!conservarConexion(intento, nueva)) {
                nueva.close();
            }
        } catch (IOException | IllegalArgumentException e) {
            reportarError(intento, "No se encontró una partida en " + host + ":" + puerto + ".");
        }
    }

    private synchronized int iniciarIntento() {
        if (conexion != null) {
            conexion.close();
            conexion = null;
        }
        return ++intentoActual;
    }

    private synchronized boolean conservarConexion(int intento, ConexionClienteTCP nueva) {
        if (intento != intentoActual) {
            return false;
        }
        conexion = nueva;
        return true;
    }

    private synchronized boolean esIntentoActual(int intento) {
        return intento == intentoActual;
    }

    private void reportarError(int intento, String mensaje) {
        if (esIntentoActual(intento)) {
            modelo.reportarErrorConexion(mensaje);
        }
    }

    @Override
    public void solicitarUnirse(String nombre, String avatar) {
        try {
            modelo.prepararSolicitudUnirse();
            enviar(new SolicitudUnirseDTO(nombre, avatar));
        } catch (IOException e) {
            modelo.reportarErrorConexion(e.getMessage());
            close();
        } catch (RuntimeException e) {
            modelo.cancelarSolicitud(e.getMessage());
        }
    }

    @Override
    public void cancelar() {
        iniciarIntento();
        modelo.cancelarUnion();
    }

    private void procesarRespuesta(byte[] bytes) {
        try {
            IDTO dto = CodeDesc.bytesAObjeto(bytes);
            if (dto == null) {
                throw new IllegalArgumentException("La respuesta del servidor está vacía.");
            }
            modelo.recibirDTO(dto);
        } catch (RuntimeException e) {
            modelo.cancelarSolicitud("No se pudo interpretar la respuesta del servidor: " + e.getMessage());
        }
    }

    @Override
    public void solicitarLanzarDado() {
        enviarSolicitud(true, -1);
    }

    @Override
    public void solicitarSeleccionarFicha(int idFicha) {
        enviarSolicitud(false, idFicha);
    }

    private void enviarSolicitud(boolean lanzarDado, int idFicha) {
        try {
            if (lanzarDado) {
                modelo.prepararLanzamiento();
            } else {
                modelo.prepararSeleccion(idFicha);
            }

            IDTO solicitud = lanzarDado
                    ? new LanzarDadoDTO(modelo.getIdJugadorLocal())
                    : new SeleccionarFichaDTO(modelo.getIdJugadorLocal(), idFicha);
            enviar(solicitud);
        } catch (IOException e) {
            modelo.reportarErrorConexion(e.getMessage());
            close();
        } catch (RuntimeException e) {
            modelo.cancelarSolicitud(e.getMessage());
        }
    }

    private void enviar(IDTO dto) throws IOException {
        ConexionClienteTCP actual;
        synchronized (this) {
            actual = conexion;
        }
        if (actual == null) {
            throw new IOException("No hay conexión con el servidor.");
        }
        actual.enviar(CodeDesc.objetoABytes(dto));
    }

    @Override
    public void close() {
        iniciarIntento();
    }
}
