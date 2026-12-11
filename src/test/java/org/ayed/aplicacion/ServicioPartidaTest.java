package org.ayed.aplicacion;

import java.io.IOException;
import java.nio.file.Path;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.partida.EstadoPartida;
import org.ayed.tft.partida.Partida;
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
    void Las_vistas_son_inmutables_y_no_cambian_con_el_estado_del_dominio()
            throws IOException {
        Partida partida = crearPartida();
        ServicioPartida servicio = new ServicioPartida(partida);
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
        ServicioPartida servicio = new ServicioPartida(partida);
        servicio.elegirComponenteInicial(0);
        servicio.elegirComponenteInicial(1);
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        servicio.comprar(0);
        servicio.desplegar(0, 4, 0);

        servicio.iniciarCombate();
        Campeon aliado = ejercito.obtenerDelTablero(4, 0);
        partida.obtenerCombateActual().forzarVictoria(aliado);
        while (servicio.obtenerEstado() == EstadoPartida.COMBATE) {
            servicio.avanzarCiclo();
        }

        assertEquals(EstadoPartida.PREPARACION, servicio.obtenerEstado());
        assertEquals(2, servicio.obtenerVistaPartida().obtenerNivelActual());
        assertTrue(servicio.hayRecompensaPendiente());
        servicio.reclamarRecompensaDeVictoria(0);
        assertFalse(servicio.hayRecompensaPendiente());
        assertEquals(3, ejercito.obtenerCantidadObjetos());

        String ruta = carpeta.resolve("partida.save").toString();
        servicio.guardarPartida(ruta);

        ServicioPartida recuperado = new ServicioPartida(crearPartida());
        recuperado.cargarPartida(ruta);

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
