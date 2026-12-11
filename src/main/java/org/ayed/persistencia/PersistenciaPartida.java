package org.ayed.persistencia;

import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.partida.EstadoPartida;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.tienda.Catalogo;

/**
 * Guarda y recupera partidas completas desde archivos de texto.
 */
public final class PersistenciaPartida {
    private PersistenciaPartida() {
    }

    /**
     * Guarda una partida durante la fase de preparación.
     *
     * @param partida Partida que se va a guardar. No puede ser nula.
     * @param ruta    Ruta del archivo a escribir.
     * @throws IllegalArgumentException   si la partida es nula o la ruta es inválida.
     * @throws IllegalStateException      si la partida está en combate o ya terminó.
     * @throws ArchivoNoGuardadoException si no se puede escribir el archivo.
     */
    public static void guardar(Partida partida, String ruta) {
        if (partida == null) {
            throw new IllegalArgumentException();
        }
        if (partida.obtenerEstado() != EstadoPartida.PREPARACION) {
            throw new IllegalStateException("Solo se puede guardar durante la preparación.");
        }
        PersistenciaEjercito.guardar(partida.obtenerEjercitoJugador(), ruta);
    }

    /**
     * Restaura una partida guardada durante la fase de preparación.
     *
     * @param partida Partida que se va a restaurar. No puede ser nula.
     * @param ruta    Ruta del archivo a leer.
     * @throws IllegalArgumentException si la partida es nula, la ruta es inválida o el
     *                                  archivo contiene un nivel inválido.
     * @throws IllegalStateException    si la partida está en combate o ya terminó.
     * @throws ArchivoNoExistenteException si no se encuentra el archivo.
     */
    public static void cargar(Partida partida, String ruta) {
        if (partida == null) {
            throw new IllegalArgumentException();
        }
        if (partida.obtenerEstado() != EstadoPartida.PREPARACION) {
            throw new IllegalStateException("Solo se puede cargar durante la preparación.");
        }
        Catalogo catalogo = partida.obtenerConfiguracion().obtenerCatalogo();
        Ejercito ejercito = PersistenciaEjercito.cargar(
                ruta, catalogo, partida.obtenerRng());
        partida.restaurarEjercito(ejercito);
    }
}
