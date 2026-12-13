package org.ayed.interfaz;

import org.ayed.aplicacion.EventoCombateAplicacion;
import org.ayed.aplicacion.ResultadoCombateAplicacion;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("entrega3")
class FormateadorEventosTest {
    @Test
    void Describe_movimiento_y_camino_bloqueado() {
        String movimiento = FormateadorEventos.formatear(
                new EventoCombateAplicacion.Movimiento(
                        3,
                        "Atacante",
                        new EventoCombateAplicacion.Posicion(6, 0),
                        new EventoCombateAplicacion.Posicion(6, 1),
                        "Enemigo",
                        -1,
                        -1));
        String sinCamino = FormateadorEventos.formatear(
                new EventoCombateAplicacion.SinCamino(
                        4, "Atacante", "Enemigo", -1, -1));

        assertEquals(
                "Ciclo 3: Atacante se mueve de (6, 0) a (6, 1) para acercarse a Enemigo.",
                movimiento);
        assertEquals(
                "Ciclo 4: Atacante no puede llegar a Enemigo; no hay camino transitable.",
                sinCamino);
    }

    @Test
    void Describe_cambios_de_mana_y_contribuciones_de_sinergia() {
        String mana = FormateadorEventos.formatear(new EventoCombateAplicacion.CambioMana(
                2,
                "Atacante",
                -1,
                "AL_LANZAR_HABILIDAD",
                "DANIO_DIRECTO",
                0,
                10,
                -1));
        String contribucion = FormateadorEventos.formatear(
                new EventoCombateAplicacion.ContribucionSinergia(
                        "Atacante",
                        "Guerrero",
                        "DANIO",
                        2,
                        "DANIO_ATAQUE_CONTRA",
                        "Atacante",
                        0,
                        -1,
                        -1));

        assertEquals(
                "Ciclo 2: Atacante pierde 1 de maná al lanzar Daño directo (0/10).",
                mana);
        assertEquals(
                "Sinergia Guerrero aporta +2 DANIO a Atacante en el ataque contra Atacante.",
                contribucion);
    }

    @Test
    void Describe_victoria_forzada_derrota_y_resultado() {
        String victoria = FormateadorEventos.formatear(
                new EventoCombateAplicacion.VictoriaForzada("Exodia", true, -1));
        String derrota = FormateadorEventos.formatear(
                new EventoCombateAplicacion.Derrota(5, "Exodia", -1));
        String resultado = FormateadorEventos.formatear(
                new EventoCombateAplicacion.ResultadoCombate(
                        ResultadoCombateAplicacion.GANAN_ENEMIGOS));

        assertEquals(
                "La habilidad de Exodia fuerza la victoria de los aliados.",
                victoria);
        assertEquals("Ciclo 5: Exodia fue derrotado.", derrota);
        assertEquals("Derrota. La partida terminó.", resultado);
    }
}
