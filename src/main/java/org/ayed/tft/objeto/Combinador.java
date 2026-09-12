package org.ayed.tft.objeto;

/**
 * Combinaciones de componentes conocidas.
 * <p>
 * Cada combinación asocia un par de componentes con el objeto que producen. El
 * par no está ordenado: combinar A con B y combinar B con A dan el mismo
 * resultado.
 */
public class Combinador {
    /**
     * Constructor de Combinador.
     * <p>
     * Crea un combinador sin ninguna combinación conocida.
     */
    public Combinador() {
        // TODO: Completar.
    }

    /**
     * Agrega una combinación.
     * <p>
     * Si ya existe una combinación para ese par de componentes, se reemplaza.
     *
     * @param primero          Primer componente de la combinación.
     *                         No puede ser nulo.
     * @param segundo          Segundo componente de la combinación.
     *                         No puede ser nulo.
     * @param nombreResultante Nombre del objeto que produce la combinación.
     *                         No puede ser nulo ni vacío.
     * @throws IllegalArgumentException si algún componente es nulo, o el nombre es nulo o vacío.
     */
    public void agregar(Componente primero, Componente segundo, String nombreResultante) {
        // TODO: Completar.
    }

    /**
     * Combina dos componentes en el objeto que les corresponde.
     *
     * @param primero Primer componente a combinar.
     *                No puede ser nulo.
     * @param segundo Segundo componente a combinar.
     *                No puede ser nulo.
     * @return el objeto que producen.
     * @throws IllegalArgumentException         si algún componente es nulo.
     * @throws CombinacionNoEncontradaException si no hay una combinación para ese par
     *                                          de componentes.
     */
    public Objeto combinar(Componente primero, Componente segundo) {
        // TODO: Completar.
        return null;
    }
}
