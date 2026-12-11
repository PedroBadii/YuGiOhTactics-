package org.ayed.aplicacion;

import java.io.IOException;
import java.nio.file.Path;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.partida.Partida;
import org.ayed.persistencia.RepositorioPartidasArchivo;
import org.ayed.tft.rng.RNGConSemilla;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega2")
class ServicioPartidaTest {
    @Test
    void Proyecta_eventos_como_datos_inmutables_de_aplicacion() throws IOException {
        Partida partida = crearPartida();
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        ejercito.comprar(0);
        ejercito.desplegar(0, 4, 0);
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));

        servicio.iniciarCombate();
        Campeon aliado = ejercito.obtenerDelTablero(4, 0);
        partida.obtenerCombateActual().forzarVictoria(aliado);
        var eventos = servicio.obtenerEventosCombateDesde(0);

        assertTrue(eventos.stream().anyMatch(evento ->
                evento instanceof EventoCombateAplicacion.VictoriaForzada victoria
                        && victoria.campeon().equals(aliado.obtenerNombre())));
        assertThrows(
                UnsupportedOperationException.class,
                () -> eventos.add(new EventoCombateAplicacion.Derrota(1, "Campeón")));
    }

    @Test
    void Traduce_errores_del_dominio_a_codigos_de_aplicacion(
            @TempDir Path carpeta) throws IOException {
        ServicioPartida servicio = new ServicioPartida(
                crearPartida(),
                new RepositorioPartidasArchivo(carpeta.resolve("inexistente.save")));

        FalloAplicacion errorVenta = assertThrows(
                FalloAplicacion.class,
                () -> servicio.venderDelBanco(0));
        FalloAplicacion errorCarga = assertThrows(
                FalloAplicacion.class,
                servicio::cargarPartida);

        assertEquals(CodigoErrorAplicacion.POSICION_INVALIDA, errorVenta.obtenerCodigo());
        assertEquals(CodigoErrorAplicacion.ARCHIVO_NO_EXISTE, errorCarga.obtenerCodigo());
    }

    @Test
    void Las_vistas_son_inmutables_y_no_cambian_con_el_estado_del_dominio()
            throws IOException {
        Partida partida = crearPartida();
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        VistaPartida vista = servicio.obtenerVistaPartida();
        int oroInicial = vista.obtenerOro();

        partida.obtenerEjercitoJugador().agregarOro(5);

        assertEquals(oroInicial, vista.obtenerOro());
        assertEquals(oroInicial + 5, servicio.obtenerVistaPartida().obtenerOro());
        assertThrows(
                UnsupportedOperationException.class,
                () -> vista.obtenerInventario().add("Objeto"));
    }

    @Test
    void Ejecuta_los_casos_de_uso_y_guarda_la_partida(@TempDir Path carpeta) throws IOException {
        Partida partida = crearPartida();
        Path ruta = carpeta.resolve("partida.save");
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(ruta));
        servicio.elegirComponenteInicial(0);
        servicio.elegirComponenteInicial(1);
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        servicio.comprar(0);
        servicio.desplegar(0, 4, 0);

        servicio.iniciarCombate();
        Campeon aliado = ejercito.obtenerDelTablero(4, 0);
        partida.obtenerCombateActual().forzarVictoria(aliado);
        while (servicio.obtenerEstado() == EstadoPartidaAplicacion.COMBATE) {
            servicio.avanzarCiclo();
        }

        assertEquals(EstadoPartidaAplicacion.PREPARACION, servicio.obtenerEstado());
        assertEquals(2, servicio.obtenerVistaPartida().obtenerNivelActual());
        assertTrue(servicio.hayRecompensaPendiente());
        servicio.reclamarRecompensaDeVictoria(0);
        assertFalse(servicio.hayRecompensaPendiente());
        assertEquals(3, ejercito.obtenerCantidadObjetos());

        servicio.guardarPartida();

        ServicioPartida recuperado = new ServicioPartida(
                crearPartida(),
                new RepositorioPartidasArchivo(ruta));
        recuperado.cargarPartida();

        assertEquals(2, recuperado.obtenerVistaPartida().obtenerNivelActual());
        VistaPartida vistaRecuperada = recuperado.obtenerVistaPartida();
        assertEquals(3, vistaRecuperada.obtenerInventario().size());
        assertEquals(0, vistaRecuperada.obtenerComponentesInicialesRestantes());
    }

    private Partida crearPartida() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        Partida partida = new Partida(configuracion, new RNGConSemilla(2), 100);
        return partida;
    }
}
