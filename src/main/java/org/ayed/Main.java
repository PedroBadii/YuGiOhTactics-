package org.ayed;

import java.io.IOException;
import org.ayed.interfaz.MenuConsola;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.rng.RNGConSemilla;

public class Main {
    private static final int CICLOS_MAXIMOS_COMBATE = 10_000;

    public static void main(String[] args) throws IOException {
        Partida partida = Partida.cargarDesdeArchivos(
                new RNGConSemilla(System.nanoTime()), CICLOS_MAXIMOS_COMBATE);
        mostrarBienvenida(partida);
        new MenuConsola(partida).ejecutar();
    }

    private static void mostrarBienvenida(Partida partida) {
        System.out.println("========================================");
        System.out.println("     Bienvenido a Yu-Gi-Oh! Tactics!");
        System.out.println("========================================");
        System.out.println("Nivel: " + partida.obtenerNivelActual());
        System.out.println("Oro inicial: " + partida.obtenerEjercitoJugador().obtenerOro());
    }
}
