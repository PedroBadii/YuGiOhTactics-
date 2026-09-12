package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;

/**
 * Objeto básico, que bonifica una única estadística.
 * <p>
 * Dos componentes pueden combinarse para formar un objeto más poderoso, que
 * ocupa un único espacio en el campeón que lo lleva.
 */
public class Componente implements Objeto {
    /**
     * Constructor de Componente.
     *
     * @param nombre       Nombre del componente.
     *                     No puede ser nulo ni vacío.
     * @param estadistica  Estadística que bonifica.
     *                     No puede ser nula.
     * @param bonificacion Cantidad que suma a esa estadística.
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o la estadística es nula.
     */
    public Componente(String nombre, Estadistica estadistica, int bonificacion) {
        // TODO: Completar.
    }

    @Override
    public String obtenerNombre() {
        // TODO: Completar.
        return "";
    }

    @Override
    public int obtenerBonificacion(Estadistica estadistica) {
        // TODO: Completar.
        return 0;
    }

    /**
     * Compara este componente con otro objeto.
     * <p>
     * Dos componentes son iguales si bonifican la misma estadística en la misma
     * cantidad y llevan el mismo nombre.
     *
     * @param otro Objeto a comparar.
     * @return true si representan el mismo componente, false en caso contrario.
     */
    @Override
    public boolean equals(Object otro) {
        // TODO: Completar.
        return false;
    }

    /**
     * Calcula el código de hash del componente.
     * <p>
     * Dos componentes iguales deben devolver el mismo código de hash.
     *
     * @return el código de hash.
     */
    @Override
    public int hashCode() {
        // TODO: Completar.
        return 0;
    }
}
