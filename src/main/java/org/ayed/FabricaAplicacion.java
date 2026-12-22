package org.ayed;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.persistencia.RepositorioPartidasArchivo;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.rng.RNGConSemilla;

public final class FabricaAplicacion {
    private static final int CICLOS_MAXIMOS_COMBATE = 10_000;

    private FabricaAplicacion() {
    }

    public static ServicioPartida crearServicioPartida() {
        Partida partida;
        try {
            partida = Partida.cargarDesdeArchivos(
                    new RNGConSemilla(System.nanoTime()), CICLOS_MAXIMOS_COMBATE);
        } catch (IOException excepcion) {
            throw new UncheckedIOException(
                    "No se pudo cargar la configuración del juego.", excepcion);
        }
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("partidas", "partida.save")));
        return servicio;
    }
}
