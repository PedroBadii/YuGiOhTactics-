package org.ayed.interfaz;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.aplicacion.VistaCombate;
import org.ayed.aplicacion.VistaPartida;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.partida.Partida;
import org.ayed.persistencia.RepositorioPartidasArchivo;
import org.ayed.tft.rng.RNGConSemilla;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega2")
class RenderizadorCombateConsolaTest {
    @Test
    void DescribeUnaSinergiaConSuCantidadYBonificacionConcretas() throws IOException {
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(new ByteArrayOutputStream()), false);

        assertEquals(
                "Dios (2): +15 VIDA",
                renderizador.describirSinergia(
                        new VistaPartida.Sinergia("Dios", 2, 2, 15, "VIDA")));
    }

    @Test
    void GeneraAbreviaturasReconociblesConComponentesDelNombre() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(new ByteArrayOutputStream()), false);

        assertEquals("DRBE", renderizador.generarAbreviaturaBase("DragonBebe"));
        assertEquals("DRBD", renderizador.generarAbreviaturaBase("DragonBlancoDeOjosAzules"));
        assertEquals("EXOD", renderizador.generarAbreviaturaBase("Exodia"));
    }

    @Test
    void DesambiguaAbreviaturasRepetidasConElSufijoNumerico() {
        GeneradorAbreviaturas generador = new GeneradorAbreviaturas();

        assertEquals("DRBE", generador.generar("DragonBebe"));
        assertEquals("DR01", generador.generar("DragonBebe"));
        assertEquals("DR02", generador.generar("DragonBebe"));
        GeneradorAbreviaturas generadorConfigurado = new GeneradorAbreviaturas();
        assertEquals(
                "DRDD",
                generadorConfigurado.generar("DragonDefinitivoDeOjosAzules", "DRDD"));
        assertEquals(
                "DR01",
                generadorConfigurado.generar("DragonDefinitivoDeOjosAzules", "DRDD"));
    }

    @Test
    void Dibuja_el_tablero_y_las_fichas_en_una_pantalla_de_ancho_fijo() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        Partida partida = new Partida(configuracion, new RNGConSemilla(1), 100);
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        ejercito.comprar(0);
        ejercito.desplegar(0, 4, 0);
        Campeon aliado = ejercito.obtenerDelTablero(4, 0);
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        servicio.iniciarCombate();

        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(salidaCapturada), false);
        List<String> eventos = new java.util.ArrayList<>();
        for (int i = 0; i < 10; i++) {
            eventos.add("Evento " + i);
        }

        renderizador.renderizar(
                servicio.obtenerVistaCombate(),
                eventos);

        String[] lineas = salidaCapturada.toString().split("\\R");
        String pantalla = salidaCapturada.toString();
        assertEquals(28, lineas.length);
        for (String linea : lineas) {
            assertEquals(120, linea.length());
        }
        assertTrue(pantalla.contains("TABLERO 8x8"));
        assertTrue(pantalla.contains("UNIDADES | PV actuales/max | TIPO/EG"));
        assertTrue(pantalla.contains("SINERGIAS ALIADAS"));
        assertTrue(pantalla.contains("ALIADAS"));
        assertTrue(pantalla.contains("ENEMIGAS"));
        assertTrue(pantalla.contains("EVENTOS RECIENTES"));
        assertTrue(pantalla.contains(aliado.obtenerNombre()));
        assertTrue(pantalla.contains(aliado.obtenerTipo().obtenerNombre()));
        assertTrue(pantalla.contains(aliado.obtenerEstrellaGuardiana().obtenerNombre()));
        assertTrue(pantalla.contains(
                aliado.obtenerVidaActual() + "/"
                        + partida.obtenerCombateActual().obtenerEstadisticaEfectiva(
                                aliado, org.ayed.tft.Estadistica.VIDA)));
        assertTrue(pantalla.contains("Evento 5"));
        assertTrue(pantalla.contains("Evento 9"));
        assertFalse(pantalla.contains("Evento 4"));
        assertFalse(pantalla.contains("Evento 1"));
        assertTrue(pantalla.contains("[A1BC]"));
        assertTrue(pantalla.contains("[B2CD]"));
        assertEquals("CAAM", renderizador.generarAbreviatura("CampeonA"));
    }

    @Test
    void Renderiza_el_movimiento_y_mantiene_visible_a_la_unidad_derrotada()
            throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        Partida partida = new Partida(configuracion, new RNGConSemilla(1), 100);
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        ejercito.comprar(0);
        ejercito.desplegar(0, 4, 0);
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        servicio.iniciarCombate();

        Combate combate = partida.obtenerCombateActual();
        Campeon enemigo = combate.obtenerTablero().obtener(0, 0);
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(salidaCapturada), false);

        VistaCombate vistaInicial = servicio.obtenerVistaCombate();
        int identificadorAliado = vistaInicial.obtenerIdentificadorEnCasilla(4, 0);
        combate.obtenerTablero().mover(4, 0, 4, 1);
        VistaCombate vistaMovida = servicio.obtenerVistaCombate();

        assertEquals(-1, vistaMovida.obtenerIdentificadorEnCasilla(4, 0));
        assertEquals(identificadorAliado, vistaMovida.obtenerIdentificadorEnCasilla(4, 1));
        renderizador.renderizar(vistaMovida, List.of());
        String[] lineasMovidas = salidaCapturada.toString().split("\\R");
        assertEquals("[    ]", lineasMovidas[7].substring(3, 9));
        assertTrue(lineasMovidas[7].substring(9, 15).matches("\\[[A-Z0-9]{4}\\]"));

        enemigo.recibirDanio(enemigo.obtenerVidaActual());
        assertFalse(enemigo.estaVivo());
        salidaCapturada.reset();
        VistaCombate vistaDerrotada = servicio.obtenerVistaCombate();
        renderizador.renderizar(vistaDerrotada, List.of());

        assertTrue(salidaCapturada.toString().contains("CampeonA"));
        assertTrue(salidaCapturada.toString().contains("KO"));
        assertFalse(vistaDerrotada.obtenerUnidades().get(0).viva());
    }

    @Test
    void SeparaLosCiclosConUnaSolaLinea() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(salidaCapturada), false);

        renderizador.separarCiclos();

        assertEquals(
                "=".repeat(120) + System.lineSeparator(),
                salidaCapturada.toString());
    }
}
