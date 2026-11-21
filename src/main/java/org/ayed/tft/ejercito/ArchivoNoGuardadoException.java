package org.ayed.tft.ejercito;

public class ArchivoNoGuardadoException extends RuntimeException {
    public ArchivoNoGuardadoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
