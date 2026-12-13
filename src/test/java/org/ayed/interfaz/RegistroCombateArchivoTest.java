package org.ayed.interfaz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.ayed.aplicacion.EventoCombateAplicacion;
import org.ayed.aplicacion.ResultadoCombateAplicacion;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega2")
class RegistroCombateArchivoTest {
    @Test
    void Acumula_combates_y_limpia_el_historial_al_iniciar_otra_partida(
            @TempDir Path carpeta) throws IOException {
        Path ruta = carpeta.resolve("logs").resolve("combate.log");
        RegistroCombateArchivo registro = new RegistroCombateArchivo(ruta);
        List<EventoCombateAplicacion> eventosPrimerCombate = List.of(
                new EventoCombateAplicacion.Ataque(
                        1, "Aliado", "Enemigo", 10, 90, 100, -1, -1),
                new EventoCombateAplicacion.ResultadoCombate(
                        ResultadoCombateAplicacion.GANAN_ALIADOS));

        registro.iniciarPartidaNueva();
        registro.iniciarCombate(1);
        registro.registrarEventos(eventosPrimerCombate);
        registro.iniciarCombate(2);
        registro.registrarEventos(List.of(new EventoCombateAplicacion.HabilidadLanzada(
                1, "Enemigo", "DANIO_DIRECTO", "Aliado", -1, -1)));

        String contenido = Files.readString(ruta);
        assertTrue(contenido.contains("=== Combate 1 ==="));
        assertTrue(contenido.contains(
                "Ciclo 1: Aliado ataca a Enemigo e inflige 10 de daño (PV 90/100)."));
        assertTrue(contenido.contains("=== Combate 2 ==="));
        assertTrue(contenido.contains("Ciclo 1: Enemigo lanza Daño directo contra Aliado."));

        registro.iniciarPartidaNueva();
        assertEquals("", Files.readString(ruta));
    }
}
