package org.ayed.tft.tablero;

import org.ayed.tft.PosicionInvalidaException;

/**
 * Posición inmutable dentro de una grilla.
 * <p>
 * La posición se identifica por su fila y su columna. La validez respecto de
 * los límites de un tablero se verifica en {@link Tablero}.
 */
public final class Posicion {
    private final int fila;
    private final int columna;
    private final static int MULTIPLICADOR_HASH = 31;

    /**
     * Crea una posición de grilla.
     *
     * @param fila    Fila de la posición. No puede ser negativa.
     * @param columna Columna de la posición. No puede ser negativa.
     * @throws PosicionInvalidaException si alguna coordenada es negativa.
     */
    public Posicion(int fila, int columna) {
        if (fila < 0 || columna < 0) {
            throw new PosicionInvalidaException();
        }
        this.fila = fila;
        this.columna = columna;
    }

    /**
     * Obtiene la fila de la posición.
     *
     * @return la fila.
     */
    public int obtenerFila() {
        return fila;
    }

    /**
     * Obtiene la columna de la posición.
     *
     * @return la columna.
     */
    public int obtenerColumna() {
        return columna;
    }

    /**
     * Compara esta posición con otra.
     *
     * @param otro Objeto a comparar.
     * @return true si ambas posiciones tienen la misma fila y columna.
     */
    @Override
    public boolean equals(Object otro) {
        boolean iguales = false;
        if (this == otro) {
            iguales = true;
        } else if (otro instanceof Posicion otraPosicion) {
            iguales = fila == otraPosicion.fila && columna == otraPosicion.columna;
        }
        return iguales;
    }

    /**
     * Calcula el código hash de esta posición.
     *
     * @return el código hash.
     */
    @Override
    public int hashCode() {
        return MULTIPLICADOR_HASH * fila + columna;
    }
}
