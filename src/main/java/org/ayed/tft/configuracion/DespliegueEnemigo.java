package org.ayed.tft.configuracion;

/**
 * Define un campeón que se incorpora al ejército enemigo en un combate.
 */
public class DespliegueEnemigo {
    private final int combate;
    private final String campeon;
    private final int fila;
    private final int columna;
    private final int estrellas;

    /**
     * Crea la configuración de un campeón enemigo.
     *
     * @throws IllegalArgumentException si algún valor no es válido.
     */
    public DespliegueEnemigo(int combate, String campeon, int fila, int columna, int estrellas) {
        if (combate < 1 || campeon == null || campeon.trim().isEmpty()
                || fila < 0 || columna < 0 || estrellas < 1 || estrellas > 3) {
            throw new IllegalArgumentException();
        }
        this.combate = combate;
        this.campeon = campeon;
        this.fila = fila;
        this.columna = columna;
        this.estrellas = estrellas;
    }

    public int obtenerCombate() {
        return this.combate;
    }

    public String obtenerCampeon() {
        return this.campeon;
    }

    public int obtenerFila() {
        return this.fila;
    }

    public int obtenerColumna() {
        return this.columna;
    }

    public int obtenerEstrellas() {
        return this.estrellas;
    }
}
