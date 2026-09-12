package org.ayed.tft.tienda;

public class CampeonNoEncontradoException extends RuntimeException {
    public CampeonNoEncontradoException() {
        super();
    }

    public CampeonNoEncontradoException(String message) {
        super(message);
    }
}
