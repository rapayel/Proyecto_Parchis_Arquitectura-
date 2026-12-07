package cu_iniciarpartida.interfaces;

/** Sujeto observado del caso de uso (según diagrama). */
public interface ISujeto {
    void agregarObservador(IObservador obs);
    void eliminarObservador(IObservador obs);
    void notificarObservadores();
}
