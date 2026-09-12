package org.ayed.tft.ejercito;

public class BancoLlenoException extends RuntimeException {
    public BancoLlenoException() {
        super();
    }

    public BancoLlenoException(String message) {
        super(message);
    }
}
