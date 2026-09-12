package org.ayed.tft;

import org.ayed.tft.objeto.Objeto;

/**
 * Objeto que bonifica dos estadísticas a la vez.
 * <p>
 * Existe para probar que un campeón acumula bonificaciones de objetos que
 * afectan más de una estadística, sin depender de ninguna clase concreta del
 * modelo del alumno.
 */
public class ObjetoDePrueba implements Objeto {
    private final String nombre;
    private final Estadistica primera;
    private final int bonificacionPrimera;
    private final Estadistica segunda;
    private final int bonificacionSegunda;

    public ObjetoDePrueba(String nombre,
                          Estadistica primera, int bonificacionPrimera,
                          Estadistica segunda, int bonificacionSegunda) {
        this.nombre = nombre;
        this.primera = primera;
        this.bonificacionPrimera = bonificacionPrimera;
        this.segunda = segunda;
        this.bonificacionSegunda = bonificacionSegunda;
    }

    @Override
    public String obtenerNombre() {
        return nombre;
    }

    @Override
    public int obtenerBonificacion(Estadistica estadistica) {
        if (estadistica == primera) {
            return bonificacionPrimera;
        }
        if (estadistica == segunda) {
            return bonificacionSegunda;
        }
        return 0;
    }
}
