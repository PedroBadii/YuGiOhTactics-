package org.ayed.tft.combate;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tablero.Tablero;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("entrega3")
class CombateBandoObjetivoTest {
    private static final int FILAS = 8;
    private static final int COLUMNAS = 8;
    private static final int FILA_ENEMIGA = 0;
    private static final int FILA_SEGUNDO_ENEMIGO = 1;
    private static final int FILA_TERCER_ENEMIGO = 2;
    private static final int FILA_ALIADA = FILAS / 2;
    private static final int VIDA = 100;
    private static final int DANIO_BAJO = 1;
    private static final int DANIO_ALTO = 200;
    private static final int CADENCIA_RAPIDA = 1;
    private static final int CADENCIA_LENTA = 1_000;
    private static final int CICLOS_DE_PRUEBA = 10;

    @Test
    void Debe_conservar_el_bando_original_al_mover_un_campeon_a_la_otra_mitad() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon aliado = campeon("Aliado", VIDA, DANIO_BAJO, CADENCIA_LENTA);
        Campeon enemigo = campeon("Enemigo", VIDA, DANIO_BAJO, CADENCIA_LENTA);
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);
        Combate combate = new Combate(tablero, new RNGDeObjetivos(), CICLOS_DE_PRUEBA);

        tablero.mover(FILA_ENEMIGA, 0, FILA_ALIADA, 1);

        assertEquals(Resultado.EN_CURSO, combate.obtenerResultado());
        enemigo.recibirDanio(enemigo.obtenerVidaActual());
        assertEquals(Resultado.GANAN_ALIADOS, combate.obtenerResultado());
    }

    @Test
    void Debe_conservar_el_objetivo_mientras_siga_vivo() {
        Tablero tablero = tableroConTresEnemigos(campeon("Aliado", VIDA, 10, CADENCIA_RAPIDA));
        Campeon primerEnemigo = tablero.obtener(FILA_ENEMIGA, 0);
        Campeon segundoEnemigo = tablero.obtener(FILA_SEGUNDO_ENEMIGO, 0);
        Campeon tercerEnemigo = tablero.obtener(FILA_TERCER_ENEMIGO, 0);
        RNGDeObjetivos rng = new RNGDeObjetivos();
        Combate combate = new Combate(tablero, rng, CICLOS_DE_PRUEBA);

        avanzar(combate, 3);

        assertEquals(80, primerEnemigo.obtenerVidaActual());
        assertEquals(VIDA, segundoEnemigo.obtenerVidaActual());
        assertEquals(VIDA, tercerEnemigo.obtenerVidaActual());
        assertEquals(1, rng.cantidadSelecciones());
    }

    @Test
    void No_debe_elegir_otro_objetivo_antes_de_la_integracion_del_punto_siguiente() {
        Tablero tablero = tableroConTresEnemigos(campeon("Aliado", VIDA, DANIO_ALTO, CADENCIA_RAPIDA));
        Campeon segundoEnemigo = tablero.obtener(FILA_SEGUNDO_ENEMIGO, 0);
        Campeon tercerEnemigo = tablero.obtener(FILA_TERCER_ENEMIGO, 0);
        RNGDeObjetivos rng = new RNGDeObjetivos();
        Combate combate = new Combate(tablero, rng, CICLOS_DE_PRUEBA);

        avanzar(combate, 6);

        assertEquals(VIDA, segundoEnemigo.obtenerVidaActual());
        assertEquals(VIDA, tercerEnemigo.obtenerVidaActual());
        assertEquals(1, rng.cantidadSelecciones());
        assertEquals(Resultado.EN_CURSO, combate.obtenerResultado());
    }

    private Tablero tableroConTresEnemigos(Campeon aliado) {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, campeon("Enemigo 1", VIDA, DANIO_BAJO, CADENCIA_LENTA));
        tablero.colocar(FILA_SEGUNDO_ENEMIGO, 0,
                campeon("Enemigo 2", VIDA, DANIO_BAJO, CADENCIA_LENTA));
        tablero.colocar(FILA_TERCER_ENEMIGO, 0,
                campeon("Enemigo 3", VIDA, DANIO_BAJO, CADENCIA_LENTA));
        return tablero;
    }

    private Campeon campeon(String nombre, int vida, int danio, int cadencia) {
        return new Campeon(nombre, Rareza.COMUN,
                new Estadisticas(vida, danio, 1, cadencia, 50, 0));
    }

    private void avanzar(Combate combate, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            combate.avanzar();
        }
    }

    private static class RNGDeObjetivos implements RNG {
        private int cantidadSelecciones;

        @Override
        public int entero(int desde, int hasta) {
            int valor = 0;
            if (desde == 0 && hasta == 3) {
                valor = cantidadSelecciones;
                if (valor > 1) {
                    valor = 1;
                }
                cantidadSelecciones++;
            }
            return valor;
        }

        private int cantidadSelecciones() {
            return cantidadSelecciones;
        }
    }
}
