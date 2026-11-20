package org.ayed.tft.sinergia;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("entrega3")
class CalculadoraSinergiasTest {
    private final CalculadoraSinergias calculadora = new CalculadoraSinergias();

    @Test
    void No_activa_ningun_rasgo_con_un_solo_campeon() {
        VectorDinamico<Campeon> campeones = new VectorDinamico<>();
        campeones.agregar(campeon("A", EstrellaGuardiana.SOL, Tipo.DIOS));

        assertEquals(0, calculadora.calcular(campeones).tamanio());
    }

    @Test
    void Cuenta_nombres_unicos_aunque_las_copias_tengan_distintas_estrellas() {
        Campeon original = campeon("A", EstrellaGuardiana.SOL, Tipo.GUERRERO);
        Campeon copia = new Campeon(original);
        copia.subirEstrella();

        VectorDinamico<Campeon> campeones = new VectorDinamico<>();
        campeones.agregar(original);
        campeones.agregar(copia);
        campeones.agregar(campeon("B", EstrellaGuardiana.SOL, Tipo.GUERRERO));

        VectorDinamico<SinergiaActiva> activas = calculadora.calcular(campeones);

        assertEquals(2, activas.tamanio());
        assertEquals(2, activas.obtener(0).obtenerCantidadCampeones());
        assertEquals(2, activas.obtener(1).obtenerCantidadCampeones());
    }

    @Test
    void Usa_el_nivel_mas_alto_alcanzado_para_obtener_el_bonus() {
        VectorDinamico<Campeon> campeones = new VectorDinamico<>();
        for (int i = 0; i < 5; i++) {
            campeones.agregar(campeon("Dios" + i, EstrellaGuardiana.LUNA, Tipo.DIOS));
        }

        VectorDinamico<SinergiaActiva> activas = calculadora.calcular(campeones);

        SinergiaActiva dioses = activas.obtener(1);
        assertEquals(Tipo.DIOS, dioses.obtenerSinergia());
        assertEquals(5, dioses.obtenerCantidadCampeones());
        assertEquals(4, dioses.obtenerNivel());
        assertEquals(35, dioses.obtenerBonificacion());
    }

    @Test
    void Ordena_las_activaciones_por_cantidad_de_campeones() {
        VectorDinamico<Campeon> campeones = new VectorDinamico<>();
        campeones.agregar(campeon("A", EstrellaGuardiana.SOL, Tipo.GUERRERO));
        campeones.agregar(campeon("B", EstrellaGuardiana.SOL, Tipo.GUERRERO));
        campeones.agregar(campeon("C", EstrellaGuardiana.SOL, Tipo.DIOS));
        campeones.agregar(campeon("D", EstrellaGuardiana.SOL, Tipo.DIOS));
        campeones.agregar(campeon("E", EstrellaGuardiana.LUNA, Tipo.DIOS));

        VectorDinamico<SinergiaActiva> activas = calculadora.calcular(campeones);

        assertEquals(3, activas.tamanio());
        assertEquals(EstrellaGuardiana.SOL, activas.obtener(0).obtenerSinergia());
        assertEquals(4, activas.obtener(0).obtenerCantidadCampeones());
        assertEquals(Tipo.DIOS, activas.obtener(1).obtenerSinergia());
        assertEquals(3, activas.obtener(1).obtenerCantidadCampeones());
        assertEquals(Tipo.GUERRERO, activas.obtener(2).obtenerSinergia());
        assertEquals(2, activas.obtener(2).obtenerCantidadCampeones());
    }

    @Test
    void Rechaza_vectores_nulos_o_con_campeones_nulos() {
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(null));

        VectorDinamico<Campeon> campeones = new VectorDinamico<>();
        campeones.agregar(null);
        assertThrows(IllegalArgumentException.class, () -> calculadora.calcular(campeones));
    }

    private Campeon campeon(
            String nombre,
            EstrellaGuardiana estrellaGuardiana,
            Tipo tipo) {
        return new Campeon(
                nombre,
                Rareza.COMUN,
                new Estadisticas(100, 20, 1, 1, 50, 5),
                estrellaGuardiana,
                tipo);
    }
}
