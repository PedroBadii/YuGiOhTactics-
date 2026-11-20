package org.ayed.tft.sinergia;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;

/**
 * Calcula las sinergias activas entre los campeones de un mismo bando.
 */
public class CalculadoraSinergias {
    /**
     * Calcula las sinergias activas y las ordena por cantidad de campeones.
     * A igual cantidad, conserva el orden de las estrellas guardianas y luego
     * el de los tipos.
     *
     * @param campeones Campeones desplegados de un único bando.
     *                  No puede ser nulo ni contener elementos nulos.
     * @return las sinergias activas, ordenadas de mayor a menor cantidad.
     * @throws IllegalArgumentException si el vector es nulo o contiene un campeón nulo.
     */
    public VectorDinamico<SinergiaActiva> calcular(VectorDinamico<Campeon> campeones) {
        if (campeones == null) {
            throw new IllegalArgumentException();
        }

        for (int i = 0; i < campeones.tamanio(); i++) {
            if (campeones.obtener(i) == null) {
                throw new IllegalArgumentException();
            }
        }

        VectorDinamico<SinergiaActiva> activas = new VectorDinamico<>();
        for (EstrellaGuardiana estrella : EstrellaGuardiana.values()) {
            agregarSiActiva(activas, campeones, estrella);
        }
        for (Tipo tipo : Tipo.values()) {
            agregarSiActiva(activas, campeones, tipo);
        }
        return activas;
    }

    private void agregarSiActiva(
            VectorDinamico<SinergiaActiva> activas,
            VectorDinamico<Campeon> campeones,
            Sinergia sinergia) {
        int cantidad = contarCampeonesDistintos(campeones, sinergia);
        int nivel = sinergia.obtenerNivelActivado(cantidad);
        if (nivel > 0) {
            SinergiaActiva activa = new SinergiaActiva(sinergia, cantidad, nivel);
            insertarOrdenada(activas, activa);
        }
    }

    private int contarCampeonesDistintos(
            VectorDinamico<Campeon> campeones,
            Sinergia sinergia) {
        int cantidad = 0;
        for (int i = 0; i < campeones.tamanio(); i++) {
            Campeon campeon = campeones.obtener(i);
            if (tieneSinergia(campeon, sinergia)) {
                boolean yaContado = false;
                for (int j = 0; j < i; j++) {
                    Campeon anterior = campeones.obtener(j);
                    if (anterior.obtenerNombre().equals(campeon.obtenerNombre())
                            && tieneSinergia(anterior, sinergia)) {
                        yaContado = true;
                    }
                }
                if (!yaContado) {
                    cantidad++;
                }
            }
        }
        return cantidad;
    }

    private boolean tieneSinergia(Campeon campeon, Sinergia sinergia) {
        boolean tiene = campeon.obtenerEstrellaGuardiana().equals(sinergia)
                || campeon.obtenerTipo().equals(sinergia);
        return tiene;
    }

    private void insertarOrdenada(
            VectorDinamico<SinergiaActiva> activas,
            SinergiaActiva nueva) {
        int indice = 0;
        while (indice < activas.tamanio()
                && activas.obtener(indice).obtenerCantidadCampeones()
                >= nueva.obtenerCantidadCampeones()) {
            indice++;
        }
        activas.agregar(nueva, indice);
    }
}
