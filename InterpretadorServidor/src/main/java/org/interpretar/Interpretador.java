package org.interpretar;

import org.dtos.IniciarPartidaDTO;
import org.dtos.resIniciarPartidaDTO;
import org.dtos.respuestaConfirmacionDTO;
import org.dtos.solicitudConfirmacionDTO;
import java.util.function.Consumer;
import java.util.function.BiConsumer;
import java.io.UncheckedIOException;
import org.code_desc.CodeDesc;
import org.dominio.fachada.IFachadaJuego;
import org.dtos.ErrorJuegoDTO;
import org.dtos.IDTO;
import org.dtos.LanzarDadoDTO;
import org.dtos.ResultadoLanzarDadoDTO;
import org.dtos.ResultadoSeleccionarFichaDTO;
import org.dtos.SeleccionarFichaDTO;

public class Interpretador {
    private final IFachadaJuego juego;
    private final Consumer<byte[]> difusor;
    private final BiConsumer<Integer, byte[]> enviadorDeErrores;
    private final Runnable alIniciarPartida;

    public Interpretador(
            IFachadaJuego juego,
            Consumer<byte[]> difusor,
            BiConsumer<Integer, byte[]> enviadorDeErrores) {
        this(juego, difusor, enviadorDeErrores, () -> { });
    }

    public Interpretador(
            IFachadaJuego juego,
            Consumer<byte[]> difusor,
            BiConsumer<Integer, byte[]> enviadorDeErrores,
            Runnable alIniciarPartida) {
        if (juego == null || difusor == null || enviadorDeErrores == null
                || alIniciarPartida == null) {
            throw new IllegalArgumentException("La fachada y los canales de respuesta son obligatorios.");
        }
        this.juego = juego;
        this.difusor = difusor;
        this.enviadorDeErrores = enviadorDeErrores;
        this.alIniciarPartida = alIniciarPartida;
    }

    public synchronized void procesarEntrada(int idJugadorAsignado, byte[] bytes) {
    if (bytes == null || bytes.length == 0) {
        enviarError(idJugadorAsignado, "La solicitud no contiene datos.");
        return;
    }

    IDTO solicitud;
    try {
        solicitud = CodeDesc.bytesAObjeto(bytes);
    } catch (IllegalArgumentException | UncheckedIOException e) {
        enviarError(idJugadorAsignado, e.getMessage());
        return;
    }
    if (solicitud == null) {
        enviarError(idJugadorAsignado, "No se pudo reconstruir el DTO de la solicitud.");
        return;
    }

    try {
        IDTO respuesta;
        if (solicitud instanceof LanzarDadoDTO lanzarDado) {
            validarJugadorAsignado(idJugadorAsignado, lanzarDado.getIdJugador());
            respuesta = juego.lanzarDado(lanzarDado);

        } else if (solicitud instanceof SeleccionarFichaDTO seleccionarFicha) {
            validarJugadorAsignado(idJugadorAsignado, seleccionarFicha.getIdJugador());
            respuesta = juego.seleccionarFicha(seleccionarFicha);

        } else if (solicitud instanceof IniciarPartidaDTO iniciar) {
            validarJugadorAsignado(idJugadorAsignado, iniciar.getIdJugadorAdmin());
            resIniciarPartidaDTO resultado = juego.iniciarPartida(iniciar);

            if ("SOLICITAR_CONFIRMACION".equals(resultado.getMensaje())) {
                byte[] solicitudConf = CodeDesc.objetoABytes(
                        new solicitudConfirmacionDTO(iniciar.getIdJugadorAdmin(), iniciar.getIdSala()));
                if (solicitudConf != null) {
                    difusor.accept(solicitudConf);
                }
                return;
            }
            respuesta = resultado;

        } else if (solicitud instanceof respuestaConfirmacionDTO confirmacion) {
            validarJugadorAsignado(idJugadorAsignado, confirmacion.getIdJugador());
            boolean aceptada = juego.registrarConfirmacion(
                    confirmacion.getIdJugador(), confirmacion.isRespuesta());

            if (!aceptada) {
                byte[] cancelada = CodeDesc.objetoABytes(
                        new resIniciarPartidaDTO(false, "Inicio de partida cancelado.", new int[0], -1, 0));
                if (cancelada != null) {
                    difusor.accept(cancelada);
                }
                return;
            }

            resIniciarPartidaDTO inicio = juego.confirmarEIniciarSiCorresponde();
            if (!inicio.isExito()) {
                return; // faltan confirmaciones
            }
            respuesta = inicio;

        } else {
            throw new IllegalArgumentException(
                    "Tipo de DTO de solicitud no soportado: " + solicitud.getClass().getName());
        }

        byte[] respuestaSerializada = CodeDesc.objetoABytes(respuesta);
        if (respuestaSerializada == null) {
            throw new IllegalStateException("No se pudo crear la respuesta de la solicitud.");
        }
        difusor.accept(respuestaSerializada);

        if (respuesta instanceof resIniciarPartidaDTO inicio && inicio.isExito()) {
            alIniciarPartida.run();
        }
    } catch (IllegalArgumentException | IllegalStateException e) {
        enviarError(idJugadorAsignado, e.getMessage());
    }
}

    private void enviarError(int idJugador, String mensaje) {
        enviadorDeErrores.accept(
                idJugador,
                CodeDesc.objetoABytes(new ErrorJuegoDTO(mensaje)));
    }

    private void validarJugadorAsignado(int jugadorAsignado, int jugadorSolicitado) {
        if (jugadorAsignado != jugadorSolicitado) {
            throw new IllegalArgumentException(
                    "La conexión pertenece al jugador " + jugadorAsignado
                    + ", no al jugador " + jugadorSolicitado + ".");
        }
    }
}
