package org.ayed.tft.habilidad;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.campeon.Rareza;

/**
 * Construye habilidades usando el identificador asignado al campeón y los
 * parámetros asociados a su rareza.
 */
public class FabricaHabilidades {
    private final VectorDinamico<ConfiguracionHabilidad> configuraciones;

    /**
     * Crea una fábrica con parámetros por habilidad y rareza.
     *
     * @param configuraciones Configuraciones disponibles. No puede ser nulo ni
     *                        contener elementos nulos o claves repetidas.
     * @throws IllegalArgumentException si las configuraciones son inválidas.
     */
    public FabricaHabilidades(VectorDinamico<ConfiguracionHabilidad> configuraciones) {
        if (configuraciones == null) {
            throw new IllegalArgumentException();
        }
        this.configuraciones = new VectorDinamico<>();
        for (int i = 0; i < configuraciones.tamanio(); i++) {
            ConfiguracionHabilidad configuracion = configuraciones.obtener(i);
            if (configuracion == null
                    || contieneClave(configuracion)
                    || !configuracionPermitida(configuracion)) {
                throw new IllegalArgumentException();
            }
            this.configuraciones.agregar(configuracion);
        }
    }

    /**
     * Construye la habilidad correspondiente a un identificador y una rareza.
     *
     * @param identificador Identificador de la habilidad.
     * @param rareza Rareza del campeón.
     * @return una instancia de la habilidad configurada.
     * @throws IllegalArgumentException si el identificador, rareza o parámetros
     *                                  requeridos son inválidos o no existen.
     */
    public Habilidad crear(String identificador, Rareza rareza) {
        if (identificador == null || identificador.isEmpty() || rareza == null) {
            throw new IllegalArgumentException();
        }

        Habilidad habilidad;
        switch (identificador) {
            case "DANIO_DIRECTO" -> {
                ConfiguracionHabilidad configuracion = obtenerConfiguracion(identificador, rareza);
                validarParametros(configuracion, true);
                habilidad = new HabilidadDanioDirecto(configuracion.obtenerParametro1());
            }
            case "CURACION_PROPIA" -> {
                ConfiguracionHabilidad configuracion = obtenerConfiguracion(identificador, rareza);
                validarParametros(configuracion, true);
                habilidad = new HabilidadCuracionPropia(configuracion.obtenerParametro1());
            }
            case "CURACION_ALIADO" -> {
                ConfiguracionHabilidad configuracion = obtenerConfiguracion(identificador, rareza);
                validarParametros(configuracion, true);
                habilidad = new HabilidadCuracionAliado(configuracion.obtenerParametro1());
            }
            case "DRENAJE" -> {
                ConfiguracionHabilidad configuracion = obtenerConfiguracion(identificador, rareza);
                validarParametros(configuracion, false);
                habilidad = new HabilidadDrenaje(
                        configuracion.obtenerParametro1(),
                        configuracion.obtenerParametro2());
            }
            case "ONDA_EXPANSIVA" -> {
                ConfiguracionHabilidad configuracion = obtenerConfiguracion(identificador, rareza);
                validarParametros(configuracion, true);
                habilidad = new HabilidadOndaExpansiva(configuracion.obtenerParametro1());
            }
            case "AUMENTO_MANA_ALIADOS" -> {
                ConfiguracionHabilidad configuracion = obtenerConfiguracion(identificador, rareza);
                validarParametros(configuracion, true);
                habilidad = new HabilidadAumentoManaAliados(configuracion.obtenerParametro1());
            }
            case "EJECUCION" -> {
                ConfiguracionHabilidad configuracion = obtenerConfiguracion(identificador, rareza);
                validarParametros(configuracion, true);
                habilidad = new HabilidadEjecucion(configuracion.obtenerParametro1());
            }
            case "INTERRUPCION" -> habilidad = new HabilidadInterrupcion();
            case "MANIFESTACION_EXODIA" -> habilidad = new HabilidadManifestacionExodia();
            default -> throw new IllegalArgumentException("Identificador de habilidad desconocido.");
        }
        return habilidad;
    }

    private boolean contieneClave(ConfiguracionHabilidad configuracion) {
        boolean contiene = false;
        for (int i = 0; i < this.configuraciones.tamanio(); i++) {
            ConfiguracionHabilidad existente = this.configuraciones.obtener(i);
            if (existente.obtenerIdentificador().equals(configuracion.obtenerIdentificador())
                    && existente.obtenerRareza() == configuracion.obtenerRareza()) {
                contiene = true;
            }
        }
        return contiene;
    }

    private boolean configuracionPermitida(ConfiguracionHabilidad configuracion) {
        boolean permitida;
        switch (configuracion.obtenerIdentificador()) {
            case "DANIO_DIRECTO", "CURACION_PROPIA", "CURACION_ALIADO",
                    "ONDA_EXPANSIVA", "AUMENTO_MANA_ALIADOS" -> {
                validarParametros(configuracion, true);
                permitida = true;
            }
            case "DRENAJE" -> {
                validarParametros(configuracion, false);
                permitida = true;
            }
            case "EJECUCION" -> {
                validarParametros(configuracion, true);
                permitida = configuracion.obtenerParametro1() <= 100;
            }
            default -> permitida = false;
        }
        return permitida;
    }

    private ConfiguracionHabilidad obtenerConfiguracion(String identificador, Rareza rareza) {
        ConfiguracionHabilidad encontrada = null;
        for (int i = 0; i < this.configuraciones.tamanio(); i++) {
            ConfiguracionHabilidad configuracion = this.configuraciones.obtener(i);
            if (configuracion.obtenerIdentificador().equals(identificador)
                    && configuracion.obtenerRareza() == rareza) {
                encontrada = configuracion;
            }
        }
        if (encontrada == null) {
            throw new IllegalArgumentException(
                    "No hay parámetros para la habilidad y rareza indicadas.");
        }
        return encontrada;
    }

    private void validarParametros(ConfiguracionHabilidad configuracion, boolean usaUno) {
        boolean parametrosValidos = configuracion.obtenerParametro1() > 0;
        if (usaUno) {
            parametrosValidos = parametrosValidos && configuracion.obtenerParametro2() == 0;
        } else {
            parametrosValidos = parametrosValidos && configuracion.obtenerParametro2() > 0;
        }
        if (!parametrosValidos) {
            throw new IllegalArgumentException("La cantidad de parámetros no coincide con la habilidad.");
        }
    }
}
