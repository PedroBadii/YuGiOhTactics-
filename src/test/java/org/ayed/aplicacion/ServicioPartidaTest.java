package org.ayed.aplicacion;

import java.io.IOException;
import java.nio.file.Path;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.partida.EstadoPartida;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.rng.RNGConSemilla;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega2")
class ServicioPartidaTest {
    @Test
    void Ejecuta_los_casos_de_uso_y_guarda_la_partida(@TempDir Path carpeta) throws IOException {
        Partida partida = crearPartida();
        ServicioPartida servicio = new ServicioPartida(partida);
        Componente primerComponente = new Componente("Inicial", Estadistica.VIDA, 5);
        Componente segundoComponente = new Componente("Inicial 2", Estadistica.RANGO, 1);
        Componente recompensa = new Componente("Recompensa", Estadistica.DANIO, 5);

        servicio.elegirComponenteInicial(primerComponente);
        servicio.elegirComponenteInicial(segundoComponente);
        Ejercito ejercito = servicio.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        servicio.comprar(0);
        servicio.desplegar(0, 4, 0);

        servicio.iniciarCombate();
        Campeon aliado = ejercito.obtenerDelTablero(4, 0);
        servicio.obtenerCombateActual().forzarVictoria(aliado);
        while (servicio.obtenerEstado() == EstadoPartida.COMBATE) {
            servicio.avanzarCiclo();
        }

        assertEquals(EstadoPartida.PREPARACION, servicio.obtenerEstado());
        assertEquals(2, servicio.obtenerNivelActual());
        assertTrue(servicio.hayRecompensaPendiente());
        servicio.reclamarRecompensaDeVictoria(recompensa);
        assertFalse(servicio.hayRecompensaPendiente());
        assertEquals(3, ejercito.obtenerCantidadObjetos());

        String ruta = carpeta.resolve("partida.save").toString();
        servicio.guardarPartida(ruta);

        ServicioPartida recuperado = new ServicioPartida(crearPartida());
        recuperado.cargarPartida(ruta);

        assertEquals(2, recuperado.obtenerNivelActual());
        assertEquals(3, recuperado.obtenerEjercitoJugador().obtenerCantidadObjetos());
        assertEquals(0, recuperado.obtenerComponentesInicialesRestantes());
    }

    private Partida crearPartida() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        Partida partida = new Partida(configuracion, new RNGConSemilla(2), 100);
        return partida;
    }
}
