package org.ayed.tft.sinergia;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Campeon;

/**
 * Calcula las sinergias activas entre los campeones de un mismo bando.
 */
public class CalculadoraSinergias {
    private final VectorDinamico<Sinergia> sinergiasDisponibles;

    /**
     * Crea una calculadora con las sinergias predeterminadas.
     */
    public CalculadoraSinergias() {
        this.sinergiasDisponibles = new VectorDinamico<>();
        for (EstrellaGuardiana estrella : EstrellaGuardiana.values()) {
            this.sinergiasDisponibles.agregar(estrella);
        }
        for (Tipo tipo : Tipo.values()) {
            this.sinergiasDisponibles.agregar(tipo);
        }
    }

    /**
     * Crea una calculadora con las definiciones recibidas.
     *
     * @param sinergiasDisponibles Definiciones que pueden activarse. No puede ser
     *                             nulo ni contener elementos nulos o repetidos.
     * @throws IllegalArgumentException si las definiciones son inválidas.
     */
    public CalculadoraSinergias(VectorDinamico<Sinergia> sinergiasDisponibles) {
        if (sinergiasDisponibles == null) {
            throw new IllegalArgumentException();
        }
        this.sinergiasDisponibles = new VectorDinamico<>();
        for (int i = 0; i < sinergiasDisponibles.tamanio(); i++) {
            Sinergia sinergia = sinergiasDisponibles.obtener(i);
            if (sinergia == null || contieneSinergia(sinergia)) {
                throw new IllegalArgumentException();
            }
            this.sinergiasDisponibles.agregar(sinergia);
        }
    }

    /**
     * Calcula las sinergias activas y las ordena por cantidad de campeones.
     * A igual cantidad, conserva el orden de las definiciones recibidas. La
     * calculadora predeterminada usa primero las estrellas guardianas y luego
     * los tipos.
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
        for (int i = 0; i < this.sinergiasDisponibles.tamanio(); i++) {
            agregarSiActiva(activas, campeones, this.sinergiasDisponibles.obtener(i));
        }
        return activas;
    }

    private boolean contieneSinergia(Sinergia nueva) {
        boolean contiene = false;
        for (int i = 0; i < this.sinergiasDisponibles.tamanio(); i++) {
            if (sonMismaSinergia(this.sinergiasDisponibles.obtener(i), nueva)) {
                contiene = true;
            }
        }
        return contiene;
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
        boolean tiene = false;
        VectorDinamico<Sinergia> asignadas = campeon.obtenerSinergias();
        for (int i = 0; i < asignadas.tamanio(); i++) {
            if (sonMismaSinergia(asignadas.obtener(i), sinergia)) {
                tiene = true;
            }
        }
        return tiene;
    }

    private boolean sonMismaSinergia(Sinergia primera, Sinergia segunda) {
        boolean sonIguales;
        if (primera instanceof SinergiaConfigurada configuradaPrimera
                && segunda instanceof SinergiaConfigurada configuradaSegunda) {
            sonIguales = configuradaPrimera.obtenerIdentificador()
                    .equals(configuradaSegunda.obtenerIdentificador())
                    && configuradaPrimera.obtenerCategoria() == configuradaSegunda.obtenerCategoria();
        } else if (primera instanceof SinergiaConfigurada configurada) {
            sonIguales = coincideConEnum(configurada, segunda);
        } else if (segunda instanceof SinergiaConfigurada configurada) {
            sonIguales = coincideConEnum(configurada, primera);
        } else {
            sonIguales = primera.equals(segunda);
        }
        return sonIguales;
    }

    private boolean coincideConEnum(SinergiaConfigurada configurada, Sinergia otra) {
        boolean coincide = false;
        if (configurada.obtenerCategoria() == CategoriaSinergia.ESTRELLA_GUARDIANA
                && otra instanceof EstrellaGuardiana estrella) {
            coincide = configurada.obtenerIdentificador().equals(estrella.name());
        } else if (configurada.obtenerCategoria() == CategoriaSinergia.TIPO
                && otra instanceof Tipo tipo) {
            coincide = configurada.obtenerIdentificador().equals(tipo.name());
        }
        return coincide;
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
