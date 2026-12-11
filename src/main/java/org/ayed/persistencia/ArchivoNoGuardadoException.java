package org.ayed.persistencia;

/**
 * Indica que un archivo de partida guardada no pudo escribirse.
 */
public class ArchivoNoGuardadoException extends RuntimeException {
    public ArchivoNoGuardadoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
