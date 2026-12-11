package org.ayed.persistencia;

/**
 * Indica que un archivo de partida guardada no existe o no puede leerse.
 */
public class ArchivoNoExistenteException extends RuntimeException {
    public ArchivoNoExistenteException() {
        super();
    }

    public ArchivoNoExistenteException(String message) {
        super(message);
    }
}
