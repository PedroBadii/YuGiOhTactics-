package org.ayed.interfaz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.ayed.tda.vector.VectorDinamico;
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
        VectorDinamico<String> eventosPrimerCombate = new VectorDinamico<>();
        eventosPrimerCombate.agregar("Aliado ataca a Enemigo.");
        eventosPrimerCombate.agregar("Fin del combate: ganan los aliados.");

        registro.iniciarPartidaNueva();
        registro.iniciarCombate(1);
        registro.registrarEventos(eventosPrimerCombate);
        registro.iniciarCombate(2);
        VectorDinamico<String> eventosSegundoCombate = new VectorDinamico<>();
        eventosSegundoCombate.agregar("Enemigo lanza Daño directo.");
        registro.registrarEventos(eventosSegundoCombate);

        String contenido = Files.readString(ruta);
        assertTrue(contenido.contains("=== Combate 1 ==="));
        assertTrue(contenido.contains("Aliado ataca a Enemigo."));
        assertTrue(contenido.contains("=== Combate 2 ==="));
        assertTrue(contenido.contains("Enemigo lanza Daño directo."));

        registro.iniciarPartidaNueva();
        assertEquals("", Files.readString(ruta));
    }
}
