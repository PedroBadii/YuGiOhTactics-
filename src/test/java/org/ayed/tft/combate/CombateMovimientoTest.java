package org.ayed.tft.combate;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.RNGFijo;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.habilidad.HabilidadDanioDirecto;
import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.sinergia.EstrellaGuardiana;
import org.ayed.tft.sinergia.Tipo;
import org.ayed.tft.tablero.Posicion;
import org.ayed.tft.tablero.Tablero;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("entrega3")
class CombateMovimientoTest {
    private static final int FILAS = 8;
    private static final int COLUMNAS = 8;
    private static final int VIDA = 100;
    private static final int DANIO = 10;
    private static final int CADENCIA_RAPIDA = 1;
    private static final int CADENCIA_LENTA = 1_000;
    private static final int RANGO_CUERPO_A_CUERPO = 1;
    private static final int RANGO_DISTANCIA = 2;
    private static final int CICLOS_DE_PRUEBA = 20;
    private static final int VARIACION_DANIO_CERO = 2;

    @Test
    void Debe_rodear_un_obstaculo_moviendose_una_sola_casilla() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon atacante = campeon("Atacante", DANIO, RANGO_CUERPO_A_CUERPO, CADENCIA_RAPIDA);
        tablero.colocar(6, 0, atacante);
        tablero.colocar(5, 0, campeon("Obstaculo", 1, RANGO_CUERPO_A_CUERPO, CADENCIA_LENTA));
        tablero.colocar(0, 0, campeon("Enemigo", 1, RANGO_CUERPO_A_CUERPO, CADENCIA_LENTA));
        Combate combate = new Combate(
                tablero, new RNGFijo(VARIACION_DANIO_CERO), CICLOS_DE_PRUEBA);

        avanzar(combate, 2);

        assertEquals(new Posicion(6, 1), tablero.obtenerPosicion(atacante));
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.Movimiento movimiento
                        && movimiento.campeon() == atacante
                        && movimiento.origen().equals(new Posicion(6, 0))
                        && movimiento.destino().equals(new Posicion(6, 1))));
    }

    @Test
    void Debe_moverse_hasta_entrar_en_rango_y_luego_atacar() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon atacante = campeon("Atacante", DANIO, RANGO_DISTANCIA, CADENCIA_RAPIDA);
        Campeon enemigo = campeon("Enemigo", 1, RANGO_CUERPO_A_CUERPO, CADENCIA_LENTA);
        tablero.colocar(4, 0, atacante);
        tablero.colocar(0, 0, enemigo);
        Combate combate = new Combate(
                tablero, new RNGFijo(VARIACION_DANIO_CERO), CICLOS_DE_PRUEBA);

        avanzar(combate, 2);
        assertEquals(new Posicion(3, 0), tablero.obtenerPosicion(atacante));
        assertEquals(VIDA, enemigo.obtenerVidaActual());

        combate.avanzar();
        assertEquals(new Posicion(2, 0), tablero.obtenerPosicion(atacante));
        assertEquals(VIDA, enemigo.obtenerVidaActual());

        combate.avanzar();
        assertEquals(VIDA - DANIO, enemigo.obtenerVidaActual());
    }

    @Test
    void Debe_atacar_a_un_objetivo_en_diagonal_dentro_del_rango_manhattan() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon atacante = campeon("Atacante", DANIO, RANGO_DISTANCIA, CADENCIA_RAPIDA);
        Campeon enemigo = campeon("Enemigo", 1, RANGO_CUERPO_A_CUERPO, CADENCIA_LENTA);
        tablero.colocar(4, 0, atacante);
        tablero.colocar(3, 1, enemigo);
        Combate combate = new Combate(
                tablero, new RNGFijo(VARIACION_DANIO_CERO), CICLOS_DE_PRUEBA);

        avanzar(combate, 2);

        assertEquals(new Posicion(4, 0), tablero.obtenerPosicion(atacante));
        assertEquals(VIDA - DANIO, enemigo.obtenerVidaActual());
    }

    @Test
    void Debe_esperar_sin_camino_y_avanzar_cuando_se_libera_el_paso() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon atacante = campeon("Atacante", DANIO, RANGO_CUERPO_A_CUERPO, CADENCIA_RAPIDA);
        tablero.colocar(7, 0, atacante);
        tablero.colocar(6, 0, campeon("Bloqueo vertical", 1,
                RANGO_CUERPO_A_CUERPO, CADENCIA_LENTA));
        tablero.colocar(7, 1, campeon("Bloqueo lateral", 1,
                RANGO_CUERPO_A_CUERPO, CADENCIA_LENTA));
        tablero.colocar(0, 0, campeon("Enemigo", 1, RANGO_CUERPO_A_CUERPO, CADENCIA_LENTA));
        Combate combate = new Combate(
                tablero, new RNGFijo(VARIACION_DANIO_CERO), CICLOS_DE_PRUEBA);

        avanzar(combate, 2);

        assertEquals(new Posicion(7, 0), tablero.obtenerPosicion(atacante));

        tablero.mover(6, 0, 6, 1);
        combate.avanzar();

        assertEquals(new Posicion(6, 0), tablero.obtenerPosicion(atacante));
    }

    private Campeon campeon(String nombre, int danio, int rango, int cadencia) {
        return new Campeon(nombre, Rareza.COMUN,
                new Estadisticas(VIDA, danio, rango, cadencia, 50, 0),
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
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
