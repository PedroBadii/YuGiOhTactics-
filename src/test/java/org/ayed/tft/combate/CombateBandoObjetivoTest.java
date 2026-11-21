package org.ayed.tft.combate;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.RNGFijo;
import org.ayed.tft.habilidad.HabilidadDanioDirecto;
import org.ayed.tft.sinergia.EstrellaGuardiana;
import org.ayed.tft.sinergia.Tipo;
import org.ayed.tft.tablero.Tablero;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Tag("entrega3")
class CombateBandoObjetivoTest {
    private static final int FILAS = 8;
    private static final int COLUMNAS = 8;
    private static final int FILA_ENEMIGA = 0;
    private static final int FILA_ENEMIGO_CERCANO = 3;
    private static final int FILA_ALIADA = FILAS / 2;
    private static final int COLUMNA_CERO = 0;
    private static final int COLUMNA_UNO = 1;
    private static final int VIDA = 100;
    private static final int DANIO_BAJO = 1;
    private static final int DANIO_ALTO = 200;
    private static final int CADENCIA_RAPIDA = 1;
    private static final int CADENCIA_LENTA = 1_000;
    private static final int CICLOS_DE_PRUEBA = 10;
    private static final int RANGO_CUERPO_A_CUERPO = 1;
    private static final int VARIACION_DANIO_CERO = 2;

    @Test
    void Debe_conservar_el_bando_original_al_mover_un_campeon_a_la_otra_mitad() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon aliado = campeon("Aliado", VIDA, DANIO_BAJO, CADENCIA_LENTA);
        Campeon enemigo = campeon("Enemigo", VIDA, DANIO_BAJO, CADENCIA_LENTA);
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);
        Combate combate = new Combate(tablero, new RNGFijo(VARIACION_DANIO_CERO), CICLOS_DE_PRUEBA);

        tablero.mover(FILA_ENEMIGA, 0, FILA_ALIADA, 1);

        assertEquals(Resultado.EN_CURSO, combate.obtenerResultado());
        enemigo.recibirDanio(enemigo.obtenerVidaActual());
        assertEquals(Resultado.GANAN_ALIADOS, combate.obtenerResultado());
    }

    @Test
    void Debe_elegir_el_enemigo_mas_cercano_y_conservarlo_mientras_siga_vivo() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon aliado = campeon("Aliado", VIDA, 10, CADENCIA_RAPIDA);
        Campeon objetivoCercano =
                campeon("Enemigo cercano", VIDA, DANIO_BAJO, CADENCIA_LENTA);
        Campeon otroEnemigo = campeon("Otro enemigo", VIDA, DANIO_BAJO, CADENCIA_LENTA);
        tablero.colocar(FILA_ALIADA, COLUMNA_CERO, aliado);
        tablero.colocar(FILA_ENEMIGO_CERCANO, COLUMNA_UNO, objetivoCercano);
        tablero.colocar(FILA_ENEMIGA, COLUMNA_CERO, otroEnemigo);
        Combate combate = new Combate(
                tablero, new RNGFijo(VARIACION_DANIO_CERO), CICLOS_DE_PRUEBA);

        avanzar(combate, 2);
        tablero.mover(FILA_ENEMIGA, COLUMNA_CERO, FILA_ALIADA, COLUMNA_CERO);
        combate.avanzar();

        assertEquals(90, objetivoCercano.obtenerVidaActual());
        assertEquals(VIDA, otroEnemigo.obtenerVidaActual());
    }

    @Test
    void Debe_elegir_otro_objetivo_cuando_el_actual_muere() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon aliado = campeon("Aliado", VIDA, DANIO_ALTO, CADENCIA_RAPIDA);
        Campeon objetivoCercano =
                campeon("Enemigo cercano", VIDA, DANIO_BAJO, CADENCIA_LENTA);
        Campeon otroEnemigo = campeon("Otro enemigo", VIDA, DANIO_BAJO, CADENCIA_LENTA);
        tablero.colocar(FILA_ALIADA, COLUMNA_CERO, aliado);
        tablero.colocar(FILA_ENEMIGO_CERCANO, COLUMNA_UNO, objetivoCercano);
        tablero.colocar(FILA_ENEMIGA, COLUMNA_CERO, otroEnemigo);
        Combate combate = new Combate(
                tablero, new RNGFijo(VARIACION_DANIO_CERO), CICLOS_DE_PRUEBA);

        avanzar(combate, 3);
        tablero.mover(FILA_ENEMIGA, COLUMNA_CERO, FILA_ALIADA, COLUMNA_CERO);
        combate.avanzar();

        assertFalse(objetivoCercano.estaVivo());
        assertFalse(otroEnemigo.estaVivo());
        assertEquals(Resultado.GANAN_ALIADOS, combate.obtenerResultado());
    }

    private Campeon campeon(String nombre, int vida, int danio, int cadencia) {
        return new Campeon(nombre, Rareza.COMUN,
                new Estadisticas(vida, danio, 1, cadencia, 50, 0),
                EstrellaGuardiana.SOL, Tipo.GUERRERO, new HabilidadDanioDirecto(1));
    }

    private void avanzar(Combate combate, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            combate.avanzar();
        }
    }

}
