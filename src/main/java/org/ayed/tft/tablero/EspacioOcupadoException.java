package org.ayed.tft.tablero;

/**
 * Excepción que indica que una celda del tablero ya está ocupada.
 */
public class EspacioOcupadoException extends RuntimeException {
    /**
     * Constructor de EspacioOcupadoException.
     */
    public EspacioOcupadoException() {
        super();
    }

    /**
     * Constructor de EspacioOcupadoException con un mensaje.
     *
     * @param message Mensaje de la excepción.
     */
    public EspacioOcupadoException(String message) {
        super(message);
    }
}
