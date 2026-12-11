package org.ayed.tft.combate;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.RNGFijo;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.habilidad.HabilidadAumentoManaAliados;
import org.ayed.tft.habilidad.HabilidadCuracionAliado;
import org.ayed.tft.habilidad.HabilidadCuracionPropia;
import org.ayed.tft.habilidad.HabilidadDanioDirecto;
import org.ayed.tft.habilidad.HabilidadDrenaje;
import org.ayed.tft.habilidad.HabilidadEjecucion;
import org.ayed.tft.habilidad.HabilidadInterrupcion;
import org.ayed.tft.habilidad.HabilidadManifestacionExodia;
import org.ayed.tft.habilidad.HabilidadOndaExpansiva;
import org.ayed.tft.habilidad.TipoHabilidad;
import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.combate.evento.MotivoMana;
import org.ayed.tft.sinergia.EstrellaGuardiana;
import org.ayed.tft.sinergia.Tipo;
import org.ayed.tft.tablero.Tablero;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega3")
class CombateHabilidadTest {
    private static final int FILAS = 8;
    private static final int COLUMNAS = 8;
    private static final int FILA_ALIADA = 4;
    private static final int FILA_ENEMIGA = 3;
    private static final int CICLOS = 100;

    @Test
    void Registra_la_derrota_y_el_resultado_del_combate() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon aliado = campeon(
                "Aliado", 100, 100, 1, 1, 1_000, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
        Campeon enemigo = campeon(
                "Enemigo", 100, 1, 1, 1_000, 1_000, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);
        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);

        avanzar(combate, 2);

        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.Derrota derrota
                        && derrota.campeon() == enemigo));
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.ResultadoCombate resultado
                        && resultado.resultado() == Resultado.GANAN_ALIADOS));
    }

    @Test
    void Lanza_danio_fijo_al_alcanzar_el_mana_y_reinicia_el_mana_a_cero() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon atacante = campeon(
                "Atacante", 100, 10, 1, 1, 1, 1,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(25));
        Campeon apoyo = campeon(
                "Apoyo", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
        Campeon enemigo = campeon(
                "Enemigo", 500, 1, 1, 100, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, atacante);
        tablero.colocar(FILA_ALIADA + 1, 0, apoyo);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        avanzar(combate, 2);

        assertEquals(461, enemigo.obtenerVidaActual());
        assertEquals(0, atacante.obtenerMana());
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.Ataque ataque
                        && ataque.atacante() == atacante
                        && ataque.objetivo() == enemigo));
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.CambioMana cambio
                        && cambio.campeon() == atacante
                        && cambio.motivo() == MotivoMana.POR_ATACAR
                        && cambio.diferencia() == 1));
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.HabilidadLanzada lanzada
                        && lanzada.lanzador() == atacante
                        && lanzada.habilidad() == TipoHabilidad.DANIO_DIRECTO
                        && lanzada.objetivo() == enemigo));
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.DanioPorHabilidad danio
                        && danio.habilidad() == TipoHabilidad.DANIO_DIRECTO
                        && danio.lanzador() == atacante
                        && danio.afectado() == enemigo
                        && danio.danio() == 25));
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.CambioMana cambio
                        && cambio.campeon() == atacante
                        && cambio.motivo() == MotivoMana.AL_LANZAR_HABILIDAD
                        && cambio.habilidad() == TipoHabilidad.DANIO_DIRECTO
                        && cambio.diferencia() == -1));
    }

    @Test
    void Curacion_propia_respeta_la_vida_maxima_aumentada_por_Dios() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon sanador = campeon(
                "Sanador", 100, 1, 1, 1, 1, 1,
                EstrellaGuardiana.SOL, Tipo.DIOS, new HabilidadCuracionPropia(200));
        Campeon apoyo = campeon(
                "Dios de apoyo", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        Campeon enemigo = campeon(
                "Enemigo", 1_000, 1, 1, 100, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.OSCURO, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, sanador);
        tablero.colocar(FILA_ALIADA + 1, 0, apoyo);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        sanador.recibirDanio(100);
        avanzar(combate, 2);

        assertEquals(115, sanador.obtenerVidaActual());
        assertEquals(0, sanador.obtenerMana());
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.CuracionPorHabilidad curacion
                        && curacion.habilidad() == TipoHabilidad.CURACION_PROPIA
                        && curacion.lanzador() == sanador
                        && curacion.curacion() == 100));
    }

    @Test
    void Curacion_aliado_excluye_al_lanzador_y_desempata_por_menor_vida() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon sanador = campeon(
                "Sanador", 100, 1, 8, 1, 1, 1,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadCuracionAliado(30));
        Campeon aliadoEmpatadoMasSano = campeon(
                "Aliado sano", 100, 1, 8, 100, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        Campeon aliadoEmpatadoHerido = campeon(
                "Aliado herido", 100, 1, 8, 100, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.OSCURO, new HabilidadDanioDirecto(1));
        Campeon aliadoLejano = campeon(
                "Aliado lejano", 100, 1, 8, 100, 50, 0,
                EstrellaGuardiana.MERCURIO, Tipo.LUZ, new HabilidadDanioDirecto(1));
        Campeon enemigo = campeon(
                "Enemigo", 1_000, 1, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.DRAGON, new HabilidadDanioDirecto(1));
        tablero.colocar(4, 0, sanador);
        tablero.colocar(4, 1, aliadoEmpatadoMasSano);
        tablero.colocar(5, 0, aliadoEmpatadoHerido);
        tablero.colocar(4, 2, aliadoLejano);
        tablero.colocar(FILA_ENEMIGA, 7, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        sanador.recibirDanio(80);
        aliadoEmpatadoMasSano.recibirDanio(10);
        aliadoEmpatadoHerido.recibirDanio(70);
        aliadoLejano.recibirDanio(99);

        assertEquals(aliadoEmpatadoHerido, combate.obtenerAliadoMasCercano(sanador));
        avanzar(combate, 2);

        assertEquals(20, sanador.obtenerVidaActual());
        assertEquals(0, sanador.obtenerMana());
        assertEquals(aliadoEmpatadoHerido, combate.obtenerAliadoMasCercano(sanador));
        assertEquals(90, aliadoEmpatadoMasSano.obtenerVidaActual());
        assertEquals(60, aliadoEmpatadoHerido.obtenerVidaActual());
        assertEquals(1, aliadoLejano.obtenerVidaActual());
    }

    @Test
    void Ejecucion_solo_derrota_al_objetivo_con_menos_del_diez_por_ciento_de_vida() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        HabilidadEjecucion ejecucion = new HabilidadEjecucion();
        Campeon aliado = campeon(
                "Aliado", 100, 1, 1, 1, 50, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, ejecucion);
        Campeon enemigo = campeon(
                "Enemigo", 100, 1, 1, 1, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        enemigo.recibirDanio(90);
        ejecucion.ejecutar(aliado, enemigo, combate);
        assertEquals(10, enemigo.obtenerVidaActual());

        enemigo.recibirDanio(1);
        ejecucion.ejecutar(aliado, enemigo, combate);
        assertEquals(0, enemigo.obtenerVidaActual());
        assertFalse(enemigo.estaVivo());
    }

    @Test
    void Exodia_fuerza_la_victoria_del_bando_original_aunque_el_campeon_cruce_la_mitad() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon exodia = campeon(
                "Exodia", 100, 1, 1, 1, 1, 1,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadManifestacionExodia());
        Campeon enemigo = campeon(
                "Enemigo", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, exodia);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        tablero.mover(FILA_ALIADA, 0, FILA_ENEMIGA, 1);
        avanzar(combate, 2);

        assertEquals(Resultado.GANAN_ALIADOS, combate.obtenerResultado());
        assertTrue(tablero.obtenerPosicion(exodia).obtenerFila() < FILAS / 2);
        assertEquals(0, exodia.obtenerMana());
        assertTrue(enemigo.estaVivo());
    }

    @Test
    void Aumento_mana_incluye_al_lanzador_y_limita_a_cada_maximo_efectivo() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        HabilidadAumentoManaAliados habilidad = new HabilidadAumentoManaAliados();
        Campeon lanzador = campeon(
                "Lanzador", 100, 1, 1, 100, 20, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, habilidad);
        Campeon aliado = campeon(
                "Aliado", 100, 1, 1, 100, 15, 8,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        Campeon enemigo = campeon(
                "Enemigo", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.OSCURO, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, lanzador);
        tablero.colocar(FILA_ALIADA + 1, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        aliado.atacar(enemigo, new RNGFijo(2));
        habilidad.ejecutar(lanzador, null, combate);

        assertFalse(habilidad.requiereObjetivo());
        assertEquals(10, lanzador.obtenerMana());
        assertEquals(15, aliado.obtenerMana());
        assertEquals(0, enemigo.obtenerMana());
    }

    @Test
    void Drenaje_dania_al_objetivo_y_cura_al_lanzador_sin_superar_su_vida_maxima() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        HabilidadDrenaje drenaje = new HabilidadDrenaje(30, 200);
        Campeon lanzador = campeon(
                "Lanzador", 100, 1, 1, 1, 50, 0,
                EstrellaGuardiana.SOL, Tipo.DIOS, drenaje);
        Campeon apoyo = campeon(
                "Apoyo", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        Campeon enemigo = campeon(
                "Enemigo", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.OSCURO, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, lanzador);
        tablero.colocar(FILA_ALIADA + 1, 0, apoyo);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        lanzador.recibirDanio(100);
        drenaje.ejecutar(lanzador, enemigo, combate);

        assertEquals(70, enemigo.obtenerVidaActual());
        assertEquals(115, lanzador.obtenerVidaActual());
    }

    @Test
    void Interrupcion_vacia_el_mana_actual_del_objetivo() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon lanzador = campeon(
                "Lanzador", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadInterrupcion());
        Campeon aliado = campeon(
                "Aliado", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.DIOS, new HabilidadDanioDirecto(1));
        Campeon enemigo = campeon(
                "Enemigo", 100, 1, 1, 100, 50, 7,
                EstrellaGuardiana.LUNA, Tipo.OSCURO, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, lanzador);
        tablero.colocar(FILA_ALIADA + 1, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        enemigo.atacar(aliado, new RNGFijo(2));
        assertEquals(7, enemigo.obtenerMana());

        new HabilidadInterrupcion().ejecutar(lanzador, enemigo, combate);

        assertEquals(0, enemigo.obtenerMana());
    }

    @Test
    void Onda_expansiva_dania_a_todos_los_enemigos_vivos_y_no_a_los_aliados() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        HabilidadOndaExpansiva onda = new HabilidadOndaExpansiva(30);
        Campeon lanzador = campeon(
                "Lanzador", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO, onda);
        Campeon aliado = campeon(
                "Aliado", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        Campeon enemigoCercano = campeon(
                "Enemigo cercano", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.OSCURO, new HabilidadDanioDirecto(1));
        Campeon enemigoLejano = campeon(
                "Enemigo lejano", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.MERCURIO, Tipo.LUZ, new HabilidadDanioDirecto(1));
        Campeon enemigoDerrotado = campeon(
                "Enemigo derrotado", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.DRAGON, new HabilidadDanioDirecto(1));
        tablero.colocar(4, 0, lanzador);
        tablero.colocar(5, 0, aliado);
        tablero.colocar(3, 0, enemigoCercano);
        tablero.colocar(2, 0, enemigoLejano);
        tablero.colocar(1, 0, enemigoDerrotado);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        enemigoDerrotado.recibirDanio(100);
        onda.ejecutar(lanzador, null, combate);

        assertFalse(onda.requiereObjetivo());
        assertEquals(100, lanzador.obtenerVidaActual());
        assertEquals(100, aliado.obtenerVidaActual());
        assertEquals(70, enemigoCercano.obtenerVidaActual());
        assertEquals(70, enemigoLejano.obtenerVidaActual());
        assertEquals(0, enemigoDerrotado.obtenerVidaActual());
    }

    @Test
    void Campeon_sin_habilidad_puede_combatir_con_ataques_normales() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon aliado = new Campeon(
                "Aliado", Rareza.COMUN, new Estadisticas(100, 10, 1, 1, 50, 0));
        Campeon enemigo = campeon(
                "Enemigo", 100, 10, 1, 1, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        combate.avanzar();

        assertEquals(Resultado.EN_CURSO, combate.obtenerResultado());
    }

    private Campeon campeon(
            String nombre,
            int vida,
            int danio,
            int rango,
            int cadencia,
            int manaMaximo,
            int manaPorAtaque,
            EstrellaGuardiana estrella,
            Tipo tipo,
            org.ayed.tft.habilidad.Habilidad habilidad) {
        Estadisticas estadisticas =
                new Estadisticas(vida, danio, rango, cadencia, manaMaximo, manaPorAtaque);
        return new Campeon(nombre, Rareza.COMUN, estadisticas, estrella, tipo, habilidad);
    }

    private void avanzar(Combate combate, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            combate.avanzar();
        }
    }

    private boolean contieneEvento(Combate combate, Predicate<EventoCombate> condicion) {
        VectorDinamico<EventoCombate> eventos = combate.obtenerEventosDesde(0);
        boolean encontrado = false;
        for (int i = 0; i < eventos.tamanio(); i++) {
            if (condicion.test(eventos.obtener(i))) {
                encontrado = true;
            }
        }
        return encontrado;
    }
}
