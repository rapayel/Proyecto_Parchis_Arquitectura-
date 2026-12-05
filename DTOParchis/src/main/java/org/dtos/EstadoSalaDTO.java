package org.dtos;

public final class EstadoSalaDTO implements IDTO {
    private static final long serialVersionUID = 1L;

    private final int capacidad;
    private final int idAnfitrion;
    private final String[] nombres;
    private final int[] avatares;
    private final int[] colores;
    private final boolean configurada;
    private final int fichasPorJugador;
    private final int casillasSegurasPorAla;
    private final int numeroSalidaDado;
    private final boolean partidaIniciada;
    private final int solicitanteInicio;
    private final int[] votosInicio;

    public EstadoSalaDTO(
            int capacidad,
            int idAnfitrion,
            String[] nombres,
            int[] avatares,
            int[] colores,
            boolean configurada,
            int fichasPorJugador,
            int casillasSegurasPorAla,
            int numeroSalidaDado,
            boolean partidaIniciada,
            int solicitanteInicio,
            int[] votosInicio) {
        this.capacidad = capacidad;
        this.idAnfitrion = idAnfitrion;
        this.nombres = nombres.clone();
        this.avatares = avatares.clone();
        this.colores = colores.clone();
        this.configurada = configurada;
        this.fichasPorJugador = fichasPorJugador;
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        this.numeroSalidaDado = numeroSalidaDado;
        this.partidaIniciada = partidaIniciada;
        this.solicitanteInicio = solicitanteInicio;
        this.votosInicio = votosInicio.clone();
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getIdAnfitrion() {
        return idAnfitrion;
    }

    public String[] getNombres() {
        return nombres.clone();
    }

    public int[] getAvatares() {
        return avatares.clone();
    }

    public int[] getColores() {
        return colores.clone();
    }

    public boolean isConfigurada() {
        return configurada;
    }

    public int getFichasPorJugador() {
        return fichasPorJugador;
    }

    public int getCasillasSegurasPorAla() {
        return casillasSegurasPorAla;
    }

    public int getNumeroSalidaDado() {
        return numeroSalidaDado;
    }

    public boolean isPartidaIniciada() {
        return partidaIniciada;
    }

    public int getSolicitanteInicio() {
        return solicitanteInicio;
    }

    public int[] getVotosInicio() {
        return votosInicio.clone();
    }
}
