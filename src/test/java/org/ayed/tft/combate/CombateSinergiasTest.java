package org.ayed.tft.combate;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.RNGFijo;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.Estadistica;
import org.ayed.tft.habilidad.HabilidadDanioDirecto;
import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.combate.evento.MotivoContribucion;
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
class CombateSinergiasTest {
    private static final int FILAS = 8;
    private static final int COLUMNAS = 8;
    private static final int FILA_ALIADA = 4;
    private static final int FILA_ENEMIGA = 3;
    private static final int CICLOS = 100;

    @Test
    void Tipo_Dios_aumenta_la_vida_de_todo_el_bando_sin_acumularse() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon diosA = campeon("Dios A", 100, 10, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.DIOS);
        Campeon diosB = campeon("Dios B", 100, 10, 1, 100, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.DIOS);
        Campeon aliado = campeon("Aliado", 100, 10, 1, 100, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.OSCURO);
        Campeon enemigo = campeon("Enemigo", 100, 10, 1, 100, 50, 0,
                EstrellaGuardiana.MERCURIO, Tipo.LUZ);
        tablero.colocar(FILA_ALIADA, 0, diosA);
        tablero.colocar(FILA_ALIADA, 1, diosB);
        tablero.colocar(FILA_ALIADA, 2, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);

        assertEquals(115, diosA.obtenerVidaActual());
        assertEquals(115, diosB.obtenerVidaActual());
        assertEquals(115, aliado.obtenerVidaActual());
        assertEquals(100, enemigo.obtenerVidaActual());
        assertEquals(115, combate.obtenerEstadisticaEfectiva(aliado, Estadistica.VIDA));
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.ContribucionSinergia contribucion
                        && contribucion.sinergia().obtenerNombre().equals("Dios")
                        && contribucion.estadistica() == Estadistica.VIDA
                        && contribucion.bonificacion() == 15
                        && contribucion.campeon() == diosA));

        diosA.recibirDanio(diosA.obtenerVidaActual());
        assertEquals(115, combate.obtenerEstadisticaEfectiva(aliado, Estadistica.VIDA));

        aliado.recibirDanio(20);
        new Combate(tablero, new RNGFijo(2), CICLOS);
        assertEquals(115, aliado.obtenerVidaActual());
    }

    @Test
    void Suma_el_bonus_de_Guerrero_y_de_Estrella_solo_contra_su_debilidad() {
        int vidaDebil = recibirUnAtaqueContra(EstrellaGuardiana.LUNA);
        int vidaNoDebil = recibirUnAtaqueContra(EstrellaGuardiana.VENUS);

        assertEquals(986, vidaDebil);
        assertEquals(988, vidaNoDebil);
    }

    @Test
    void Luz_bonifica_el_mana_por_ataque_de_todo_el_bando() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon atacante = campeon("Atacante", 100, 10, 1, 1, 50, 0,
                EstrellaGuardiana.MERCURIO, Tipo.DIOS);
        Campeon luzA = campeon("Luz A", 100, 10, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.LUZ);
        Campeon luzB = campeon("Luz B", 100, 10, 1, 100, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.LUZ);
        Campeon enemigo = campeon("Enemigo", 1_000, 10, 1, 100, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.OSCURO);
        tablero.colocar(FILA_ALIADA, 0, atacante);
        tablero.colocar(FILA_ALIADA, 2, luzA);
        tablero.colocar(FILA_ALIADA + 1, 2, luzB);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);
        avanzar(combate, 2);
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.ContribucionSinergia contribucion
                        && contribucion.sinergia().obtenerNombre().equals("Luz")
                        && contribucion.estadistica() == Estadistica.MANA_POR_ATAQUE
                        && contribucion.bonificacion() == 1));

        assertEquals(1, atacante.obtenerMana());
        assertEquals(1, combate.obtenerEstadisticaEfectiva(atacante, Estadistica.MANA_POR_ATAQUE));
        assertEquals(1, combate.obtenerEstadisticaEfectiva(luzA, Estadistica.MANA_POR_ATAQUE));
    }

    @Test
    void Oscuro_y_Dragon_aplican_los_limites_inferiores_de_sus_estadisticas() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon oscuroA = campeon("Oscuro A", 100, 1, 1, 100, 1, 0,
                EstrellaGuardiana.SOL, Tipo.OSCURO);
        Campeon oscuroB = campeon("Oscuro B", 100, 1, 1, 100, 1, 0,
                EstrellaGuardiana.LUNA, Tipo.OSCURO);
        Campeon dragonA = campeon("Dragon A", 100, 1, 1, 3, 50, 1,
                EstrellaGuardiana.VENUS, Tipo.DRAGON);
        Campeon dragonB = campeon("Dragon B", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.MERCURIO, Tipo.DRAGON);
        Campeon enemigo = campeon("Enemigo", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO);
        tablero.colocar(FILA_ALIADA, 0, oscuroA);
        tablero.colocar(FILA_ALIADA, 1, oscuroB);
        tablero.colocar(FILA_ALIADA, 2, dragonA);
        tablero.colocar(FILA_ALIADA + 1, 2, dragonB);
        tablero.colocar(FILA_ENEMIGA, 2, enemigo);

        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);

        assertEquals(1, combate.obtenerEstadisticaEfectiva(oscuroA, Estadistica.MANA_MAXIMO));
        assertEquals(48, combate.obtenerEstadisticaEfectiva(dragonA, Estadistica.MANA_MAXIMO));
        assertEquals(1, combate.obtenerEstadisticaEfectiva(dragonA, Estadistica.CADENCIA));
        avanzar(combate, 2);
        assertEquals(1, dragonA.obtenerMana());
    }

    @Test
    void Rechaza_consultas_de_estadisticas_para_campeones_ajenos_al_combate() {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon aliado = campeon("Aliado", 100, 10, 1, 1, 50, 0,
                EstrellaGuardiana.SOL, Tipo.DIOS);
        Campeon enemigo = campeon("Enemigo", 100, 10, 1, 1, 50, 0,
                EstrellaGuardiana.LUNA, Tipo.OSCURO);
        Campeon ajeno = campeon("Ajeno", 100, 10, 1, 1, 50, 0,
                EstrellaGuardiana.VENUS, Tipo.GUERRERO);
        tablero.colocar(FILA_ALIADA, 0, aliado);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);
        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);

        assertThrows(IllegalArgumentException.class,
                () -> combate.obtenerEstadisticaEfectiva(ajeno, Estadistica.VIDA));
        assertThrows(IllegalArgumentException.class,
                () -> combate.obtenerEstadisticaEfectiva(aliado, null));
    }

    private int recibirUnAtaqueContra(EstrellaGuardiana estrellaObjetivo) {
        Tablero tablero = new Tablero(FILAS, COLUMNAS);
        Campeon atacante = campeon("Atacante", 100, 10, 1, 1, 50, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO);
        Campeon aliadoApoyo = campeon("Apoyo", 100, 1, 1, 100, 50, 0,
                EstrellaGuardiana.SOL, Tipo.GUERRERO);
        Campeon enemigo = campeon("Enemigo", 1_000, 1, 1, 100, 50, 0,
                estrellaObjetivo, Tipo.DIOS);
        tablero.colocar(FILA_ALIADA, 0, atacante);
        tablero.colocar(FILA_ALIADA, 2, aliadoApoyo);
        tablero.colocar(FILA_ENEMIGA, 0, enemigo);
        Combate combate = new Combate(tablero, new RNGFijo(2), CICLOS);

        avanzar(combate, 2);
        assertTrue(contieneEvento(combate,
                evento -> evento instanceof EventoCombate.ContribucionSinergia contribucion
                        && contribucion.sinergia().obtenerNombre().equals("Guerrero")
                        && contribucion.estadistica() == Estadistica.DANIO
                        && contribucion.bonificacion() == 2
                        && contribucion.motivo() == MotivoContribucion.DANIO_ATAQUE_CONTRA));
        if (estrellaObjetivo == EstrellaGuardiana.LUNA) {
            assertTrue(contieneEvento(combate,
                    evento -> evento instanceof EventoCombate.ContribucionSinergia contribucion
                            && contribucion.sinergia().obtenerNombre().equals("Sol")
                            && contribucion.estadistica() == Estadistica.DANIO
                            && contribucion.bonificacion() == 2
                            && contribucion.motivo()
                                    == MotivoContribucion.DANIO_CONTRA_OBJETIVO));
        } else {
            assertFalse(contieneEvento(combate,
                    evento -> evento instanceof EventoCombate.ContribucionSinergia contribucion
                            && contribucion.sinergia().obtenerNombre().equals("Sol")
                            && contribucion.estadistica() == Estadistica.DANIO
                            && contribucion.bonificacion() == 2
                            && contribucion.motivo()
                                    == MotivoContribucion.DANIO_CONTRA_OBJETIVO));
        }

        return enemigo.obtenerVidaActual();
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
            Tipo tipo) {
        Estadisticas estadisticas =
                new Estadisticas(vida, danio, rango, cadencia, manaMaximo, manaPorAtaque);
        return new Campeon(
                nombre,
                Rareza.COMUN,
                estadisticas,
                estrella,
                tipo,
                new HabilidadDanioDirecto(1));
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
