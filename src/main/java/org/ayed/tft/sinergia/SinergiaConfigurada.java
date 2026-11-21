package org.ayed.tft.sinergia;

import java.util.Objects;
import org.ayed.tft.Estadistica;

/**
 * Definición de una sinergia cuyos umbrales y bonificaciones se cargan como datos.
 */
public class SinergiaConfigurada implements Sinergia {
    private final String identificador;
    private final String nombre;
    private final CategoriaSinergia categoria;
    private final Estadistica estadisticaBonificada;
    private final int[] cantidadesMinimas;
    private final int[] bonificaciones;
    private final String ventajaContra;

    /**
     * Crea una sinergia configurable.
     *
     * @param identificador Clave estable de la sinergia.
     * @param nombre Nombre visible de la sinergia.
     * @param categoria Categoría que determina cómo se aplica.
     * @param estadisticaBonificada Estadística afectada.
     * @param cantidadesMinimas Umbrales de activación en orden estrictamente creciente.
     * @param bonificaciones Bonificación correspondiente a cada umbral.
     * @param ventajaContra Identificador de la estrella a la que vence; vacío para un tipo.
     * @throws IllegalArgumentException si algún dato es inválido.
     */
    public SinergiaConfigurada(
            String identificador,
            String nombre,
            CategoriaSinergia categoria,
            Estadistica estadisticaBonificada,
            int[] cantidadesMinimas,
            int[] bonificaciones,
            String ventajaContra) {
        if (identificador == null || identificador.isEmpty()
                || nombre == null || nombre.isEmpty()
                || categoria == null
                || estadisticaBonificada == null
                || cantidadesMinimas == null
                || bonificaciones == null
                || cantidadesMinimas.length == 0
                || cantidadesMinimas.length != bonificaciones.length
                || (categoria == CategoriaSinergia.ESTRELLA_GUARDIANA
                        && (ventajaContra == null || ventajaContra.isEmpty()
                                || estadisticaBonificada != Estadistica.DANIO))
                || (categoria == CategoriaSinergia.TIPO
                        && ventajaContra != null && !ventajaContra.isEmpty())) {
            throw new IllegalArgumentException();
        }

        int umbralAnterior = 1;
        for (int i = 0; i < cantidadesMinimas.length; i++) {
            if (cantidadesMinimas[i] <= umbralAnterior) {
                throw new IllegalArgumentException();
            }
            umbralAnterior = cantidadesMinimas[i];
        }

        this.identificador = identificador;
        this.nombre = nombre;
        this.categoria = categoria;
        this.estadisticaBonificada = estadisticaBonificada;
        this.cantidadesMinimas = cantidadesMinimas.clone();
        this.bonificaciones = bonificaciones.clone();
        this.ventajaContra = ventajaContra == null ? "" : ventajaContra;
    }

    /**
     * Obtiene el identificador estable de la sinergia.
     *
     * @return su identificador.
     */
    public String obtenerIdentificador() {
        return this.identificador;
    }

    /**
     * Obtiene la categoría de la sinergia.
     *
     * @return su categoría.
     */
    public CategoriaSinergia obtenerCategoria() {
        return this.categoria;
    }

    /**
     * Obtiene el identificador de la estrella a la que vence.
     *
     * @return la estrella vencida, o una cadena vacía para un tipo.
     */
    public String obtenerVentajaContra() {
        return this.ventajaContra;
    }

    @Override
    public String obtenerNombre() {
        return this.nombre;
    }

    @Override
    public Estadistica obtenerEstadisticaBonificada() {
        return this.estadisticaBonificada;
    }

    @Override
    public int obtenerBonificacion(int nivel) {
        int bonificacion = 0;
        boolean encontrado = false;
        for (int i = 0; i < this.cantidadesMinimas.length; i++) {
            if (this.cantidadesMinimas[i] == nivel) {
                bonificacion = this.bonificaciones[i];
                encontrado = true;
            }
        }
        if (!encontrado) {
            throw new IllegalArgumentException();
        }
        return bonificacion;
    }

    @Override
    public int obtenerNivelActivado(int cantidadCampeones) {
        if (cantidadCampeones < 0) {
            throw new IllegalArgumentException();
        }
        int nivel = 0;
        for (int cantidadMinima : this.cantidadesMinimas) {
            if (cantidadCampeones >= cantidadMinima) {
                nivel = cantidadMinima;
            }
        }
        return nivel;
    }

    @Override
    public boolean equals(Object otro) {
        boolean esIgual = false;
        if (this == otro) {
            esIgual = true;
        } else if (otro instanceof SinergiaConfigurada otraSinergia) {
            esIgual = this.identificador.equals(otraSinergia.identificador)
                    && this.categoria == otraSinergia.categoria;
        }
        return esIgual;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.identificador, this.categoria);
    }
}
