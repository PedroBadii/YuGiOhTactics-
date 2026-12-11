package org.ayed.interfaz;

import java.io.PrintStream;
import org.ayed.tft.partida.Partida;

/**
 * Presenta el saludo inicial del juego en la consola.
 */
public final class BienvenidaConsola {
    private BienvenidaConsola() {
    }

    /**
     * Muestra el saludo inicial con los datos de la partida.
     *
     * @param partida Partida que se va a jugar. No puede ser nula.
     */
    public static void mostrar(Partida partida) {
        mostrar(partida, System.out);
    }

    /**
     * Muestra el saludo inicial usando el flujo indicado.
     *
     * @param partida Partida que se va a jugar. No puede ser nula.
     * @param salida Flujo de salida. No puede ser nulo.
     */
    public static void mostrar(Partida partida, PrintStream salida) {
        if (partida == null || salida == null) {
            throw new IllegalArgumentException();
        }
        salida.println("========================================");
        salida.println("     Bienvenido a Yu-Gi-Oh! Tactics!");
        salida.println("========================================");
        salida.println("Nivel: " + partida.obtenerNivelActual());
        salida.println("Oro inicial: " + partida.obtenerEjercitoJugador().obtenerOro());
    }
}
