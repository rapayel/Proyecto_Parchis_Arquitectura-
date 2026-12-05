/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package interfaces;

/**
 * para los modelos ya que son modelos pero tambien son observados y tienen
 * esos metodos para los que los observan
 *
 * @author Edgar Urias
 */
public interface IModeloConfiguracion extends ISujetoObservado {
    
    default void insertarObservador(IObservador observador) {
        agregarObservador(observador);
    }
}
