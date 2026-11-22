package org.ayed.interfaz;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.Estadistica;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.rng.RNGConSemilla;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega2")
class MenuConsolaTest {
    @Test
    void Permite_elegir_los_componentes_iniciales_y_salir_de_la_preparacion(
            @TempDir Path carpeta)
            throws IOException {
        Partida partida = new Partida(
                new CargadorConfiguracion("config-prueba").cargar(),
                new RNGConSemilla(1),
                100);
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(salidaCapturada);
        MenuConsola menu = new MenuConsola(
                partida, new Scanner("1\n1\n2\n1\n1\n4\n1\n4\n0\n6\n1\n2\n7\n1\n4\n0\n0\n"),
                salida, new RegistroCombateArchivo(carpeta.resolve("combate.log")));

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains("Agregaste Espadon."));
        assertTrue(salidaCapturada.toString().contains("Agregaste Cinto."));
        assertTrue(salidaCapturada.toString().contains("Campeón desplegado."));
        assertTrue(salidaCapturada.toString().contains("Componentes combinados."),
                salidaCapturada.toString());
        assertTrue(salidaCapturada.toString().contains("Objeto equipado."),
                salidaCapturada.toString());
        assertEquals("Filo", partida.obtenerEjercitoJugador()
                .obtenerDelTablero(4, 0).obtenerObjeto(0).obtenerNombre());
        assertEquals(0, partida.obtenerEjercitoJugador().obtenerCantidadObjetos());
        assertTrue(salidaCapturada.toString().contains("Saliste de la partida."));
    }

    @Test
    void El_menu_permite_guardar_y_recargar_la_partida(@TempDir Path carpeta)
            throws IOException {
        Partida partida = new Partida(
                new CargadorConfiguracion("config-prueba").cargar(),
                new RNGConSemilla(1),
                100);
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(salidaCapturada);
        Path rutaPartida = carpeta.resolve("partidas").resolve("partida.save");
        Path rutaRegistro = carpeta.resolve("combate.log");
        Files.writeString(rutaRegistro, "registro anterior");
        MenuConsola menu = new MenuConsola(
                partida,
                new Scanner("1\n1\n2\n10\n11\n0\n"),
                salida,
                new RegistroCombateArchivo(rutaRegistro),
                0,
                rutaPartida);

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains("Partida guardada en"));
        assertTrue(salidaCapturada.toString().contains("Partida cargada desde"));
        assertTrue(Files.isDirectory(rutaPartida.getParent()));
        assertTrue(Files.exists(rutaPartida));
        assertEquals(2, partida.obtenerEjercitoJugador().obtenerCantidadObjetos());
        assertEquals("", Files.readString(rutaRegistro));
    }

    @Test
    void El_menu_guarda_los_eventos_del_combate_y_los_muestra_en_pantalla(
            @TempDir Path carpeta) throws IOException {
        Partida partida = new Partida(
                new CargadorConfiguracion("config-prueba").cargar(),
                new RNGConSemilla(1),
                100);
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        Path rutaRegistro = carpeta.resolve("combate.log");
        MenuConsola menu = new MenuConsola(
                partida,
                new Scanner("1\n1\n2\n1\n1\n4\n1\n4\n0\n8\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(rutaRegistro),
                0);

        menu.ejecutar();

        String registro = Files.readString(rutaRegistro);
        String pantalla = salidaCapturada.toString();
        assertTrue(registro.contains("=== Combate 1 ==="));
        assertTrue(registro.contains("ataca a"));
        assertTrue(registro.contains("Fin del combate:"));
        assertTrue(pantalla.contains("ataca a"));
        assertTrue(
                pantalla.indexOf("COMBATE | NIVEL")
                        != pantalla.lastIndexOf("COMBATE | NIVEL"),
                "La pantalla debe redibujarse durante el combate.");
    }

    @Test
    void Permite_cargar_una_partida_al_iniciar_sin_elegir_componentes_iniciales(
            @TempDir Path carpeta) throws IOException {
        Partida partida = new Partida(
                new CargadorConfiguracion("config-prueba").cargar(),
                new RNGConSemilla(1),
                100);
        partida.obtenerEjercitoJugador().agregarObjeto(
                new Componente("Capa", Estadistica.VIDA, 20));
        Path rutaPartida = carpeta.resolve("partidas").resolve("partida.save");
        Files.createDirectories(rutaPartida.getParent());
        partida.guardar(rutaPartida.toString());
        Path rutaRegistro = carpeta.resolve("combate.log");
        Files.writeString(rutaRegistro, "historial existente");
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        MenuConsola menu = new MenuConsola(
                partida, new Scanner("2\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(rutaRegistro),
                0,
                rutaPartida);

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains("Partida cargada desde"));
        assertEquals(1, partida.obtenerEjercitoJugador().obtenerCantidadObjetos());
        assertEquals("Capa", partida.obtenerEjercitoJugador().obtenerObjeto(0).obtenerNombre());
        assertEquals("historial existente", Files.readString(rutaRegistro));
    }

    @Test
    void Informa_si_se_intenta_cargar_antes_de_guardar(@TempDir Path carpeta) throws IOException {
        Partida partida = new Partida(
                new CargadorConfiguracion("config-prueba").cargar(),
                new RNGConSemilla(1),
                100);
        Path rutaPartida = carpeta.resolve("partidas").resolve("partida.save");
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        MenuConsola menu = new MenuConsola(
                partida,
                new Scanner("2\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(carpeta.resolve("combate.log")),
                0,
                rutaPartida);

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains("No hay una partida guardada"));
        assertFalse(Files.exists(rutaPartida));
    }
}
