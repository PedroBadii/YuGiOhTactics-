package org.ayed.tft.tablero;

import org.ayed.tda.matriz.Matriz;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;

/**
 * Tablero de combate.
 * <p>
 * Es una grilla rectangular en la que cada celda aloja a lo sumo un campeón.
 */
public class Tablero {
    private final int filas;
    private final int columnas;
    private final Matriz<Campeon> tablero;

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
        if (filas < 0 || columnas < 0) {
            throw new IllegalArgumentException();
        } else {
            this.filas = filas;
            this.columnas = columnas;
            this.tablero = new Matriz<Campeon>(this.filas, this.columnas);
        }
    }

    /**
     * Evalúa si la posición indicada pertenece al tablero.
     *
     * @param fila    Fila de la posición.
     * @param columna Columna de la posición.
     * @return true si la posición está dentro del tablero.
     */
    public boolean esPosicionValida(int fila, int columna) {
        boolean esValida = true;
        if (fila < 0 || columna < 0 || fila >= this.filas || columna >= this.columnas) {
            esValida = false;
        }
        return esValida;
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

        if (campeon == null) {
            throw new IllegalArgumentException();
        }

        if (!this.esPosicionValida(fila, columna)) {
            throw new PosicionInvalidaException();
        }

        if (this.tablero.elemento(fila, columna) != null) {
            throw new EspacioOcupadoException();
        }

        this.tablero.asignar(fila, columna, campeon);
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
        if (!this.esPosicionValida(fila, columna)) {
            throw new PosicionInvalidaException();
        }
        return this.tablero.elemento(fila, columna);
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
        if (!this.esPosicionValida(fila, columna) || this.tablero.elemento(fila, columna) == null) {
            throw new PosicionInvalidaException();
        }
        Campeon campeonRemovido = this.tablero.elemento(fila, columna);
        this.tablero.asignar(fila, columna, null);
        return campeonRemovido;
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
        if (!esPosicionValida(filaOrigen, columnaOrigen) ||
                !esPosicionValida(filaDestino, columnaDestino) ||
                this.tablero.elemento(filaOrigen, columnaOrigen) == null) {
            throw new PosicionInvalidaException();
        }

        if (this.tablero.elemento(filaDestino, columnaDestino) != null) {
            throw new EspacioOcupadoException();
        }

        this.tablero.asignar(filaDestino, columnaDestino, this.tablero.elemento(filaOrigen, columnaOrigen));
        this.tablero.asignar(filaOrigen, columnaOrigen, null);
    }

    /**
     * Obtiene la cantidad de filas del tablero.
     *
     * @return la cantidad de filas.
     */
    public int obtenerFilas() {
        return this.filas;
    }

    /**
     * Obtiene la cantidad de columnas del tablero.
     *
     * @return la cantidad de columnas.
     */
    public int obtenerColumnas() {
        return this.columnas;
    }

    /**
     * Obtiene la cantidad de campeones que hay sobre el tablero.
     *
     * @return la cantidad de celdas ocupadas.
     */
    public int obtenerCantidad() {
        int totalCampeones = 0;
        for (int i=0; i < this.filas; i++ ) {
            for (int j=0; j < this.columnas; j++) {
                if (!(this.tablero.elemento(i, j) == null)) {
                    totalCampeones++;
                }
            }
        }
        return totalCampeones;
    }
}
