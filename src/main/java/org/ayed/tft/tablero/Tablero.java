package org.ayed.tft.tablero;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;

/**
 * Tablero de combate.
 * <p>
 * Es una grilla rectangular en la que cada celda aloja a lo sumo un campeón.
 */
public class Tablero {
    /**
     * Constructor de Tablero.
     *
     * @param filas    Cantidad de filas.
     *                 Debe ser mayor a cero.
     * @param columnas Cantidad de columnas.
     *                 Debe ser mayor a cero.
     * @throws IllegalArgumentException si alguna dimensión no es mayor a cero.
     */
    public Tablero(int filas, int columnas) {
        // TODO: Completar.
    }

    /**
     * Coloca un campeón en la celda indicada.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @param campeon Campeón a colocar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException  si el campeón es nulo.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     * @throws EspacioOcupadoException   si la celda ya aloja un campeón.
     */
    public void colocar(int fila, int columna, Campeon campeon) {
        // TODO: Completar.
    }

    /**
     * Obtiene el campeón que ocupa la celda indicada, sin quitarlo.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @return el campeón en esa celda, o null si está vacía.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     */
    public Campeon obtener(int fila, int columna) {
        // TODO: Completar.
        return null;
    }

    /**
     * Quita el campeón que ocupa la celda indicada, dejándola vacía.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @return el campeón que ocupaba esa celda.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     */
    public Campeon quitar(int fila, int columna) {
        // TODO: Completar.
        return null;
    }

    /**
     * Mueve un campeón de una celda a otra.
     * <p>
     * La celda de origen queda vacía y la de destino pasa a alojar al campeón.
     *
     * @param filaOrigen     Fila de origen. Debe estar dentro del tablero y estar ocupada.
     * @param columnaOrigen  Columna de origen. Debe estar dentro del tablero.
     * @param filaDestino    Fila de destino. Debe estar dentro del tablero.
     * @param columnaDestino Columna de destino. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si alguna celda está fuera del tablero o la de
     *                                   origen está vacía.
     * @throws EspacioOcupadoException   si la celda de destino ya aloja un campeón.
     */
    public void mover(int filaOrigen, int columnaOrigen, int filaDestino, int columnaDestino) {
        // TODO: Completar.
    }

    /**
     * Obtiene la cantidad de filas del tablero.
     *
     * @return la cantidad de filas.
     */
    public int obtenerFilas() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene la cantidad de columnas del tablero.
     *
     * @return la cantidad de columnas.
     */
    public int obtenerColumnas() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene la cantidad de campeones que hay sobre el tablero.
     *
     * @return la cantidad de celdas ocupadas.
     */
    public int obtenerCantidad() {
        // TODO: Completar.
        return 0;
    }
}
