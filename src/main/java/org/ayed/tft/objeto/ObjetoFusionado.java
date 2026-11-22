package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;

public class ObjetoFusionado implements Objeto {

    private static final int AUMENTO_POR_COMBINACION = 120;
    private final String nombre;
    private final Componente componente1;
    private final Componente componente2;

    // el constructor recibe el nombre nuevo y los dos componentes que lo forman
    public ObjetoFusionado(String nombre, Componente c1, Componente c2) {
        this.nombre = nombre;
        this.componente1 = c1;
        this.componente2 = c2;
    }

    @Override
    public String obtenerNombre() {
        return this.nombre;
    }

    /**
     * Obtiene el primer componente que forma este objeto.
     *
     * @return el primer componente.
     */
    public Componente obtenerComponente1() {
        return componente1;
    }

    /**
     * Obtiene el segundo componente que forma este objeto.
     *
     * @return el segundo componente.
     */
    public Componente obtenerComponente2() {
        return componente2;
    }

    @Override
    public int obtenerBonificacion(Estadistica estadistica) {

        int bono1 = (this.componente1.obtenerBonificacion(estadistica) * AUMENTO_POR_COMBINACION) / 100;
        int bono2 = (this.componente2.obtenerBonificacion(estadistica) * AUMENTO_POR_COMBINACION) / 100;

        return bono1 + bono2;
    }
}
