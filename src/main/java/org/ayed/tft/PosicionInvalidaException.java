package org.ayed.tft;

public class PosicionInvalidaException extends RuntimeException {
    public PosicionInvalidaException() {
        super();
    }

    public PosicionInvalidaException(String message) {
        super(message);
    }
}
