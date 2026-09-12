package org.ayed.tft.ejercito;

public class ArchivoNoExistenteException extends RuntimeException {
    public ArchivoNoExistenteException() {
        super();
    }

    public ArchivoNoExistenteException(String message) {
        super(message);
    }
}
