package org.ayed.interfaz;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.rng.RNGConSemilla;
import org.ayed.tft.sinergia.Sinergia;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega2")
class RenderizadorCombateConsolaTest {
    @Test
    void DescribeUnaSinergiaConSuCantidadYBonificacionConcretas() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        Sinergia dios = null;
        VectorDinamico<Sinergia> sinergias = configuracion.obtenerSinergias();
        for (int i = 0; i < sinergias.tamanio(); i++) {
            if (sinergias.obtener(i).obtenerNombre().equals("Dios")) {
                dios = sinergias.obtener(i);
            }
        }
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(new ByteArrayOutputStream()), configuracion, false);

        assertTrue(dios != null);
        assertEquals(
                "Dios (2): +15 VIDA",
                renderizador.describirSinergia(new SinergiaActiva(dios, 2, 2)));
    }

    @Test
    void GeneraAbreviaturasReconociblesConComponentesDelNombre() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(new ByteArrayOutputStream()), configuracion, false);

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
        partida.iniciarCombate();

        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(salidaCapturada), configuracion, false);
        VectorDinamico<String> eventos = new VectorDinamico<>();
        for (int i = 0; i < 10; i++) {
            eventos.agregar("Evento " + i);
        }

        renderizador.renderizar(
                partida.obtenerTableroCombateActual(),
                partida.obtenerCombateActual(),
                partida.obtenerNivelActual(),
                0,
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
    void SeparaLosCiclosConUnaSolaLinea() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        ByteArrayOutputStream salidaCapturada = new ByteArrayOutputStream();
        RenderizadorCombateConsola renderizador = new RenderizadorCombateConsola(
                new PrintStream(salidaCapturada), configuracion, false);

        renderizador.separarCiclos();

        assertEquals(
                "=".repeat(120) + System.lineSeparator(),
                salidaCapturada.toString());
    }
}
