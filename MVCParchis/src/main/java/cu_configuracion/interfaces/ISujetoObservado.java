/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package interfaces;

/**
 *
 * @author Edgar Urias
 */
public interface ISujetoObservado {

    void notificarObservadores();

    void agregarObservador(IObservador obs);

    void eliminarObservador(IObservador obs);
}
