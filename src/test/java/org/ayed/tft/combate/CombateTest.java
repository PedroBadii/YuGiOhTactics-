package org.ayed.tft.combate;

import org.ayed.tft.RNGFijo;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.habilidad.HabilidadDanioDirecto;
import org.ayed.tft.sinergia.EstrellaGuardiana;
import org.ayed.tft.sinergia.Tipo;
import org.ayed.tft.tablero.Tablero;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega2")
class CombateTest {
    private static final int FILAS = 8;
    private static final int COLUMNAS = 8;
    private static final int FILA_ENEMIGA = 0;
    private static final int FILA_ALIADA = FILAS / 2;
    private static final int CICLOS_DE_SOBRA = 100_000;

    private Tablero tablero;

    /** Un campeón que pega fuerte y seguido. */
    private Campeon fuerte(String nombre) {
        return new Campeon(nombre, Rareza.COMUN, new Estadisticas(100, 1_000, 1, 1, 50, 10),
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
    }

    /** Un campeón que aguanta mucho y pega poco y lento. */
    private Campeon debil(String nombre) {
        return new Campeon(nombre, Rareza.COMUN,
                new Estadisticas(1_000_000, 1, 1, 1_000, 50, 10),
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
    }

    private Resultado resolver(Combate combate) {
        for (int i = 0; i < CICLOS_DE_SOBRA && combate.obtenerResultado() == Resultado.EN_CURSO; i++) {
            combate.avanzar();
        }
        return combate.obtenerResultado();
    }

    @BeforeEach
    void setUp() {
        tablero = new Tablero(FILAS, COLUMNAS);
    }

    @Test
    void Un_combate_recien_armado_debe_estar_en_curso() {
        tablero.colocar(FILA_ALIADA, 0, fuerte("Aliado"));
        tablero.colocar(FILA_ENEMIGA, 0, fuerte("Enemigo"));

        assertEquals(Resultado.EN_CURSO, new Combate(tablero, new RNGFijo(), CICLOS_DE_SOBRA).obtenerResultado());
    }

    @Test
    void Constructor_con_argumentos_invalidos_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> new Combate(null, new RNGFijo(), 10));
        assertThrows(IllegalArgumentException.class, () -> new Combate(tablero, null, 10));
        assertThrows(IllegalArgumentException.class, () -> new Combate(tablero, new RNGFijo(), 0));
        assertThrows(IllegalArgumentException.class, () -> new Combate(tablero, new RNGFijo(), -1));
    }

    @Test
    void El_combate_debe_reiniciar_a_todos_los_campeones() {
        Campeon aliado = fuerte("Aliado");
        Campeon enemigo = fuerte("Enemigo");
        aliado.recibirDanio(aliado.obtenerVidaActual());
        enemigo.recibirDanio(50);
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        new Combate(tablero, new RNGFijo(), CICLOS_DE_SOBRA);

        assertTrue(aliado.estaVivo(), "El desgaste de un combate anterior no se arrastra.");
        assertEquals(100, aliado.obtenerVidaActual());
        assertEquals(100, enemigo.obtenerVidaActual());
    }

    @Test
    void Deben_ganar_los_aliados_si_los_enemigos_no_aguantan() {
        tablero.colocar(FILA_ALIADA, 0, fuerte("Aliado"));
        tablero.colocar(FILA_ENEMIGA, 0, debil("Enemigo"));

        assertEquals(Resultado.GANAN_ALIADOS, resolver(new Combate(tablero, new RNGFijo(), CICLOS_DE_SOBRA)));
    }

    @Test
    void Deben_ganar_los_enemigos_si_los_aliados_no_aguantan() {
        tablero.colocar(FILA_ALIADA, 0, debil("Aliado"));
        tablero.colocar(FILA_ENEMIGA, 0, fuerte("Enemigo"));

        assertEquals(Resultado.GANAN_ENEMIGOS, resolver(new Combate(tablero, new RNGFijo(), CICLOS_DE_SOBRA)));
    }

    @Test
    void El_bando_ganador_debe_conservar_campeones_vivos() {
        Campeon aliado = fuerte("Aliado");
        tablero.colocar(FILA_ALIADA, 0, aliado);
        Campeon enemigo = debil("Enemigo");
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        resolver(new Combate(tablero, new RNGFijo(), CICLOS_DE_SOBRA));

        assertFalse(enemigo.estaVivo(), "El bando perdedor se queda sin campeones vivos.");
        assertTrue(aliado.estaVivo());
    }

    @Test
    void Deben_empatar_si_se_agotan_los_ciclos() {
        tablero.colocar(FILA_ALIADA, 0, debil("Aliado"));
        tablero.colocar(FILA_ENEMIGA, 0, debil("Enemigo"));

        Combate combate = new Combate(tablero, new RNGFijo(), 5);
        for (int i = 0; i < 5; i++) {
            combate.avanzar();
        }

        assertEquals(Resultado.EMPATE, combate.obtenerResultado());
    }

    @Test
    void Avanzar_un_combate_terminado_no_debe_cambiar_el_resultado() {
        tablero.colocar(FILA_ALIADA, 0, fuerte("Aliado"));
        tablero.colocar(FILA_ENEMIGA, 0, debil("Enemigo"));
        Combate combate = new Combate(tablero, new RNGFijo(), CICLOS_DE_SOBRA);
        assertEquals(Resultado.GANAN_ALIADOS, resolver(combate));

        combate.avanzar();
        combate.avanzar();

        assertEquals(Resultado.GANAN_ALIADOS, combate.obtenerResultado());
    }

    @Test
    void Un_campeon_con_menos_cadencia_debe_actuar_mas_seguido() {
        Campeon veloz = new Campeon("Veloz", Rareza.COMUN,
                new Estadisticas(1_000_000, 1, 1, 1, 1_000_000, 1),
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
        Campeon lento = new Campeon("Lento", Rareza.COMUN,
                new Estadisticas(1_000_000, 1, 1, 500, 1_000_000, 1),
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, veloz);
        tablero.colocar(FILA_ENEMIGA, 0, lento);

        Combate combate = new Combate(tablero, new RNGFijo(), 1_000);
        for (int i = 0; i < 1_000; i++) {
            combate.avanzar();
        }

        assertTrue(veloz.obtenerMana() > lento.obtenerMana(),
                "Con cadencia menor se actúa más veces, y cada acción da maná.");
    }

    @Test
    void Un_combate_debe_avanzar_descontando_vida() {
        Campeon aliado = debil("Aliado");
        Campeon enemigo = new Campeon("Enemigo", Rareza.COMUN,
                new Estadisticas(1_000_000, 100, 1, 1, 50, 10),
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(), 1_000);
        int vidaInicial = aliado.obtenerVidaActual();
        for (int i = 0; i < 1_000; i++) {
            combate.avanzar();
        }

        assertTrue(aliado.obtenerVidaActual() < vidaInicial, "Los campeones se atacan mientras el combate avanza.");
    }
}
