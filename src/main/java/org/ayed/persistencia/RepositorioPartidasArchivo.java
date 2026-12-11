package org.ayed.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
        } catch (IOException excepcion) {
            throw new ArchivoNoGuardadoException(
                    "No se pudo crear el directorio de guardado.", excepcion);
        }
        PersistenciaPartida.guardar(partida, this.ruta.toString());
    }

    @Override
    public void cargar(Partida partida) {
        PersistenciaPartida.cargar(partida, this.ruta.toString());
    }
}
