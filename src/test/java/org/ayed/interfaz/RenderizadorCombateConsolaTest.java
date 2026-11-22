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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega2")
class RenderizadorCombateConsolaTest {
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
        eventos.agregar("Comienza el combate 1.");

        renderizador.renderizar(
                partida.obtenerTableroCombateActual(),
                partida.obtenerCombateActual(),
                partida.obtenerNivelActual(),
                0,
                eventos);

        String[] lineas = salidaCapturada.toString().split("\\R");
        String pantalla = salidaCapturada.toString();
        assertEquals(34, lineas.length);
        for (String linea : lineas) {
            assertEquals(160, linea.length());
        }
        assertTrue(pantalla.contains("TABLERO 8x8"));
        assertTrue(pantalla.contains("UNIDADES | PV actuales/max | TIPO/EG"));
        assertTrue(pantalla.contains("SINERGIAS ACTIVAS"));
        assertTrue(pantalla.contains("EVENTOS RECIENTES"));
        assertTrue(pantalla.contains(aliado.obtenerNombre()));
        assertTrue(pantalla.contains(aliado.obtenerTipo().obtenerNombre()));
        assertTrue(pantalla.contains(aliado.obtenerEstrellaGuardiana().obtenerNombre()));
        assertTrue(pantalla.contains(
                aliado.obtenerVidaActual() + "/"
                        + partida.obtenerCombateActual().obtenerEstadisticaEfectiva(
                                aliado, org.ayed.tft.Estadistica.VIDA)));
        assertTrue(pantalla.contains("[CAMP]"));
        assertTrue(pantalla.contains("[CA01]"));
    }
}
