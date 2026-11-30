package org.entrada;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import org.comunes.ContextoConexion;
import org.comunes.Observer;
import org.comunes.Subject;

public class ServidorTCP implements Subject, Runnable {
    private static final int MAX_CLIENTES_PERMITIDOS = 4;
    private static final int MAX_BYTES_POR_MENSAJE = 1_048_576;

    private final int puerto;
    private final int maxClientes;
    private final Function<Integer, byte[]> crearBienvenida;
    private final Supplier<byte[]> crearRechazo;
    private final boolean[] idsAsignados;
    private final CopyOnWriteArrayList<Observer> observers = new CopyOnWriteArrayList<>();
    private final List<ClienteConectado> clientes = new CopyOnWriteArrayList<>();
    private volatile boolean activo;
    private volatile ServerSocket serverSocket;
    private volatile IntConsumer manejadorDesconexion;
    private ContextoConexion contextoActual;
    private ExecutorService hilosClientes;

    public ServidorTCP(int puerto) {
        this(puerto, MAX_CLIENTES_PERMITIDOS, null, null);
    }

    public ServidorTCP(
            int puerto,
            int maxClientes,
            Function<Integer, byte[]> crearBienvenida,
            Supplier<byte[]> crearRechazo) {
        if (puerto < 0 || puerto > 65535) {
            throw new IllegalArgumentException("El puerto debe estar entre 0 y 65535.");
        }
        if (maxClientes < 2 || maxClientes > MAX_CLIENTES_PERMITIDOS) {
            throw new IllegalArgumentException("La sala debe tener entre 2 y 4 jugadores.");
        }
        this.puerto = puerto;
        this.maxClientes = maxClientes;
        this.crearBienvenida = crearBienvenida;
        this.crearRechazo = crearRechazo;
        this.idsAsignados = new boolean[maxClientes];
    }

    /**
     * Define a quién se le avisa (con el id de la conexión) cuando un cliente
     * se desconecta.
     */
    public void setManejadorDesconexion(IntConsumer manejadorDesconexion) {
        this.manejadorDesconexion = manejadorDesconexion;
    }

    public synchronized void iniciar() throws IOException {
        if (activo) {
            return;
        }

        ServerSocket servidor = new ServerSocket(puerto);
        serverSocket = servidor;
        hilosClientes = Executors.newFixedThreadPool(maxClientes);
        activo = true;
        new Thread(this, "ServidorTCP-Hilo").start();
    }

    public void detener() {
        activo = false;
        ServerSocket servidor = serverSocket;
        if (servidor != null) {
            try {
                servidor.close();
            } catch (IOException e) {
                System.err.println("[ServidorTCP] Error al cerrar el servidor: " + e.getMessage());
            }
        }

        for (ClienteConectado cliente : clientes) {
            cerrarCliente(cliente);
        }

        ExecutorService executor = hilosClientes;
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    public int getPuertoEscucha() {
        ServerSocket servidor = serverSocket;
        return servidor == null ? puerto : servidor.getLocalPort();
    }

    public int getNumeroClientesConectados() {
        return clientes.size();
    }

    public void enviarATodos(byte[] bytes) {
        validarMensaje(bytes);
        List<ClienteConectado> desconectados = new ArrayList<>();
        for (ClienteConectado cliente : clientes) {
            try {
                cliente.enviar(bytes);
            } catch (IOException e) {
                System.err.println("[ServidorTCP] Se desconectó un cliente durante la difusión: "
                        + e.getMessage());
                desconectados.add(cliente);
            }
        }
        // Se cierran al final porque cerrar a uno puede difundir una sala más
        // nueva, y los demás recibirían después la que se estaba mandando.
        for (ClienteConectado cliente : desconectados) {
            cerrarCliente(cliente);
        }
    }

    public void enviarAJugador(int idJugador, byte[] bytes) throws IOException {
        validarMensaje(bytes);
        for (ClienteConectado cliente : clientes) {
            if (cliente.idJugador + 1 == idJugador) {
                try {
                    cliente.enviar(bytes);
                    return;
                } catch (IOException e) {
                    cerrarCliente(cliente);
                    throw e;
                }
            }
        }
        throw new IOException("El jugador " + idJugador + " no tiene una conexión activa.");
    }

    @Override
    public void run() {
        System.out.println("[ServidorTCP] Escuchando en el puerto " + getPuertoEscucha() + ".");
        try {
            while (activo) {
                Socket socket = serverSocket.accept();
                aceptarCliente(socket);
            }
        } catch (IOException e) {
            if (activo) {
                System.err.println("[ServidorTCP] Error aceptando conexiones: " + e.getMessage());
            }
        } finally {
            detener();
            System.out.println("[ServidorTCP] Servidor detenido.");
        }
    }

    private void aceptarCliente(Socket socket) {
        int idJugador = asignarIdJugador();
        if (idJugador == -1) {
            System.err.println("[ServidorTCP] Se rechazó una conexión: la sala está completa.");
            rechazarCliente(socket);
            return;
        }

        ClienteConectado cliente = null;
        try {
            cliente = new ClienteConectado(socket, idJugador);
            // El candado del cliente evita que reciba una difusión de la sala
            // antes que su bienvenida.
            synchronized (cliente) {
                clientes.add(cliente);
                enviarBienvenida(cliente);
            }
            ClienteConectado clienteAceptado = cliente;
            hilosClientes.execute(() -> atenderCliente(clienteAceptado));
            System.out.println("[ServidorTCP] Jugador " + (idJugador + 1)
                    + " conectado. Total: " + clientes.size());
        } catch (IOException | RuntimeException e) {
            if (cliente != null) {
                cerrarCliente(cliente);
            } else {
                liberarIdJugador(idJugador);
                cerrarSocket(socket);
            }
            System.err.println("[ServidorTCP] No se pudo aceptar al cliente: " + e.getMessage());
        }
    }

    private void atenderCliente(ClienteConectado cliente) {
        try (DataInputStream entrada = new DataInputStream(cliente.socket.getInputStream())) {
            while (activo && !cliente.socket.isClosed()) {
                int longitud;
                try {
                    longitud = entrada.readInt();
                } catch (EOFException e) {
                    break;
                }

                if (longitud < 1 || longitud > MAX_BYTES_POR_MENSAJE) {
                    throw new IOException("Longitud de mensaje inválida: " + longitud);
                }

                byte[] bytes = new byte[longitud];
                entrada.readFully(bytes);
                notificarObservadores(new ContextoConexion(null, 0, bytes, cliente.idJugador + 1));
            }
        } catch (IOException e) {
            if (activo && !cliente.socket.isClosed()) {
                System.err.println("[ServidorTCP] Error recibiendo un mensaje: " + e.getMessage());
            }
        } finally {
            cerrarCliente(cliente);
        }
    }

    private synchronized void notificarObservadores(ContextoConexion contexto) {
        contextoActual = contexto;
        try {
            notifyObservers();
        } finally {
            contextoActual = null;
        }
    }

    @Override
    public void addObserver(Observer observer) {
        if (observer != null) {
            observers.addIfAbsent(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        ContextoConexion contexto = contextoActual;
        if (contexto == null) {
            return;
        }
        for (Observer observer : observers) {
            try {
                observer.update(contexto);
            } catch (RuntimeException e) {
                System.err.println("[ServidorTCP] No se pudo procesar el mensaje: " + e.getMessage());
            }
        }
    }

    private void cerrarCliente(ClienteConectado cliente) {
        if (clientes.remove(cliente)) {
            cerrarSocket(cliente.socket);
            System.out.println("[ServidorTCP] Jugador " + (cliente.idJugador + 1)
                    + " desconectado. Total: " + clientes.size());
            // Se avisa antes de liberar el id para que otro cliente no lo reciba
            // mientras el jugador anterior sigue inscrito.
            avisarDesconexion(cliente);
            liberarIdJugador(cliente.idJugador);
        }
    }

    private void avisarDesconexion(ClienteConectado cliente) {
        IntConsumer manejador = manejadorDesconexion;
        if (!activo || manejador == null) {
            return;
        }
        try {
            manejador.accept(cliente.idJugador + 1);
        } catch (RuntimeException e) {
            System.err.println("[ServidorTCP] No se pudo avisar la desconexión: " + e.getMessage());
        }
    }

    // Los ids tienen su propio candado: si usaran el del servidor, una
    // desconexión durante una difusión podría bloquear a los dos hilos.
    private int asignarIdJugador() {
        synchronized (idsAsignados) {
            for (int i = 0; i < idsAsignados.length; i++) {
                if (!idsAsignados[i]) {
                    idsAsignados[i] = true;
                    return i;
                }
            }
            return -1;
        }
    }

    private void liberarIdJugador(int idJugador) {
        synchronized (idsAsignados) {
            idsAsignados[idJugador] = false;
        }
    }

    private void enviarBienvenida(ClienteConectado cliente) throws IOException {
        if (crearBienvenida == null) {
            return;
        }
        byte[] bytes = crearBienvenida.apply(cliente.idJugador + 1);
        validarMensaje(bytes);
        cliente.enviar(bytes);
    }

    private void rechazarCliente(Socket socket) {
        try {
            if (crearRechazo != null) {
                byte[] bytes = crearRechazo.get();
                validarMensaje(bytes);
                new ClienteConectado(socket, -1).enviar(bytes);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[ServidorTCP] No se pudo avisar el rechazo: " + e.getMessage());
        } finally {
            cerrarSocket(socket);
        }
    }

    private static void validarMensaje(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_BYTES_POR_MENSAJE) {
            throw new IllegalArgumentException("El mensaje debe contener entre 1 y "
                    + MAX_BYTES_POR_MENSAJE + " bytes.");
        }
    }

    private void cerrarSocket(Socket socket) {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("[ServidorTCP] Error al cerrar un socket: " + e.getMessage());
        }
    }

    private static final class ClienteConectado {
        private final Socket socket;
        private final DataOutputStream salida;
        private final int idJugador;

        private ClienteConectado(Socket socket, int idJugador) throws IOException {
            this.socket = socket;
            this.salida = new DataOutputStream(socket.getOutputStream());
            this.idJugador = idJugador;
        }

        private synchronized void enviar(byte[] bytes) throws IOException {
            salida.writeInt(bytes.length);
            salida.write(bytes);
            salida.flush();
        }
    }
}
