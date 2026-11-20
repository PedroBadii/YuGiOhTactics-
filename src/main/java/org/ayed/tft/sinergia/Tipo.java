package org.ayed.tft.sinergia;

import org.ayed.tft.Estadistica;

/**
 * Tipos de campeones y las estadísticas que bonifican.
 */
public enum Tipo implements Sinergia {
    DIOS("Dios", Estadistica.VIDA, 15, 35, 60, 92, 132),
    GUERRERO("Guerrero", Estadistica.DANIO, 2, 5, 9, 15, 23),
    OSCURO("Oscuro", Estadistica.MANA_MAXIMO, -2, -5, -9, -14, -20),
    LUZ("Luz", Estadistica.MANA_POR_ATAQUE, 1, 3, 6, 10, 15),
    DRAGON("Dragon", Estadistica.CADENCIA, -5, -12, -20, -33, -48);

    private final String nombre;
    private final Estadistica estadisticaBonificada;
    private final int bonificacionNivel2;
    private final int bonificacionNivel4;
    private final int bonificacionNivel6;
    private final int bonificacionNivel8;
    private final int bonificacionNivel10;

    Tipo(
            String nombre,
            Estadistica estadisticaBonificada,
            int bonificacionNivel2,
            int bonificacionNivel4,
            int bonificacionNivel6,
            int bonificacionNivel8,
            int bonificacionNivel10) {
        this.nombre = nombre;
        this.estadisticaBonificada = estadisticaBonificada;
        this.bonificacionNivel2 = bonificacionNivel2;
        this.bonificacionNivel4 = bonificacionNivel4;
        this.bonificacionNivel6 = bonificacionNivel6;
        this.bonificacionNivel8 = bonificacionNivel8;
        this.bonificacionNivel10 = bonificacionNivel10;
    }

    /**
     * Obtiene el nombre del tipo.
     *
     * @return el nombre.
     */
    @Override
    public String obtenerNombre() {
        return this.nombre;
    }

    /**
     * Obtiene la estadística que bonifica este tipo.
     *
     * @return la estadística bonificada.
     */
    @Override
    public Estadistica obtenerEstadisticaBonificada() {
        return this.estadisticaBonificada;
    }

    /**
     * Obtiene el bonus de este tipo para el nivel indicado.
     *
     * @param nivel Nivel de activación: 2, 4, 6, 8 o 10.
     * @return el bonus, que puede ser negativo.
     * @throws IllegalArgumentException si el nivel no es válido.
     */
    @Override
    public int obtenerBonificacion(int nivel) {
        int bonificacion;
        switch (nivel) {
            case 2 -> bonificacion = this.bonificacionNivel2;
            case 4 -> bonificacion = this.bonificacionNivel4;
            case 6 -> bonificacion = this.bonificacionNivel6;
            case 8 -> bonificacion = this.bonificacionNivel8;
            case 10 -> bonificacion = this.bonificacionNivel10;
            default -> throw new IllegalArgumentException();
        }
        return bonificacion;
    }
}
