package org.ayed.tft.campeon;

/**
 * Rareza de un campeón.
 * <p>
 * Determina cuánto cuesta comprarlo en la tienda, cuánto se recupera al venderlo,
 * y cuántas copias suyas existen en la reserva de la tienda: cuanto más rara,
 * menos copias hay.
 */
public enum Rareza {
    COMUN,
    POCO_COMUN,
    RARA,
    EPICA,
    LEGENDARIA;

    /**
     * Obtiene el costo en oro de un campeón de esta rareza.
     *
     * @return el costo en oro.
     */
    public int obtenerCosto() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene cuántas copias de cada campeón de esta rareza tiene la reserva de la
     * tienda al comenzar la partida.
     *
     * @return la cantidad de copias iniciales.
     */
    public int obtenerCopiasIniciales() {
        // TODO: Completar.
        return 0;
    }
}
