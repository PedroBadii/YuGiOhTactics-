package org.ayed.aplicacion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.configuracion.CargadorConfiguracion;
import org.ayed.tft.configuracion.ConfiguracionJuego;
import org.ayed.tft.Estadistica;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.partida.Partida;
import org.ayed.persistencia.RepositorioPartidasArchivo;
import org.ayed.tft.rng.RNGConSemilla;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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
        assertTrue(servicio.obtenerEventosCombateDesde(eventos.size()).isEmpty());
        FalloAplicacion indiceInvalido = assertThrows(
                FalloAplicacion.class,
                () -> servicio.obtenerEventosCombateDesde(-1));
        assertEquals(CodigoErrorAplicacion.ARGUMENTO_INVALIDO, indiceInvalido.obtenerCodigo());
        assertThrows(
                UnsupportedOperationException.class,
                () -> eventos.add(new EventoCombateAplicacion.Derrota(1, "Campeón", -1)));
    }

    @Test
    void Proyecta_eventos_de_movimiento_y_ataque_del_combate() throws IOException {
        Partida partida = crearPartida();
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        prepararCombate(servicio, partida);

        for (int ciclo = 0;
                ciclo < 8 && servicio.obtenerEstado() == EstadoPartidaAplicacion.COMBATE;
                ciclo++) {
            servicio.avanzarCiclo();
        }

        var eventos = servicio.obtenerEventosCombateDesde(0);
        assertTrue(eventos.stream().anyMatch(
                evento -> evento instanceof EventoCombateAplicacion.Movimiento));
        assertTrue(eventos.stream().anyMatch(
                evento -> evento instanceof EventoCombateAplicacion.Ataque));
        VistaCombate vista = servicio.obtenerVistaCombate();
        EventoCombateAplicacion.Movimiento movimiento = eventos.stream()
                .filter(EventoCombateAplicacion.Movimiento.class::isInstance)
                .map(EventoCombateAplicacion.Movimiento.class::cast)
                .findFirst()
                .orElseThrow();
        VistaCombate.Unidad campeon = vista.obtenerUnidades()
                .get(movimiento.identificadorCampeon());
        VistaCombate.Unidad objetivo = vista.obtenerUnidades()
                .get(movimiento.identificadorObjetivo());

        assertEquals(movimiento.campeon(), campeon.nombre());
        assertEquals(movimiento.objetivo(), objetivo.nombre());
    }

    @Test
    void Traduce_errores_del_dominio_y_repositorio_a_codigos_de_aplicacion(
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
    void Traduce_error_de_guardado_del_repositorio(@TempDir Path carpeta) throws IOException {
        Path archivo = Files.createFile(carpeta.resolve("no-es-directorio"));
        ServicioPartida servicio = new ServicioPartida(
                crearPartida(),
                new RepositorioPartidasArchivo(archivo.resolve("partida.save")));

        FalloAplicacion error = assertThrows(
                FalloAplicacion.class, servicio::guardarPartida);

        assertEquals(CodigoErrorAplicacion.ARCHIVO_NO_GUARDADO, error.obtenerCodigo());
    }

    @Test
    void Solo_permite_operaciones_de_preparacion_durante_preparacion_y_no_combate(
            @TempDir Path carpeta) throws IOException {
        Partida partida = crearPartida();
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(carpeta.resolve("partida.save")));

        assertEstadoInvalido(servicio::avanzarCiclo);
        assertEstadoInvalido(servicio::obtenerVistaCombate);
        assertEstadoInvalido(() -> servicio.obtenerEventosCombateDesde(0));
        assertEstadoInvalido(servicio::obtenerResultadoUltimoCombate);

        prepararCombate(servicio, partida);

        assertAll(
                () -> assertEstadoInvalido(() -> servicio.elegirComponenteInicial(0)),
                () -> assertEstadoInvalido(() -> servicio.reclamarRecompensaDeVictoria(0)),
                () -> assertEstadoInvalido(() -> servicio.comprar(0)),
                () -> assertEstadoInvalido(servicio::refrescarTienda),
                () -> assertEstadoInvalido(() -> servicio.venderDelBanco(0)),
                () -> assertEstadoInvalido(() -> servicio.venderDelTablero(4, 0)),
                () -> assertEstadoInvalido(() -> servicio.desplegar(0, 4, 0)),
                () -> assertEstadoInvalido(() -> servicio.replegar(4, 0)),
                () -> assertEstadoInvalido(() -> servicio.replegar(4, 0, 0)),
                () -> assertEstadoInvalido(() -> servicio.moverEnTablero(4, 0, 4, 1)),
                () -> assertEstadoInvalido(() -> servicio.combinarObjetos(0, 1)),
                () -> assertEstadoInvalido(() -> servicio.equiparObjeto(0, 4, 0)),
                () -> assertEstadoInvalido(() -> servicio.desequiparObjeto(4, 0, 0)),
                () -> assertEstadoInvalido(servicio::guardarPartida),
                () -> assertEstadoInvalido(servicio::cargarPartida),
                () -> assertEstadoInvalido(servicio::iniciarCombate),
                () -> assertEstadoInvalido(servicio::obtenerResultadoUltimoCombate));
    }

    @Test
    void Permite_avanzar_solo_durante_combate_y_conserva_consultas_tras_finalizar(
            @TempDir Path carpeta) throws IOException {
        Partida partida = crearPartida();
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(carpeta.resolve("partida.save")));
        prepararCombate(servicio, partida);

        Campeon aliado = partida.obtenerEjercitoJugador().obtenerDelTablero(4, 0);
        partida.obtenerCombateActual().forzarVictoria(aliado);
        servicio.avanzarCiclo();

        assertEquals(EstadoPartidaAplicacion.PREPARACION, servicio.obtenerEstado());
        assertEstadoInvalido(servicio::avanzarCiclo);
        assertTrue(servicio.obtenerVistaCombate() != null);
        assertEquals(
                ResultadoCombateAplicacion.GANAN_ALIADOS,
                servicio.obtenerResultadoUltimoCombate());
        assertTrue(servicio.obtenerEventosCombateDesde(0).stream().anyMatch(evento ->
                evento instanceof EventoCombateAplicacion.VictoriaForzada));
    }

    @Test
    void Ejecuta_operaciones_de_ejercito_a_traves_del_servicio() throws IOException {
        Partida partida = crearPartida();
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        ejercito.agregarOro(100);

        servicio.refrescarTienda();
        servicio.comprar(0);
        servicio.desplegar(0, 4, 0);
        servicio.moverEnTablero(4, 0, 5, 0);
        servicio.replegar(5, 0, 3);
        servicio.desplegar(3, 4, 0);

        ejercito.agregarObjeto(new Componente("Espadon", Estadistica.DANIO, 2));
        ejercito.agregarObjeto(new Componente("Espadon", Estadistica.DANIO, 2));
        servicio.combinarObjetos(0, 1);
        assertEquals("Colmillos", ejercito.obtenerObjeto(0).obtenerNombre());

        servicio.equiparObjeto(0, 4, 0);
        assertEquals(0, ejercito.obtenerCantidadObjetos());
        servicio.desequiparObjeto(4, 0, 0);
        assertEquals(1, ejercito.obtenerCantidadObjetos());

        servicio.replegar(4, 0);
        servicio.venderDelBanco(0);
        assertNull(ejercito.obtenerDelBanco(0));
    }

    @Test
    void Vende_una_unidad_del_tablero_a_traves_del_servicio() throws IOException {
        Partida partida = crearPartida();
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        ejercito.agregarOro(100);
        servicio.refrescarTienda();
        servicio.comprar(0);
        servicio.desplegar(0, 4, 0);

        servicio.venderDelTablero(4, 0);

        assertNull(ejercito.obtenerDelTablero(4, 0));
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
    void Proyecta_estadisticas_efectivas_en_las_cartas_de_preparacion() throws IOException {
        Partida partida = crearPartida();
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        Campeon campeon = partida.obtenerEjercitoJugador().obtenerOferta(0);
        campeon.subirEstrella();
        campeon.equipar(new Componente("Piedra de prueba", Estadistica.DANIO, 3));
        VistaPartida.Campeon carta =
                servicio.obtenerVistaPartida().obtenerOfertas().get(0).orElseThrow();
        EstadisticasCampeon estadisticas = carta.estadisticas();

        assertAll(
                () -> assertEquals(campeon.obtenerRareza().toString(), carta.rareza()),
                () -> assertEquals(campeon.obtenerEstrellas(), carta.estrellas()),
                () -> assertEquals(campeon.obtenerVidaActual(), carta.vidaActual()),
                () -> assertEquals(campeon.obtenerMana(), carta.manaActual()),
                () -> assertEquals(
                        List.of("Piedra de prueba"), carta.objetos()),
                () -> assertEquals(
                        campeon.obtenerEstadistica(Estadistica.VIDA), estadisticas.vidaMaxima()),
                () -> assertEquals(
                        campeon.obtenerEstadistica(Estadistica.DANIO), estadisticas.danio()),
                () -> assertEquals(
                        campeon.obtenerEstadistica(Estadistica.RANGO), estadisticas.rango()),
                () -> assertEquals(
                        campeon.obtenerEstadistica(Estadistica.CADENCIA), estadisticas.cadencia()),
                () -> assertEquals(
                        campeon.obtenerEstadistica(Estadistica.MANA_MAXIMO),
                        estadisticas.manaMaximo()),
                () -> assertEquals(
                        campeon.obtenerEstadistica(Estadistica.MANA_POR_ATAQUE),
                        estadisticas.manaPorAtaque()),
                () -> assertEquals(
                        campeon.tieneHabilidadAsignada()
                                ? campeon.obtenerHabilidad().obtenerTipo().name()
                                : null,
                        carta.habilidad()));
    }

    @Test
    void Proyecta_estadisticas_efectivas_del_combate() throws IOException {
        Partida partida = crearPartida();
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        prepararCombate(servicio, partida);
        Campeon campeon = partida.obtenerEjercitoJugador().obtenerDelTablero(4, 0);
        var combate = partida.obtenerCombateActual();
        VistaCombate vista = servicio.obtenerVistaCombate();
        VistaCombate.Unidad unidad = vista.obtenerUnidades().get(
                vista.obtenerIdentificadorEnCasilla(4, 0));
        EstadisticasCampeon estadisticas = unidad.estadisticas();

        assertAll(
                () -> assertEquals(campeon.obtenerRareza().toString(), unidad.rareza()),
                () -> assertEquals(campeon.obtenerEstrellas(), unidad.estrellas()),
                () -> assertEquals(campeon.obtenerVidaActual(), unidad.vidaActual()),
                () -> assertEquals(campeon.obtenerMana(), unidad.manaActual()),
                () -> assertEquals(campeon.obtenerCantidadObjetos(), unidad.objetos().size()),
                () -> assertEquals(
                        combate.obtenerEstadisticaEfectiva(campeon, Estadistica.VIDA),
                        estadisticas.vidaMaxima()),
                () -> assertEquals(
                        combate.obtenerEstadisticaEfectiva(campeon, Estadistica.DANIO),
                        estadisticas.danio()),
                () -> assertEquals(
                        combate.obtenerEstadisticaEfectiva(campeon, Estadistica.RANGO),
                        estadisticas.rango()),
                () -> assertEquals(
                        combate.obtenerEstadisticaEfectiva(campeon, Estadistica.CADENCIA),
                        estadisticas.cadencia()),
                () -> assertEquals(
                        combate.obtenerEstadisticaEfectiva(campeon, Estadistica.MANA_MAXIMO),
                        estadisticas.manaMaximo()),
                () -> assertEquals(
                        combate.obtenerEstadisticaEfectiva(campeon, Estadistica.MANA_POR_ATAQUE),
                        estadisticas.manaPorAtaque()),
                () -> assertEquals(
                        campeon.obtenerHabilidad().obtenerTipo().name(), unidad.habilidad()));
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
        assertTrue(servicio.hayPartidaGuardada());

        ServicioPartida recuperado = new ServicioPartida(
                crearPartida(),
                new RepositorioPartidasArchivo(ruta));
        recuperado.cargarPartida();

        assertEquals(2, recuperado.obtenerVistaPartida().obtenerNivelActual());
        VistaPartida vistaRecuperada = recuperado.obtenerVistaPartida();
        assertEquals(3, vistaRecuperada.obtenerInventario().size());
        assertEquals(0, vistaRecuperada.obtenerComponentesInicialesRestantes());
    }

    @Test
    void Permite_reclamar_la_recompensa_de_la_victoria_final() throws IOException {
        ConfiguracionJuego configuracion = new CargadorConfiguracion().cargar();
        Partida partida = new Partida(configuracion, new RNGConSemilla(2), 100);
        ServicioPartida servicio = new ServicioPartida(
                partida,
                new RepositorioPartidasArchivo(Path.of("target", "partida-sin-uso.save")));
        servicio.elegirComponenteInicial(0);
        servicio.elegirComponenteInicial(1);
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        servicio.comprar(0);
        servicio.desplegar(0, 4, 0);

        for (int nivel = 1; nivel <= 10; nivel++) {
            servicio.iniciarCombate();
            Campeon aliado = ejercito.obtenerDelTablero(4, 0);
            partida.obtenerCombateActual().forzarVictoria(aliado);
            servicio.avanzarCiclo();
            if (nivel < 10) {
                servicio.reclamarRecompensaDeVictoria(0);
            }
        }

        assertEquals(EstadoPartidaAplicacion.COMPLETADA, servicio.obtenerEstado());
        assertTrue(servicio.hayRecompensaPendiente());
        servicio.reclamarRecompensaDeVictoria(0);
        assertFalse(servicio.hayRecompensaPendiente());
    }

    private void prepararCombate(ServicioPartida servicio, Partida partida) {
        servicio.elegirComponenteInicial(0);
        servicio.elegirComponenteInicial(1);
        Ejercito ejercito = partida.obtenerEjercitoJugador();
        ejercito.agregarOro(100);
        servicio.comprar(0);
        servicio.desplegar(0, 4, 0);
        servicio.iniciarCombate();
    }

    private void assertEstadoInvalido(Executable operacion) {
        FalloAplicacion error = assertThrows(FalloAplicacion.class, operacion);
        assertEquals(CodigoErrorAplicacion.ESTADO_INVALIDO, error.obtenerCodigo());
    }

    private Partida crearPartida() throws IOException {
        ConfiguracionJuego configuracion =
                new CargadorConfiguracion("config-prueba").cargar();
        Partida partida = new Partida(configuracion, new RNGConSemilla(2), 100);
        return partida;
    }
}
