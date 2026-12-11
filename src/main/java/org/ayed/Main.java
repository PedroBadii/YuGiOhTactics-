package org.ayed;

import java.io.IOException;
import java.nio.file.Path;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.interfaz.BienvenidaConsola;
import org.ayed.interfaz.MenuConsola;
import org.ayed.persistencia.RepositorioPartidasArchivo;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.rng.RNGConSemilla;

public class Main {
    private static final int CICLOS_MAXIMOS_COMBATE = 10_000;

    public static void main(String[] args) throws IOException {
        Partida partida = Partida.cargarDesdeArchivos(
                new RNGConSemilla(System.nanoTime()), CICLOS_MAXIMOS_COMBATE);
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("partidas", "partida.save")));
        BienvenidaConsola.mostrar(servicio);
        new MenuConsola(servicio).ejecutar();
    }
}
