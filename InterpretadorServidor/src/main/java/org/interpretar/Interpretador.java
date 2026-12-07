package org.interpretar;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import org.code_desc.CodeDesc;
import org.dominio.fachada.IFachadaJuego;
import org.dtos.ConfirmarInicioDTO;
import org.dtos.ConsultarSalaDTO;
import org.dtos.CrearPartidaDTO;
import org.dtos.ErrorJuegoDTO;
import org.dtos.EstadoSalaDTO;
import org.dtos.IDTO;
import org.dtos.LanzarDadoDTO;
import org.dtos.PartidaCreadaDTO;
import org.dtos.ResultadoLanzarDadoDTO;
import org.dtos.ResultadoSolicitudUnionDTO;
import org.dtos.ResultadoSeleccionarFichaDTO;
import org.dtos.RespuestaSolicitudUnionDTO;
import org.dtos.SeleccionarFichaDTO;
import org.dtos.SolicitudUnionDTO;
import org.dtos.SolicitarInicioDTO;
import org.dtos.UnirsePartidaDTO;
import org.dtos.IniciarPartidaDTO;
import org.dtos.resIniciarPartidaDTO;
import org.dtos.respuestaConfirmacionDTO;
import org.dtos.solicitudConfirmacionDTO;

public class Interpretador {
    private final IFachadaJuego juego;
    private final Consumer<byte[]> difusor;
    private final BiConsumer<Integer, byte[]> enviadorDeErrores;
    private final Consumer<PartidaCreadaDTO> partidaCreada;
    private final Consumer<List<Integer>> sincronizarParticipantes;
    private final Runnable notificarPartidaIniciada;
    private final int capacidad;
    private final String[] nombres;
    private final int[] avatares;
    private final int[] colores;
    private final int[] votosInicio;
    private CrearPartidaDTO configuracionPartida;
    private UnirsePartidaDTO solicitudUnionPendiente;
    private int idSolicitudUnionPendiente;
    private int idAnfitrion;
    private boolean configurada;
    private boolean partidaIniciada;
    private boolean inicioPendiente;
    private int solicitanteInicio;
    private int fichasPorJugador = 4;
    private int casillasSegurasPorAla = 1;
    private int numeroSalidaDado = 5;

    public Interpretador(
            IFachadaJuego juego,
            Consumer<byte[]> difusor,
            BiConsumer<Integer, byte[]> enviadorDeErrores) {
        this(juego, difusor, enviadorDeErrores, null, 4);
    }

    public Interpretador(
            IFachadaJuego juego,
            Consumer<byte[]> difusor,
            BiConsumer<Integer, byte[]> enviadorDeErrores,
            Consumer<PartidaCreadaDTO> partidaCreada) {
        this(juego, difusor, enviadorDeErrores, partidaCreada, 4);
    }

    public Interpretador(
            IFachadaJuego juego,
            Consumer<byte[]> difusor,
            BiConsumer<Integer, byte[]> enviadorDeErrores,
            Consumer<PartidaCreadaDTO> partidaCreada,
            int capacidad) {
        this(juego, difusor, enviadorDeErrores, partidaCreada, capacidad, () -> {});
    }

    public Interpretador(
            IFachadaJuego juego,
            Consumer<byte[]> difusor,
            BiConsumer<Integer, byte[]> enviadorDeErrores,
            Consumer<PartidaCreadaDTO> partidaCreada,
            int capacidad,
            Runnable notificarPartidaIniciada) {
        this(juego, difusor, enviadorDeErrores, partidaCreada, capacidad,
                notificarPartidaIniciada, participantes -> {});
    }

    public Interpretador(
            IFachadaJuego juego,
            Consumer<byte[]> difusor,
            BiConsumer<Integer, byte[]> enviadorDeErrores,
            Consumer<PartidaCreadaDTO> partidaCreada,
            int capacidad,
            Runnable notificarPartidaIniciada,
            Consumer<List<Integer>> sincronizarParticipantes) {
        if (juego == null || difusor == null || enviadorDeErrores == null) {
            throw new IllegalArgumentException("La fachada y los canales de respuesta son obligatorios.");
        }
        if (capacidad < 2 || capacidad > 4) {
            throw new IllegalArgumentException("La sala debe admitir entre 2 y 4 jugadores.");
        }
        if (notificarPartidaIniciada == null) {
            throw new IllegalArgumentException("El notificador de inicio de partida es obligatorio.");
        }
        if (sincronizarParticipantes == null) {
            throw new IllegalArgumentException("El sincronizador de participantes es obligatorio.");
        }
        this.juego = juego;
        this.difusor = difusor;
        this.enviadorDeErrores = enviadorDeErrores;
        this.partidaCreada = partidaCreada;
        this.sincronizarParticipantes = sincronizarParticipantes;
        this.notificarPartidaIniciada = notificarPartidaIniciada;
        this.capacidad = capacidad;
        this.nombres = new String[capacidad];
        this.avatares = new int[capacidad];
        this.colores = new int[capacidad];
        this.votosInicio = new int[capacidad];
    }

    public synchronized void procesarEntrada(int idJugadorAsignado, byte[] bytes) {
        if (!esJugadorValido(idJugadorAsignado)) {
            enviarError(idJugadorAsignado, "El servidor asignó un identificador de jugador inválido.");
            return;
        }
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
            if (solicitud instanceof UnirsePartidaDTO unirse) {
                solicitarUnion(idJugadorAsignado, unirse);
                return;
            }
            if (solicitud instanceof CrearPartidaDTO crearPartida) {
                crearPartida(idJugadorAsignado, crearPartida);
                return;
            }
            if (solicitud instanceof RespuestaSolicitudUnionDTO respuestaUnion) {
                resolverSolicitudUnion(idJugadorAsignado, respuestaUnion);
                return;
            }
            if (solicitud instanceof ConsultarSalaDTO) {
                enviarDirecto(idJugadorAsignado, crearEstadoSala());
                return;
            }
            if (solicitud instanceof SolicitarInicioDTO) {
                solicitarInicio(idJugadorAsignado);
                return;
            }
            if (solicitud instanceof ConfirmarInicioDTO confirmar) {
                confirmarInicio(idJugadorAsignado, confirmar.isAceptar());
                return;
            }
            if (solicitud instanceof IniciarPartidaDTO iniciar) {
                validarJugadorAsignado(idJugadorAsignado, iniciar.getIdJugadorAdmin());
                sincronizarParticipantesRegistrados();
                resIniciarPartidaDTO resultado = juego.iniciarPartida(iniciar);
                if ("SOLICITAR_CONFIRMACION".equals(resultado.getMensaje())) {
                    difundir(new solicitudConfirmacionDTO(
                            iniciar.getIdJugadorAdmin(), iniciar.getIdSala()));
                    return;
                }
                difundir(resultado);
                if (resultado.isExito()) {
                    partidaIniciada = true;
                    notificarPartidaIniciada.run();
                }
                return;
            }
            if (solicitud instanceof respuestaConfirmacionDTO confirmacion) {
                validarJugadorAsignado(idJugadorAsignado, confirmacion.getIdJugador());
                boolean aceptada = juego.registrarConfirmacion(
                        confirmacion.getIdJugador(), confirmacion.isRespuesta());
                if (!aceptada) {
                    difundir(new resIniciarPartidaDTO(
                            false, "Inicio de partida cancelado.", new int[0], -1, 0));
                    return;
                }
                sincronizarParticipantesRegistrados();
                resIniciarPartidaDTO inicio = juego.confirmarEIniciarSiCorresponde();
                if (!inicio.isExito()) {
                    return; 
                }
                difundir(inicio);
                partidaIniciada = true;
                notificarPartidaIniciada.run();
                return;
            }

            validarJugadorRegistrado(idJugadorAsignado);
            if (solicitud instanceof LanzarDadoDTO lanzarDado) {
                validarJugadorAsignado(idJugadorAsignado, lanzarDado.getIdJugador());
                validarPartidaIniciada();
                difundir(juego.lanzarDado(lanzarDado));
            } else if (solicitud instanceof SeleccionarFichaDTO seleccionarFicha) {
                validarJugadorAsignado(idJugadorAsignado, seleccionarFicha.getIdJugador());
                validarPartidaIniciada();
                ResultadoSeleccionarFichaDTO resultado = juego.seleccionarFicha(seleccionarFicha);
                difundir(resultado);
                if (resultado.isGanador()) {
                    difundir(juego.obtenerClasificacionFinal());
                }
            } else {
                throw new IllegalArgumentException(
                        "Tipo de DTO de solicitud no soportado: " + solicitud.getClass().getName());
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            enviarError(idJugadorAsignado, e.getMessage());
        }
    }

    private void crearPartida(int idJugador, CrearPartidaDTO dto) {
        if (idJugador != 1 || idAnfitrion != 0 || configurada) {
            throw new IllegalStateException("Solo el primer jugador puede crear esta sala.");
        }
        validarConfiguracion(dto);
        juego.configurarPartida(
                dto.getFichasPorJugador(),
                dto.getCasillasSegurasPorAla(),
                dto.getNumeroSalidaDado());
        UnirsePartidaDTO perfil = new UnirsePartidaDTO(
                dto.getNombreAnfitrion(),
                dto.getAvatarAnfitrion(),
                dto.getColorAnfitrion());
        validarPerfil(idJugador, perfil);
        int indice = idJugador - 1;
        nombres[indice] = perfil.getNombre().trim();
        avatares[indice] = perfil.getAvatarId();
        colores[indice] = perfil.getColorId();
        idAnfitrion = idJugador;
        configuracionPartida = dto;
        configurada = true;
        fichasPorJugador = dto.getFichasPorJugador();
        casillasSegurasPorAla = dto.getCasillasSegurasPorAla();
        numeroSalidaDado = dto.getNumeroSalidaDado();
        PartidaCreadaDTO creada = new PartidaCreadaDTO(
                fichasPorJugador,
                casillasSegurasPorAla,
                numeroSalidaDado,
                capacidad);
        if (partidaCreada != null) {
            partidaCreada.accept(creada);
        }
        difundir(creada);
        difundirEstadoSala();
    }

    private void solicitarUnion(int idJugador, UnirsePartidaDTO perfil) {
        if (!configurada || idAnfitrion == 0) {
            throw new IllegalStateException("El anfitrión todavía no ha creado la partida.");
        }
        if (partidaIniciada || inicioPendiente) {
            difundirEstadoSala();
            throw new IllegalStateException("La partida ya no acepta solicitudes para unirse.");
        }
        if (idJugador == idAnfitrion || nombres[idJugador - 1] != null) {
            throw new IllegalStateException("Este jugador ya está dentro de la sala.");
        }
        if (numeroRegistrados() >= capacidad) {
            throw new IllegalStateException("La sala ya está llena.");
        }
        if (solicitudUnionPendiente != null) {
            throw new IllegalStateException("El anfitrión está atendiendo otra solicitud.");
        }
        for (int i = 0; i < idJugador - 1; i++) {
            if (nombres[i] == null) {
                throw new IllegalStateException(
                        "El anfitrión debe aceptar primero a los jugadores anteriores.");
            }
        }
        validarPerfil(idJugador, perfil);
        solicitudUnionPendiente = new UnirsePartidaDTO(
                perfil.getNombre().trim(),
                perfil.getAvatarId(),
                perfil.getColorId());
        idSolicitudUnionPendiente = idJugador;
        enviarDirecto(
                idAnfitrion,
                new SolicitudUnionDTO(
                        idJugador,
                        solicitudUnionPendiente.getNombre(),
                        solicitudUnionPendiente.getAvatarId(),
                        solicitudUnionPendiente.getColorId()));
    }

    private void resolverSolicitudUnion(int idJugadorAnfitrion, RespuestaSolicitudUnionDTO respuesta) {
        validarAnfitrion(idJugadorAnfitrion);
        if (solicitudUnionPendiente == null
                || respuesta.getIdJugador() != idSolicitudUnionPendiente) {
            throw new IllegalStateException("La solicitud ya no está pendiente.");
        }
        int idSolicitante = idSolicitudUnionPendiente;
        if (respuesta.isAceptar()) {
            validarPerfil(idSolicitante, solicitudUnionPendiente);
            int indice = idSolicitante - 1;
            nombres[indice] = solicitudUnionPendiente.getNombre();
            avatares[indice] = solicitudUnionPendiente.getAvatarId();
            colores[indice] = solicitudUnionPendiente.getColorId();
        } else {
            enviarError(idSolicitante, "El anfitrión rechazó tu solicitud para unirte.");
        }
        solicitudUnionPendiente = null;
        idSolicitudUnionPendiente = 0;
        enviarDirecto(
                idAnfitrion,
                new ResultadoSolicitudUnionDTO(idSolicitante, respuesta.isAceptar()));
        difundirEstadoSala();
        if (respuesta.isAceptar()) {
            iniciarAutomaticamenteSiCorresponde();
        }
    }

    private void validarAnfitrion(int idJugador) {
        if (idJugador != idAnfitrion || idAnfitrion == 0) {
            throw new IllegalStateException("Solo el anfitrión puede aceptar solicitudes.");
        }
    }

    private void validarPerfil(int idJugador, UnirsePartidaDTO perfil) {
        int indice = idJugador - 1;
        if (!esJugadorValido(idJugador) || perfil == null) {
            throw new IllegalArgumentException("El perfil de jugador no es válido.");
        }
        String nombre = perfil.getNombre() == null ? "" : perfil.getNombre().trim();
        if (nombre.isEmpty() || nombre.length() > 24) {
            throw new IllegalArgumentException("El nombre debe contener entre 1 y 24 caracteres.");
        }
        if (nombre.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("El nombre contiene caracteres no permitidos.");
        }
        if (perfil.getAvatarId() < 1 || perfil.getAvatarId() > 12
                || perfil.getColorId() < 1
                || perfil.getColorId() > UnirsePartidaDTO.MAX_COLOR_ID) {
            throw new IllegalArgumentException("El avatar o color seleccionado no es válido.");
        }
        for (int i = 0; i < capacidad; i++) {
            if (i != indice && nombres[i] != null) {
                validarNoDuplicado(i, nombre, perfil);
            }
        }
        if (solicitudUnionPendiente != null && idSolicitudUnionPendiente != idJugador) {
            if (solicitudUnionPendiente.getNombre().equalsIgnoreCase(nombre)
                    || solicitudUnionPendiente.getAvatarId() == perfil.getAvatarId()
                    || solicitudUnionPendiente.getColorId() == perfil.getColorId()) {
                throw new IllegalArgumentException("El perfil coincide con una solicitud pendiente.");
            }
        }
    }

    private void validarNoDuplicado(int indice, String nombre, UnirsePartidaDTO perfil) {
        if (nombres[indice].equalsIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ese nombre ya está ocupado en la sala.");
        }
        if (avatares[indice] == perfil.getAvatarId()) {
            throw new IllegalArgumentException("Ese avatar ya está ocupado en la sala.");
        }
        if (colores[indice] == perfil.getColorId()) {
            throw new IllegalArgumentException("Ese color ya está ocupado en la sala.");
        }
    }

    private void solicitarInicio(int idJugador) {
        validarJugadorRegistrado(idJugador);
        if (!configurada) {
            throw new IllegalStateException("Primero se debe crear y configurar la partida.");
        }
        if (partidaIniciada) {
            throw new IllegalStateException("La partida ya inició.");
        }
        if (inicioPendiente) {
            throw new IllegalStateException("Ya hay una solicitud de inicio pendiente.");
        }
        if (solicitudUnionPendiente != null) {
            throw new IllegalStateException("Atiende la solicitud para unirse antes de iniciar.");
        }
        if (numeroRegistrados() < 2) {
            throw new IllegalStateException("Se necesitan al menos dos jugadores para iniciar.");
        }
        inicioPendiente = true;
        solicitanteInicio = idJugador;
        limpiarVotos();
        votosInicio[idJugador - 1] = 1;
        difundirEstadoSala();
    }

    private void confirmarInicio(int idJugador, boolean aceptar) {
        validarJugadorRegistrado(idJugador);
        if (!inicioPendiente || idJugador == solicitanteInicio) {
            throw new IllegalStateException("No tienes una solicitud de inicio que confirmar.");
        }
        if (votosInicio[idJugador - 1] != 0) {
            throw new IllegalStateException("Ya confirmaste esta solicitud de inicio.");
        }
        if (!aceptar) {
            int jugadorSolicitante = solicitanteInicio;
            cancelarInicio();
            enviarError(jugadorSolicitante, "La solicitud de inicio fue rechazada.");
            enviarError(idJugador, "Rechazaste la solicitud de inicio.");
            difundirEstadoSala();
            return;
        }
        votosInicio[idJugador - 1] = 1;
        boolean todosAceptaron = true;
        for (int i = 0; i < capacidad; i++) {
            if (nombres[i] != null && votosInicio[i] != 1) {
                todosAceptaron = false;
                break;
            }
        }
        if (todosAceptaron) {
            try {
                iniciarPartida();
            } catch (IllegalArgumentException | IllegalStateException e) {
                votosInicio[idJugador - 1] = 0;
                throw e;
            }
        }
        difundirEstadoSala();
    }

    private void iniciarAutomaticamenteSiCorresponde() {
        if (capacidad == 4 && configurada && numeroRegistrados() == 4) {
            iniciarPartida();
            difundirEstadoSala();
        }
    }

    private void iniciarPartida() {
        if (configuracionPartida == null || !configurada) {
            throw new IllegalStateException("La configuración de la partida no está disponible.");
        }
        int participantes = numeroRegistrados();
        if (participantes < 2) {
            throw new IllegalStateException("Se necesitan al menos dos jugadores para iniciar.");
        }
        sincronizarParticipantesRegistrados();
        resIniciarPartidaDTO resultado = juego.iniciarPartidaAutomatica();
        if (!resultado.isExito()) {
            throw new IllegalStateException(resultado.getMensaje());
        }
        difundir(resultado);
        PartidaCreadaDTO creada = new PartidaCreadaDTO(
                configuracionPartida.getFichasPorJugador(),
                configuracionPartida.getCasillasSegurasPorAla(),
                configuracionPartida.getNumeroSalidaDado(),
                participantes);
        notificarPartidaIniciada.run();
        if (partidaCreada != null) {
            partidaCreada.accept(creada);
        }
        partidaIniciada = true;
        inicioPendiente = false;
        solicitanteInicio = 0;
        limpiarVotos();
    }

    private void sincronizarParticipantesRegistrados() {
        List<Integer> participantes = new ArrayList<>();
        for (int i = 0; i < nombres.length; i++) {
            if (nombres[i] != null) {
                participantes.add(i + 1);
            }
        }
        sincronizarParticipantes.accept(List.copyOf(participantes));
    }

    private void validarConfiguracion(CrearPartidaDTO dto) {
        if (dto == null
                || dto.getFichasPorJugador() < 3 || dto.getFichasPorJugador() > 6
                || dto.getCasillasSegurasPorAla() < 1 || dto.getCasillasSegurasPorAla() > 5
                || dto.getNumeroSalidaDado() < 1 || dto.getNumeroSalidaDado() > 6) {
            throw new IllegalArgumentException(
                    "La configuración debe incluir entre 3 y 6 fichas, 1 y 5 casillas seguras "
                    + "y un dado de salida entre 1 y 6.");
        }
    }

    private void cancelarInicio() {
        inicioPendiente = false;
        solicitanteInicio = 0;
        limpiarVotos();
    }

    private void limpiarVotos() {
        for (int i = 0; i < votosInicio.length; i++) {
            votosInicio[i] = 0;
        }
    }

    private int numeroRegistrados() {
        int total = 0;
        for (String nombre : nombres) {
            if (nombre != null) {
                total++;
            }
        }
        return total;
    }

    private void validarJugadorRegistrado(int idJugador) {
        if (!esJugadorValido(idJugador) || nombres[idJugador - 1] == null) {
            throw new IllegalStateException("Debes unirte a la sala antes de realizar esta acción.");
        }
    }

    private boolean esJugadorValido(int idJugador) {
        return idJugador >= 1 && idJugador <= capacidad;
    }

    private void validarPartidaIniciada() {
        if (!partidaIniciada) {
            throw new IllegalStateException("La partida todavía no ha iniciado.");
        }
    }

    private void difundirEstadoSala() {
        difundir(crearEstadoSala());
    }

    private EstadoSalaDTO crearEstadoSala() {
        return new EstadoSalaDTO(
                capacidad,
                idAnfitrion,
                nombres,
                avatares,
                colores,
                configurada,
                fichasPorJugador,
                casillasSegurasPorAla,
                numeroSalidaDado,
                partidaIniciada,
                solicitanteInicio,
                votosInicio);
    }

    private void enviarDirecto(int idJugador, IDTO dto) {
        byte[] respuesta = CodeDesc.objetoABytes(dto);
        if (respuesta == null) {
            throw new IllegalStateException("No se pudo serializar la respuesta.");
        }
        enviadorDeErrores.accept(idJugador, respuesta);
    }

    private void difundir(IDTO dto) {
        byte[] respuesta = CodeDesc.objetoABytes(dto);
        if (respuesta == null) {
            throw new IllegalStateException("No se pudo serializar la respuesta.");
        }
        difusor.accept(respuesta);
    }

    private void enviarError(int idJugador, String mensaje) {
        enviadorDeErrores.accept(
                idJugador,
                CodeDesc.objetoABytes(new ErrorJuegoDTO(
                        mensaje == null || mensaje.isBlank()
                                ? "El servidor rechazó la solicitud."
                                : mensaje)));
    }

    private void validarJugadorAsignado(int jugadorAsignado, int jugadorSolicitado) {
        if (jugadorAsignado != jugadorSolicitado) {
            throw new IllegalArgumentException(
                    "La conexión pertenece al jugador " + jugadorAsignado
                    + ", no al jugador " + jugadorSolicitado + ".");
        }
    }
}
