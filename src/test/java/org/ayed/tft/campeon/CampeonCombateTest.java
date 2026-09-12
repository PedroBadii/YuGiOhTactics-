package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;
import org.ayed.tft.RNGFijo;
import org.ayed.tft.objeto.Componente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega2")
class CampeonCombateTest {
    private static final int VIDA = 100;
    private static final int DANIO = 20;
    private static final int MANA_MAXIMO = 50;
    private static final int MANA_POR_ATAQUE = 10;

    private Campeon atacante;
    private Campeon objetivo;

    private Campeon campeon(String nombre) {
        return new Campeon(nombre, Rareza.COMUN,
                new Estadisticas(VIDA, DANIO, 1, 60, MANA_MAXIMO, MANA_POR_ATAQUE));
    }

    @BeforeEach
    void setUp() {
        atacante = campeon("Garen");
        objetivo = campeon("Darius");
    }

    @Test
    void Campeon_recien_creado_debe_estar_vivo_con_la_vida_completa_y_sin_mana() {
        assertEquals(VIDA, atacante.obtenerVidaActual());
        assertTrue(atacante.estaVivo());
        assertEquals(0, atacante.obtenerMana());
    }

    @Test
    void La_vida_maxima_debe_seguir_a_las_estrellas() {
        atacante.subirEstrella();

        assertEquals(VIDA * 2, atacante.obtenerVidaActual(),
                "Al subir de estrella el campeón queda con la vida completa.");
    }

    @Test
    void Recibir_danio_debe_descontar_exactamente_ese_danio() {
        atacante.recibirDanio(30);

        assertEquals(VIDA - 30, atacante.obtenerVidaActual());
        assertTrue(atacante.estaVivo());
    }

    @Test
    void La_vida_no_debe_quedar_por_debajo_de_cero() {
        assertTrue(atacante.estaVivo(), "Arranca vivo.");

        atacante.recibirDanio(VIDA * 10);

        assertEquals(0, atacante.obtenerVidaActual());
        assertFalse(atacante.estaVivo());
    }

    @Test
    void Recibir_un_danio_negativo_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> atacante.recibirDanio(-1));
    }

    @Test
    void Atacar_debe_descontar_vida_al_objetivo() {
        atacante.atacar(objetivo, new RNGFijo());

        assertTrue(objetivo.obtenerVidaActual() < VIDA, "El objetivo tiene que perder vida.");
        assertEquals(VIDA, atacante.obtenerVidaActual(), "El atacante no se daña a sí mismo.");
    }

    @Test
    void Atacar_debe_dar_mana_al_atacante_y_no_al_objetivo() {
        atacante.atacar(objetivo, new RNGFijo());

        assertEquals(MANA_POR_ATAQUE, atacante.obtenerMana());
        assertEquals(0, objetivo.obtenerMana());
    }

    @Test
    void Atacar_debe_usar_la_fuente_de_aleatoriedad_recibida() {
        RNGFijo rng = new RNGFijo();

        atacante.atacar(objetivo, rng);

        assertTrue(rng.llamadas() > 0,
                "La variación del daño tiene que salir del RNG inyectado, no de un generador propio.");
    }

    @Test
    void Atacar_con_argumentos_nulos_debe_fallar() {
        assertThrows(IllegalArgumentException.class, () -> atacante.atacar(null, new RNGFijo()));
        assertThrows(IllegalArgumentException.class, () -> atacante.atacar(objetivo, null));
    }

    @Test
    void Un_campeon_derrotado_no_debe_poder_atacar() {
        atacante.recibirDanio(VIDA);

        assertThrows(IllegalStateException.class, () -> atacante.atacar(objetivo, new RNGFijo()));
    }

    @Test
    void Reiniciar_debe_devolver_la_vida_completa_y_el_mana_a_cero() {
        atacante.recibirDanio(60);
        atacante.atacar(objetivo, new RNGFijo());

        atacante.reiniciar();

        assertEquals(VIDA, atacante.obtenerVidaActual());
        assertEquals(0, atacante.obtenerMana());
        assertTrue(atacante.estaVivo());
    }

    @Test
    void Reiniciar_debe_revivir_a_un_campeon_derrotado() {
        atacante.recibirDanio(VIDA);

        atacante.reiniciar();

        assertTrue(atacante.estaVivo());
        assertEquals(VIDA, atacante.obtenerVidaActual());
    }

    @Test
    void Reiniciar_no_debe_tocar_las_estrellas_ni_los_objetos() {
        atacante.subirEstrella();
        atacante.equipar(new Componente("Espada", Estadistica.DANIO, 15));
        atacante.recibirDanio(50);

        atacante.reiniciar();

        assertEquals(2, atacante.obtenerEstrellas());
        assertEquals(1, atacante.obtenerCantidadObjetos());
        assertEquals(VIDA * 2, atacante.obtenerVidaActual());
        assertEquals(DANIO * 2 + 15, atacante.obtenerEstadistica(Estadistica.DANIO));
    }
}
