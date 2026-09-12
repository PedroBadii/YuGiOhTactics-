package org.ayed.tft.tablero;

public class EspacioOcupadoException extends RuntimeException {
    public EspacioOcupadoException() {
        super();
    }

    public EspacioOcupadoException(String message) {
        super(message);
    }
}
