package org.ayed.tft.habilidad;

import org.ayed.tft.campeon.Rareza;

/**
 * Parámetros de una habilidad para una rareza determinada.
 */
public class ConfiguracionHabilidad {
    private final String identificador;
    private final Rareza rareza;
    private final int parametro1;
    private final int parametro2;

    /**
     * Crea una configuración de habilidad.
     *
     * @param identificador Identificador de la habilidad.
     * @param rareza Rareza a la que corresponden los parámetros.
     * @param parametro1 Primer parámetro; cero indica que no se usa.
     * @param parametro2 Segundo parámetro; cero indica que no se usa.
     * @throws IllegalArgumentException si algún argumento es inválido.
     */
    public ConfiguracionHabilidad(
            String identificador,
            Rareza rareza,
            int parametro1,
            int parametro2) {
        if (identificador == null || identificador.isEmpty()
                || rareza == null || parametro1 < 0 || parametro2 < 0) {
            throw new IllegalArgumentException();
        }
        this.identificador = identificador;
        this.rareza = rareza;
        this.parametro1 = parametro1;
        this.parametro2 = parametro2;
    }

    public String obtenerIdentificador() {
        return this.identificador;
    }

    public Rareza obtenerRareza() {
        return this.rareza;
    }

    public int obtenerParametro1() {
        return this.parametro1;
    }

    public int obtenerParametro2() {
        return this.parametro2;
    }
}
