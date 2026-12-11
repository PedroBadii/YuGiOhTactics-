package org.ayed.interfaz;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.combate.evento.EventoCombate;

/**
 * Guarda el historial completo de los combates en un archivo de texto.
 */
final class RegistroCombateArchivo {
    private final Path ruta;

    RegistroCombateArchivo() {
        this(Path.of("logs", "combate.log"));
    }

    RegistroCombateArchivo(Path ruta) {
        if (ruta == null) {
            throw new IllegalArgumentException();
        }
        this.ruta = ruta;
    }

    Path obtenerRuta() {
        return this.ruta;
    }

    void iniciarPartidaNueva() throws IOException {
        crearDirectorio();
        Files.writeString(
                this.ruta,
                "",
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
    }

    void iniciarCombate(int numero) throws IOException {
        if (numero < 1) {
            throw new IllegalArgumentException();
        }
        agregarTexto("=== Combate " + numero + " ===" + System.lineSeparator());
    }

    void registrarEventos(VectorDinamico<EventoCombate> eventos) throws IOException {
        if (eventos == null) {
            throw new IllegalArgumentException();
        }
        StringBuilder contenido = new StringBuilder();
        for (int i = 0; i < eventos.tamanio(); i++) {
            contenido.append(FormateadorEventos.formatear(eventos.obtener(i)))
                    .append(System.lineSeparator());
        }
        if (contenido.length() > 0) {
            agregarTexto(contenido.toString());
        }
    }

    private void agregarTexto(String texto) throws IOException {
        crearDirectorio();
        Files.writeString(
                this.ruta,
                texto,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
    }

    private void crearDirectorio() throws IOException {
        Path directorio = this.ruta.getParent();
        if (directorio != null) {
            Files.createDirectories(directorio);
        }
    }
}
