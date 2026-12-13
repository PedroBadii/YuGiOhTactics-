package org.ayed.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.ayed.aplicacion.CodigoErrorAplicacion;
import org.ayed.aplicacion.FalloAplicacion;
import org.ayed.aplicacion.RepositorioPartidas;
import org.ayed.tft.partida.Partida;

/**
 * Adaptador de archivos para el repositorio de partidas.
 */
public final class RepositorioPartidasArchivo implements RepositorioPartidas {
    private final Path ruta;

    public RepositorioPartidasArchivo(Path ruta) {
        if (ruta == null) {
            throw new IllegalArgumentException();
        }
        this.ruta = ruta;
    }

    @Override
    public boolean existePartidaGuardada() {
        boolean existe = Files.exists(this.ruta);
        return existe;
    }

    @Override
    public void guardar(Partida partida) {
        Path directorio = this.ruta.getParent();
        try {
            if (directorio != null) {
                Files.createDirectories(directorio);
            }
            PersistenciaPartida.guardar(partida, this.ruta.toString());
        } catch (IOException excepcion) {
            throw new FalloAplicacion(
                    CodigoErrorAplicacion.ARCHIVO_NO_GUARDADO, excepcion);
        } catch (ArchivoNoGuardadoException excepcion) {
            throw new FalloAplicacion(
                    CodigoErrorAplicacion.ARCHIVO_NO_GUARDADO, excepcion);
        }
    }

    @Override
    public void cargar(Partida partida) {
        try {
            PersistenciaPartida.cargar(partida, this.ruta.toString());
        } catch (ArchivoNoExistenteException excepcion) {
            throw new FalloAplicacion(
                    CodigoErrorAplicacion.ARCHIVO_NO_EXISTE, excepcion);
        }
    }
}
