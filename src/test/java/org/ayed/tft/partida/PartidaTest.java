package org.ayed.tft.partida;

import java.io.IOException;
import java.nio.file.Path;
import org.ayed.persistencia.PersistenciaPartida;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.rng.RNGConSemilla;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega2")
class PartidaTest {
    @Test
    void Carga_la_configuracion_de_produccion_y_crea_el_ejercito_inicial() throws IOException {
        Partida partida = Partida.cargarDesdeArchivos(new RNGConSemilla(1), 100);

        assertEquals(33, partida.obtenerConfiguracion().obtenerCatalogo().obtenerCantidad());
        assertEquals(8, partida.obtenerEjercitoJugador().obtenerFilasDelTablero());
        assertEquals(8, partida.obtenerEjercitoJugador().obtenerColumnasDelTablero());
        assertEquals(10, partida.obtenerEjercitoJugador().obtenerOro());
    }

    @Test
    void Arma_el_combate_con_el_ejercito_jugador_y_los_despliegues_configurados()
            throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        Partida partida = new Partida(configuracion, new RNGConSemilla(2), 100);
        Ejercito ejercito = partida.obtenerEjercitoJugador();

        ejercito.agregarOro(100);
        ejercito.comprar(0);
        ejercito.desplegar(0, 4, 0);

        assertEquals(2, partida.construirTableroCombate(1).obtenerCantidad());
        assertEquals(3, partida.construirTableroCombate(2).obtenerCantidad());

        Combate combate = partida.crearCombate(2);

        assertEquals(Resultado.EN_CURSO, combate.obtenerResultado());
        assertThrows(IllegalStateException.class, () -> partida.crearCombate(3));
    }

    @Test
    void Una_victoria_otorga_oro_y_avanza_al_siguiente_nivel() throws IOException {
        Partida partida = crearPartida(100);
        Ejercito ejercito = prepararUnCampeon(partida);
        Campeon aliado = ejercito.obtenerDelTablero(4, 0);
        int oroInicial = ejercito.obtenerOro();
        assertNull(ejercito.obtenerOferta(0));

        partida.iniciarCombate();
        partida.obtenerCombateActual().forzarVictoria(aliado);
        partida.avanzar();

        assertEquals(EstadoPartida.PREPARACION, partida.obtenerEstado());
        assertEquals(2, partida.obtenerNivelActual());
        assertEquals(2, ejercito.obtenerNivel());
        assertEquals(oroInicial + 20, ejercito.obtenerOro());
        assertEquals(Resultado.GANAN_ALIADOS, partida.obtenerResultadoUltimoCombate());
        assertNotNull(ejercito.obtenerOferta(0));
    }

    @Test
    void Una_victoria_habilita_una_unica_recompensa() throws IOException {
        Partida partida = crearPartida(100);
        Ejercito ejercito = prepararUnCampeon(partida);
        Componente recompensa = new Componente("Trofeo", Estadistica.DANIO, 10);
        assertFalse(partida.hayRecompensaPendiente());

        partida.iniciarCombate();
        Campeon aliado = ejercito.obtenerDelTablero(4, 0);
        partida.obtenerCombateActual().forzarVictoria(aliado);
        partida.avanzar();

        assertTrue(partida.hayRecompensaPendiente());
        int objetosAntes = ejercito.obtenerCantidadObjetos();
        partida.reclamarRecompensaDeVictoria(recompensa);
        assertEquals(objetosAntes + 1, ejercito.obtenerCantidadObjetos());
        assertFalse(partida.hayRecompensaPendiente());
        assertThrows(IllegalStateException.class,
                () -> partida.reclamarRecompensaDeVictoria(recompensa));
    }

    @Test
    void Permite_elegir_solo_los_componentes_iniciales_configurados() throws IOException {
        Partida partida = crearPartida(100);
        Componente primero = new Componente("Uno", Estadistica.VIDA, 5);
        Componente segundo = new Componente("Dos", Estadistica.DANIO, 10);
        Componente tercero = new Componente("Tres", Estadistica.RANGO, 15);

        assertEquals(2, partida.obtenerComponentesInicialesRestantes());
        partida.elegirComponenteInicial(primero);
        partida.elegirComponenteInicial(segundo);

        assertEquals(0, partida.obtenerComponentesInicialesRestantes());
        assertEquals(2, partida.obtenerEjercitoJugador().obtenerCantidadObjetos());
        assertThrows(IllegalStateException.class,
                () -> partida.elegirComponenteInicial(tercero));
    }

    @Test
    void Un_empate_avanza_sin_otorgar_oro() throws IOException {
        Partida partida = crearPartida(1);
        Ejercito ejercito = prepararUnCampeon(partida);
        int oroInicial = ejercito.obtenerOro();

        partida.iniciarCombate();
        Resultado resultado = partida.resolverCombate();

        assertEquals(Resultado.EMPATE, resultado);
        assertEquals(EstadoPartida.PREPARACION, partida.obtenerEstado());
        assertEquals(2, partida.obtenerNivelActual());
        assertEquals(oroInicial, ejercito.obtenerOro());
    }

    @Test
    void Una_derrota_finaliza_la_partida_sin_avanzar_nivel() throws IOException {
        Partida partida = crearPartida(100);
        Ejercito ejercito = prepararUnCampeon(partida);
        int oroInicial = ejercito.obtenerOro();

        partida.iniciarCombate();
        Campeon enemigo = partida.obtenerTableroCombateActual().obtener(0, 0);
        partida.obtenerCombateActual().forzarVictoria(enemigo);
        partida.avanzar();

        assertEquals(EstadoPartida.PERDIDA, partida.obtenerEstado());
        assertEquals(1, partida.obtenerNivelActual());
        assertEquals(1, ejercito.obtenerNivel());
        assertEquals(oroInicial, ejercito.obtenerOro());
        assertFalse(partida.hayRecompensaPendiente());
        assertThrows(IllegalStateException.class, partida::iniciarCombate);
    }

    @Test
    void Completar_el_combate_diez_finaliza_la_partida() throws IOException {
        Partida partida = Partida.cargarDesdeArchivos(new RNGConSemilla(3), 100);
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        ejercito.comprar(0);
        ejercito.desplegar(0, 4, 0);
        int oroAntesDeCombates = ejercito.obtenerOro();
        int[] recompensasEsperadas = {20, 25, 30, 40, 50, 65, 80, 100, 120, 145};

        for (int nivel = 1; nivel <= 10; nivel++) {
            int oroAntesDelCombate = ejercito.obtenerOro();
            partida.iniciarCombate();
            Campeon aliado = ejercito.obtenerDelTablero(4, 0);
            partida.obtenerCombateActual().forzarVictoria(aliado);
            partida.avanzar();
            assertEquals(
                    oroAntesDelCombate + recompensasEsperadas[nivel - 1],
                    ejercito.obtenerOro());
        }

        assertEquals(EstadoPartida.COMPLETADA, partida.obtenerEstado());
        assertEquals(10, partida.obtenerNivelActual());
        assertEquals(10, ejercito.obtenerNivel());
        assertEquals(oroAntesDeCombates + 675, ejercito.obtenerOro());
    }

    @Test
    void Partida_guarda_y_carga_el_estado_del_ejercito_y_el_nivel(@TempDir Path carpeta)
            throws IOException {
        Partida partida = crearPartida(100);
        Ejercito ejercito = prepararUnCampeon(partida);
        ejercito.agregarObjeto(new Componente("Capa", Estadistica.VIDA, 20));
        partida.iniciarCombate();
        Campeon aliado = ejercito.obtenerDelTablero(4, 0);
        partida.obtenerCombateActual().forzarVictoria(aliado);
        partida.avanzar();
        String campeonEsperado = aliado.obtenerNombre();
        int oroEsperado = ejercito.obtenerOro();
        String ruta = carpeta.resolve("partida.save").toString();

        PersistenciaPartida.guardar(partida, ruta);
        Partida cargada = crearPartida(100);
        PersistenciaPartida.cargar(cargada, ruta);

        assertEquals(EstadoPartida.PREPARACION, cargada.obtenerEstado());
        assertEquals(2, cargada.obtenerNivelActual());
        assertEquals(oroEsperado, cargada.obtenerEjercitoJugador().obtenerOro());
        assertEquals(
                campeonEsperado,
                cargada.obtenerEjercitoJugador().obtenerDelTablero(4, 0).obtenerNombre());
        assertEquals(1, cargada.obtenerEjercitoJugador().obtenerCantidadObjetos());
        assertEquals("Capa", cargada.obtenerEjercitoJugador().obtenerObjeto(0).obtenerNombre());
        assertEquals(0, cargada.obtenerComponentesInicialesRestantes());
        assertFalse(cargada.hayRecompensaPendiente());
    }

    private Partida crearPartida(int ciclosMaximos) throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        Partida partida = new Partida(
                configuracion, new RNGConSemilla(2), ciclosMaximos);
        return partida;
    }

    private Ejercito prepararUnCampeon(Partida partida) {
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        ejercito.comprar(0);
        ejercito.desplegar(0, 4, 0);
        return ejercito;
    }
}
