package org.ayed.interfaz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.habilidad.TipoHabilidad;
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
        Campeon aliado = campeon("Aliado");
        Campeon enemigo = campeon("Enemigo");
        VectorDinamico<EventoCombate> eventosPrimerCombate = new VectorDinamico<>();
        eventosPrimerCombate.agregar(
                new EventoCombate.Ataque(1, aliado, enemigo, 10, 90, 100));
        eventosPrimerCombate.agregar(
                new EventoCombate.ResultadoCombate(Resultado.GANAN_ALIADOS));

        registro.iniciarPartidaNueva();
        registro.iniciarCombate(1);
        registro.registrarEventos(eventosPrimerCombate);
        registro.iniciarCombate(2);
        VectorDinamico<EventoCombate> eventosSegundoCombate = new VectorDinamico<>();
        eventosSegundoCombate.agregar(new EventoCombate.HabilidadLanzada(
                1, enemigo, TipoHabilidad.DANIO_DIRECTO, aliado));
        registro.registrarEventos(eventosSegundoCombate);

        String contenido = Files.readString(ruta);
        assertTrue(contenido.contains("=== Combate 1 ==="));
        assertTrue(contenido.contains(
                "Ciclo 1: Aliado ataca a Enemigo e inflige 10 de daño (PV 90/100)."));
        assertTrue(contenido.contains("=== Combate 2 ==="));
        assertTrue(contenido.contains("Ciclo 1: Enemigo lanza Daño directo contra Aliado."));

        registro.iniciarPartidaNueva();
        assertEquals("", Files.readString(ruta));
    }

    private Campeon campeon(String nombre) {
        return new Campeon(
                nombre,
                Rareza.COMUN,
                new Estadisticas(100, 10, 1, 1, 50, 0));
    }
}
