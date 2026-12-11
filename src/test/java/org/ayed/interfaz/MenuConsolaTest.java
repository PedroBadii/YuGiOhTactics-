package org.ayed.interfaz;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.persistencia.PersistenciaPartida;
import org.ayed.persistencia.RepositorioPartidasArchivo;
import org.ayed.tft.campeon.Campeon;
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
    void La_preparacion_muestra_el_tablero_y_el_banco_en_columnas(@TempDir Path carpeta)
            throws IOException {
        Partida partida = new Partida(
                new CargadorConfiguracion("config-prueba").cargar(),
                new RNGConSemilla(1),
                100);
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        MenuConsola menu = new MenuConsola(
                crearServicio(partida, carpeta.resolve("partida.save")),
                new Scanner("1\n1\n2\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(carpeta.resolve("combate.log")),
                0);

        menu.ejecutar();

        Campeon oferta = partida.obtenerEjercitoJugador().obtenerOferta(0);
        String tipo = oferta.obtenerTipo() == null
                ? "sin tipo"
                : oferta.obtenerTipo().obtenerNombre();
        String estrellaGuardiana = oferta.obtenerEstrellaGuardiana() == null
                ? "sin estrella guardiana"
                : oferta.obtenerEstrellaGuardiana().obtenerNombre();
        assertTrue(salidaCapturada.toString().contains(
                oferta.obtenerNombre() + " [estrella guardiana: " + estrellaGuardiana
                        + ", tipo: " + tipo + ", " + oferta.obtenerRareza() + ", "
                        + oferta.obtenerRareza().obtenerCosto() + " oro]"));

        boolean titulosEnColumnas = false;
        boolean separadorAntesDePreparacion = false;
        boolean espacioEntrePaneles = false;
        boolean inventarioJuntoATienda = false;
        boolean ultimaFilaVisible = false;
        String[] lineas = salidaCapturada.toString().split("\\R");
        for (int i = 0; i < lineas.length; i++) {
            String linea = lineas[i];
            if (linea.startsWith("Tablero aliado:") && linea.contains("Banco:")) {
                titulosEnColumnas = true;
            }
            if (linea.contains("=== PREPARACIÓN")
                    && i > 0
                    && lineas[i - 1].equals("------------------------------------------------------------")) {
                separadorAntesDePreparacion = true;
            }
            if (linea.contains("Posición / campeón")
                    && linea.indexOf("Posición / campeón") == 59) {
                espacioEntrePaneles = true;
            }
            if (linea.startsWith("Tienda:") && linea.contains("Inventario:")) {
                inventarioJuntoATienda = true;
            }
            if (linea.startsWith(" 7 ") && linea.contains("8. (vacío)")) {
                ultimaFilaVisible = true;
            }
        }
        assertTrue(titulosEnColumnas);
        assertTrue(separadorAntesDePreparacion);
        assertTrue(espacioEntrePaneles);
        assertTrue(inventarioJuntoATienda);
        assertTrue(ultimaFilaVisible);
    }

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
                crearServicio(partida, carpeta.resolve("partida.save")),
                new Scanner("1\n1\n2\n1\n1\n4\n1\n4\n0\n6\n1\n2\n7\n1\n4\n0\n0\n"),
                salida, new RegistroCombateArchivo(carpeta.resolve("combate.log")));

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains("Agregaste Espadon."));
        assertTrue(salidaCapturada.toString().contains("Agregaste Cinto."));
        assertTrue(salidaCapturada.toString().contains("Elegí el componente inicial 2:"));
        assertTrue(salidaCapturada.toString().contains("Campeón desplegado."));
        assertTrue(salidaCapturada.toString().contains("Campeones desplegados:"));
        assertTrue(salidaCapturada.toString().contains("Componentes combinados."),
                salidaCapturada.toString());
        assertTrue(salidaCapturada.toString().contains("Objeto equipado."),
                salidaCapturada.toString());
        assertTrue(salidaCapturada.toString().contains("estrella; objetos: Filo)"),
                salidaCapturada.toString());
        boolean fichaConCuatroCaracteres = false;
        for (String linea : salidaCapturada.toString().split("\\R")) {
            if (linea.matches(" 4 \\[[A-Z0-9 ]{4}\\].*")
                    && !linea.substring(4, 8).isBlank()) {
                fichaConCuatroCaracteres = true;
            }
        }
        assertTrue(fichaConCuatroCaracteres, salidaCapturada.toString());
        assertEquals("Filo", partida.obtenerEjercitoJugador()
                .obtenerDelTablero(4, 0).obtenerObjeto(0).obtenerNombre());
        assertEquals(0, partida.obtenerEjercitoJugador().obtenerCantidadObjetos());
        assertTrue(salidaCapturada.toString().contains("Saliste de la partida."));
    }

    @Test
    void El_menu_desequipa_objetos_y_los_devuelve_al_inventario(@TempDir Path carpeta)
            throws IOException {
        Partida partida = new Partida(
                new CargadorConfiguracion("config-prueba").cargar(),
                new RNGConSemilla(1),
                100);
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        MenuConsola menu = new MenuConsola(
                crearServicio(partida, carpeta.resolve("partida.save")),
                new Scanner("1\n1\n2\n1\n1\n4\n1\n4\n0\n6\n1\n2\n7\n1\n4\n0\n8\n4\n0\n1\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(carpeta.resolve("combate.log")),
                0);

        menu.ejecutar();

        Campeon campeon = partida.obtenerEjercitoJugador().obtenerDelTablero(4, 0);
        assertTrue(salidaCapturada.toString().contains("8 Desequipar objeto"));
        assertTrue(salidaCapturada.toString().contains("Objeto devuelto al inventario."));
        assertEquals(0, campeon.obtenerCantidadObjetos());
        assertEquals(1, partida.obtenerEjercitoJugador().obtenerCantidadObjetos());
        assertEquals(
                "Filo",
                partida.obtenerEjercitoJugador().obtenerObjeto(0).obtenerNombre());
    }

    @Test
    void El_menu_muestra_errores_de_aplicacion_sin_exponer_excepciones_del_dominio(
            @TempDir Path carpeta) throws IOException {
        Partida partida = new Partida(
                new CargadorConfiguracion("config-prueba").cargar(),
                new RNGConSemilla(1),
                100);
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        MenuConsola menu = new MenuConsola(
                crearServicio(partida, carpeta.resolve("partida.save")),
                new Scanner("1\n1\n2\n3\n1\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(carpeta.resolve("combate.log")),
                0);

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains(
                "No se pudo vender: La posición seleccionada no es válida."));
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
                crearServicio(partida, rutaPartida),
                new Scanner("1\n1\n2\n11\n12\n0\n"),
                salida,
                new RegistroCombateArchivo(rutaRegistro),
                0);

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains("Partida guardada."));
        assertTrue(salidaCapturada.toString().contains("Partida cargada."));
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
                crearServicio(partida, carpeta.resolve("partida.save")),
                new Scanner("1\n1\n2\n1\n1\n4\n1\n4\n0\n9\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(rutaRegistro),
                0);

        menu.ejecutar();

        String registro = Files.readString(rutaRegistro);
        String pantalla = salidaCapturada.toString();
        assertTrue(registro.contains("=== Combate 1 ==="));
        assertTrue(registro.contains("ataca a"));
        assertFalse(registro.contains("Fin del combate:"));
        assertTrue(registro.contains("¡Victoria!")
                || registro.contains("Derrota.")
                || registro.contains("Empate."));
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
        PersistenciaPartida.guardar(partida, rutaPartida.toString());
        Path rutaRegistro = carpeta.resolve("combate.log");
        Files.writeString(rutaRegistro, "historial existente");
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        MenuConsola menu = new MenuConsola(
                crearServicio(partida, rutaPartida), new Scanner("2\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(rutaRegistro),
                0);

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains("Partida cargada."));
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
                crearServicio(partida, rutaPartida),
                new Scanner("2\n0\n"),
                new PrintStream(salidaCapturada),
                new RegistroCombateArchivo(carpeta.resolve("combate.log")),
                0);

        menu.ejecutar();

        assertTrue(salidaCapturada.toString().contains("No hay una partida guardada"));
        assertFalse(Files.exists(rutaPartida));
    }

    private ServicioPartida crearServicio(Partida partida, Path rutaPartida) {
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(rutaPartida));
        return servicio;
    }
}
