package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;

/**
 * Objeto que un campeón puede llevar equipado.
 * <p>
 * Un objeto no tiene efecto propio: solamente bonifica estadísticas del campeón
 * que lo lleva.
 */
public interface Objeto {
    /**
     * Obtiene el nombre del objeto.
     *
     * @return el nombre del objeto.
     */
    String obtenerNombre();

    /**
     * Obtiene cuánto bonifica este objeto a una estadística.
     *
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @return la bonificación, o cero si el objeto no afecta esa estadística.
     */
    int obtenerBonificacion(Estadistica estadistica);
}
