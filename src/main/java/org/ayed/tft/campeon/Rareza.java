package org.ayed.tft.campeon;

/**
 * Rareza de un campeón.
 * <p>
 * Determina cuánto cuesta comprarlo en la tienda, cuánto se recupera al venderlo,
 * y cuántas copias suyas existen en la reserva de la tienda: cuanto más rara,
 * menos copias hay.
 */
public enum Rareza {
    /**
     * anotación personal: enum es una clase especial
     * Esto es lo que hace el renglón "COMUN":
     * public static final Rareza COMUN = new Rareza()
     */
    //le agrego los datos de coste y cantidad de copias
    COMUN(1,30),
    POCO_COMUN(2,25),
    RARA(3,18),
    EPICA(4,12),
    LEGENDARIA(5,9);
    //todas estas instancias de la clase suceden cuando se compila este archivo

    //-------CÓDIGO AGREGADO------//
    //declaro donde debe guardar esos numeros
    private final int costo;
    private final int cantidadCopias;

    //creo el constructor para que lo anterior funcione
    Rareza(int costo, int cantidadCopias){
        this.costo = costo;
        this.cantidadCopias = cantidadCopias;
    }
    //---------------------------//

    /**
     * Obtiene el costo en oro de un campeón de esta rareza.
     *
     * @return el costo en oro.
     */
    public int obtenerCosto() {
        return this.costo;
    }

    /**
     * Obtiene cuántas copias de cada campeón de esta rareza tiene la reserva de la
     * tienda al comenzar la partida.
     *
     * @return la cantidad de copias iniciales.
     */
    public int obtenerCopiasIniciales() {
        return this.cantidadCopias;
    }
}
