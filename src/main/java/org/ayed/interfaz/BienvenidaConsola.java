package org.ayed.interfaz;

import java.io.PrintStream;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.aplicacion.VistaPartida;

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
    public static void mostrar(ServicioPartida servicio) {
        mostrar(servicio, System.out);
    }

    /**
     * Muestra el saludo inicial usando el flujo indicado.
     *
     * @param servicio Casos de uso de la partida. No puede ser nulo.
     * @param salida Flujo de salida. No puede ser nulo.
     */
    public static void mostrar(ServicioPartida servicio, PrintStream salida) {
        if (servicio == null || salida == null) {
            throw new IllegalArgumentException();
        }
        VistaPartida vista = servicio.obtenerVistaPartida();
        salida.println("========================================");
        salida.println("     Bienvenido a Yu-Gi-Oh! Tactics!");
        salida.println("========================================");
        salida.println("Nivel: " + vista.obtenerNivelActual());
        salida.println("Oro inicial: " + vista.obtenerOro());
    }
}
