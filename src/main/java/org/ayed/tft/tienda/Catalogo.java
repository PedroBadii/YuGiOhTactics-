package org.ayed.tft.tienda;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rareza;

/**
 * Catálogo de campeones disponibles en la partida.
 * <p>
 * Guarda una única definición por campeón, identificada por su nombre.
 */
public class Catalogo {
    /**
     * Constructor de Catalogo.
     * <p>
     * Crea un catálogo vacío.
     */
    public Catalogo() {
        // TODO: Completar.
    }

    /**
     * Agrega un campeón al catálogo.
     * <p>
     * Si ya existe un campeón con ese nombre, se reemplaza su definición.
     *
     * @param campeon Campeón a agregar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    public void agregar(Campeon campeon) {
        // TODO: Completar.
    }

    /**
     * Obtiene la definición de un campeón por su nombre.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return el campeón con ese nombre.
     * @throws IllegalArgumentException      si el nombre es nulo.
     * @throws CampeonNoEncontradoException  si no hay un campeón con ese nombre.
     */
    public Campeon obtener(String nombre) {
        // TODO: Completar.
        return null;
    }

    /**
     * Obtiene la cantidad de campeones del catálogo.
     *
     * @return la cantidad de campeones distintos.
     */
    public int obtenerCantidad() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene la cantidad de campeones del catálogo que tienen una rareza dada.
     *
     * @param rareza Rareza a consultar.
     *               No puede ser nula.
     * @return la cantidad de campeones de esa rareza.
     * @throws IllegalArgumentException si la rareza es nula.
     */
    public int obtenerCantidad(Rareza rareza) {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene un campeón de una rareza dada por su posición dentro de esa rareza.
     *
     * @param rareza Rareza a consultar.
     *               No puede ser nula.
     * @param indice Posición dentro de esa rareza.
     *               Debe estar entre 0 y obtenerCantidad(rareza) - 1.
     * @return el campeón en esa posición.
     * @throws IllegalArgumentException  si la rareza es nula.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtener(Rareza rareza, int indice) {
        // TODO: Completar.
        return null;
    }
}
