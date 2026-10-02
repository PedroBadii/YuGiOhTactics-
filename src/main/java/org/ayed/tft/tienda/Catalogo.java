package org.ayed.tft.tienda;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tda.vector.VectorDinamico;

/**
 * Catálogo de campeones disponibles en la partida.
 * <p>
 * Guarda una única definición por campeón, identificada por su nombre.
 */

//ESTE CATALOGO ES SOLO ESO, UN CATÁLOGO DEL TOTAL DE CAMPEONES EXISTENTES
// NO ES LA POOL DE CAMPEONES

public class Catalogo {
    /**
     * Constructor de Catalogo.
     * <p>
     * Crea un catálogo vacío.
     */

    private VectorDinamico<Campeon> catalogo;
    public Catalogo() {
        catalogo = new VectorDinamico<>();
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
        if (campeon == null) {
            throw new IllegalArgumentException();
        }

        int i = 0;
        boolean seAgrego = false;
        while (i < catalogo.tamanio() && !seAgrego) {
            if (catalogo.obtener(i).obtenerNombre().equals(campeon.obtenerNombre())) {
                catalogo.eliminar(i);
                catalogo.agregar(campeon, i);
                seAgrego = true;
            }
            i++;
        }
        if (!seAgrego) {
            catalogo.agregar(campeon);
        }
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
        if (nombre == null) {
            throw new IllegalArgumentException();
        }
        for (int i = 0; i < catalogo.tamanio(); i++){
            if (catalogo.obtener(i).obtenerNombre().equals(nombre)) {
                return catalogo.obtener(i);
            }
        }
        throw new CampeonNoEncontradoException(); //acá solo se llega si no se encontró al campeón
    }

    public Campeon obtenerPorIndice(int indice) {
        return catalogo.obtener(indice);
    }

    /**
     * Obtiene la cantidad de campeones del catálogo.
     *
     * @return la cantidad de campeones distintos.
     */
    public int obtenerCantidad() {
        return catalogo.tamanio();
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
        int cantPorRareza = 0;

        if (rareza == null) {
            throw new IllegalArgumentException();
        }

        for (int i = 0; i < catalogo.tamanio(); i++){
            if (catalogo.obtener(i).obtenerRareza() == rareza) {
                cantPorRareza++;
            }
        }
        return cantPorRareza;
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

        int contadorRareza = 0;
        Campeon campeonSorteado = null;

        if (rareza == null) {
            throw new IllegalArgumentException();
        }
        if (indice < 0 || indice > this.obtenerCantidad(rareza) - 1) {
            throw new PosicionInvalidaException();
        }

        int i = 0;
        while (i < catalogo.tamanio()) {
            if (catalogo.obtener(i).obtenerRareza() == rareza) {
                if (contadorRareza == indice) {
                    campeonSorteado = catalogo.obtener(i);
                }
                contadorRareza++;
            }
            i++;
        }
        return campeonSorteado; //nunca debería quedar en null
    }
}
