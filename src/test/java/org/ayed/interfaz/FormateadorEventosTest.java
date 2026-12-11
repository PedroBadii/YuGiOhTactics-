package org.ayed.interfaz;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.combate.evento.MotivoContribucion;
import org.ayed.tft.combate.evento.MotivoMana;
import org.ayed.tft.habilidad.TipoHabilidad;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.sinergia.Tipo;
import org.ayed.tft.tablero.Posicion;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("entrega3")
class FormateadorEventosTest {
    @Test
    void Describe_movimiento_y_camino_bloqueado() {
        Campeon campeon = campeon("Atacante");
        Campeon objetivo = campeon("Enemigo");

        String movimiento = FormateadorEventos.formatear(new EventoCombate.Movimiento(
                3, campeon, new Posicion(6, 0), new Posicion(6, 1), objetivo));
        String sinCamino = FormateadorEventos.formatear(
                new EventoCombate.SinCamino(4, campeon, objetivo));

        assertEquals(
                "Ciclo 3: Atacante se mueve de (6, 0) a (6, 1) para acercarse a Enemigo.",
                movimiento);
        assertEquals(
                "Ciclo 4: Atacante no puede llegar a Enemigo; no hay camino transitable.",
                sinCamino);
    }

    @Test
    void Describe_cambios_de_mana_y_contribuciones_de_sinergia() {
        Campeon campeon = campeon("Atacante");
        SinergiaActiva sinergia = new SinergiaActiva(Tipo.GUERRERO, 2, 2);

        String mana = FormateadorEventos.formatear(new EventoCombate.CambioMana(
                2,
                campeon,
                -1,
                MotivoMana.AL_LANZAR_HABILIDAD,
                TipoHabilidad.DANIO_DIRECTO,
                0,
                10));
        String contribucion = FormateadorEventos.formatear(
                new EventoCombate.ContribucionSinergia(
                        campeon,
                        sinergia,
                        Estadistica.DANIO,
                        2,
                        MotivoContribucion.DANIO_ATAQUE_CONTRA,
                        campeon,
                        0));

        assertEquals(
                "Ciclo 2: Atacante pierde 1 de maná al lanzar Daño directo (0/10).",
                mana);
        assertEquals(
                "Sinergia Guerrero aporta +2 DANIO a Atacante en el ataque contra Atacante.",
                contribucion);
    }

    @Test
    void Describe_victoria_forzada_derrota_y_resultado() {
        Campeon campeon = campeon("Exodia");

        String victoria = FormateadorEventos.formatear(
                new EventoCombate.VictoriaForzada(campeon, true));
        String derrota = FormateadorEventos.formatear(
                new EventoCombate.Derrota(5, campeon));
        String resultado = FormateadorEventos.formatear(
                new EventoCombate.ResultadoCombate(Resultado.GANAN_ENEMIGOS));

        assertEquals(
                "La habilidad de Exodia fuerza la victoria de los aliados.",
                victoria);
        assertEquals("Ciclo 5: Exodia fue derrotado.", derrota);
        assertEquals("Derrota. La partida terminó.", resultado);
    }

    private Campeon campeon(String nombre) {
        return new Campeon(
                nombre,
                Rareza.COMUN,
                new Estadisticas(100, 10, 1, 1, 50, 0));
    }
}
