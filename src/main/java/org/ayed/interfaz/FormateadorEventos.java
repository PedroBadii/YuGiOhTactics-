package org.ayed.interfaz;

import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.combate.evento.MotivoContribucion;
import org.ayed.tft.combate.evento.MotivoMana;
import org.ayed.tft.habilidad.TipoHabilidad;
import org.ayed.tft.tablero.Posicion;

/**
 * Convierte los eventos del dominio en las oraciones que muestra la consola.
 * <p>
 * Todo el texto de presentación de los combates vive en esta clase, de modo que
 * el dominio solo emite datos estructurados.
 */
final class FormateadorEventos {
    private FormateadorEventos() {
    }

    /**
     * Formatea un evento de combate para mostrarlo en consola.
     *
     * @param evento Evento a formatear. No puede ser nulo.
     * @return la oración correspondiente al evento.
     */
    static String formatear(EventoCombate evento) {
        String descripcion;
        if (evento instanceof EventoCombate.VictoriaForzada victoria) {
            descripcion = "La habilidad de " + victoria.campeon().obtenerNombre()
                    + " fuerza la victoria de "
                    + (victoria.aliado() ? "los aliados." : "los enemigos.");
        } else if (evento instanceof EventoCombate.Ataque ataque) {
            descripcion = "Ciclo " + ataque.ciclo() + ": "
                    + ataque.atacante().obtenerNombre() + " ataca a "
                    + ataque.objetivo().obtenerNombre() + " e inflige "
                    + ataque.danio() + " de daño (PV "
                    + ataque.vidaActual() + "/" + ataque.vidaMaxima() + ").";
        } else if (evento instanceof EventoCombate.Movimiento movimiento) {
            descripcion = "Ciclo " + movimiento.ciclo() + ": "
                    + movimiento.campeon().obtenerNombre() + " se mueve de "
                    + formatearPosicion(movimiento.origen()) + " a "
                    + formatearPosicion(movimiento.destino())
                    + " para acercarse a " + movimiento.objetivo().obtenerNombre() + ".";
        } else if (evento instanceof EventoCombate.SinCamino sinCamino) {
            descripcion = "Ciclo " + sinCamino.ciclo() + ": "
                    + sinCamino.campeon().obtenerNombre() + " no puede llegar a "
                    + sinCamino.objetivo().obtenerNombre()
                    + "; no hay camino transitable.";
        } else if (evento instanceof EventoCombate.HabilidadLanzada lanzada) {
            descripcion = "Ciclo " + lanzada.ciclo() + ": "
                    + lanzada.lanzador().obtenerNombre() + " lanza "
                    + formatearHabilidad(lanzada.habilidad())
                    + (lanzada.objetivo() == null
                            ? " (sin objetivo único)."
                            : " contra " + lanzada.objetivo().obtenerNombre() + ".");
        } else if (evento instanceof EventoCombate.HabilidadSinEfecto sinEfecto) {
            descripcion = "Ciclo " + sinEfecto.ciclo() + ": "
                    + formatearHabilidad(sinEfecto.habilidad())
                    + " no produjo cambios visibles.";
        } else if (evento instanceof EventoCombate.DanioPorHabilidad danio) {
            descripcion = "Ciclo " + danio.ciclo() + ": "
                    + formatearHabilidad(danio.habilidad()) + " de "
                    + danio.lanzador().obtenerNombre() + " inflige "
                    + danio.danio() + " de daño a "
                    + danio.afectado().obtenerNombre()
                    + " (PV " + danio.vidaActual() + "/" + danio.vidaMaxima() + ").";
        } else if (evento instanceof EventoCombate.CuracionPorHabilidad curacion) {
            descripcion = "Ciclo " + curacion.ciclo() + ": "
                    + formatearHabilidad(curacion.habilidad()) + " de "
                    + curacion.lanzador().obtenerNombre() + " cura "
                    + curacion.curacion() + " PV a "
                    + curacion.afectado().obtenerNombre()
                    + " (PV " + curacion.vidaActual() + "/" + curacion.vidaMaxima() + ").";
        } else if (evento instanceof EventoCombate.CambioMana cambio) {
            descripcion = "Ciclo " + cambio.ciclo() + ": "
                    + cambio.campeon().obtenerNombre()
                    + (cambio.diferencia() > 0
                            ? " gana " + cambio.diferencia()
                            : " pierde " + (-cambio.diferencia()))
                    + " de maná "
                    + formatearMotivoMana(cambio.motivo(), cambio.habilidad())
                    + " (" + cambio.manaActual() + "/" + cambio.manaMaximo() + ").";
        } else if (evento instanceof EventoCombate.Derrota derrota) {
            descripcion = "Ciclo " + derrota.ciclo() + ": "
                    + derrota.campeon().obtenerNombre() + " fue derrotado.";
        } else if (evento instanceof EventoCombate.ContribucionSinergia contribucion) {
            descripcion = "Sinergia " + contribucion.sinergia().obtenerNombre()
                    + " aporta " + formatearBonificacion(contribucion.bonificacion())
                    + " " + contribucion.estadistica() + " a "
                    + contribucion.campeon().obtenerNombre()
                    + formatearContextoContribucion(contribucion) + ".";
        } else if (evento instanceof EventoCombate.ResultadoCombate resultado) {
            descripcion = formatearResultado(resultado);
        } else {
            descripcion = "";
        }
        return descripcion;
    }

    private static String formatearContextoContribucion(
            EventoCombate.ContribucionSinergia contribucion) {
        MotivoContribucion motivo = contribucion.motivo();
        String contexto;
        if (motivo == MotivoContribucion.INICIO_VIDA) {
            contexto = " al inicio; vida máxima " + contribucion.valorContexto();
        } else if (motivo == MotivoContribucion.INICIO_CADENCIA) {
            contexto = " al inicio; intervalo de "
                    + formatearCiclos(contribucion.valorContexto());
        } else if (motivo == MotivoContribucion.PROXIMO_TURNO) {
            contexto = " al próximo turno ("
                    + formatearCiclos(contribucion.valorContexto()) + ")";
        } else if (motivo == MotivoContribucion.RANGO_ATAQUE_CONTRA) {
            contexto = " al rango de ataque contra "
                    + contribucion.objetivo().obtenerNombre();
        } else if (motivo == MotivoContribucion.DANIO_ATAQUE_CONTRA) {
            contexto = " en el ataque contra " + contribucion.objetivo().obtenerNombre();
        } else if (motivo == MotivoContribucion.MANA_POR_ATAQUE) {
            contexto = " al maná ganado por atacar";
        } else if (motivo == MotivoContribucion.UMBRAL_LANZAMIENTO) {
            contexto = " al umbral de lanzamiento (" + contribucion.valorContexto() + ")";
        } else if (motivo == MotivoContribucion.DANIO_CONTRA_OBJETIVO) {
            contexto = " contra " + contribucion.objetivo().obtenerNombre();
        } else {
            contexto = "";
        }
        return contexto;
    }

    private static String formatearMotivoMana(MotivoMana motivo, TipoHabilidad habilidad) {
        String descripcion;
        if (motivo == MotivoMana.POR_ATACAR) {
            descripcion = "por atacar";
        } else if (motivo == MotivoMana.AL_LANZAR_HABILIDAD) {
            descripcion = "al lanzar " + formatearHabilidad(habilidad);
        } else if (motivo == MotivoMana.POR_HABILIDAD) {
            descripcion = "por " + formatearHabilidad(habilidad);
        } else {
            descripcion = "";
        }
        return descripcion;
    }

    private static String formatearResultado(EventoCombate.ResultadoCombate resultado) {
        String descripcion;
        switch (resultado.resultado()) {
            case GANAN_ALIADOS ->
                    descripcion = "¡Victoria! Ganaste la recompensa de oro y un componente.";
            case GANAN_ENEMIGOS -> descripcion = "Derrota. La partida terminó.";
            default -> descripcion = "Empate. Avanzás al siguiente nivel sin recompensa.";
        }
        return descripcion;
    }

    private static String formatearHabilidad(TipoHabilidad habilidad) {
        String nombre;
        switch (habilidad) {
            case DANIO_DIRECTO -> nombre = "Daño directo";
            case CURACION_PROPIA -> nombre = "Curación propia";
            case CURACION_ALIADO -> nombre = "Curación de aliado";
            case DRENAJE -> nombre = "Drenaje";
            case ONDA_EXPANSIVA -> nombre = "Onda expansiva";
            case AUMENTO_MANA_ALIADOS -> nombre = "Aumento de maná a aliados";
            case EJECUCION -> nombre = "Ejecución";
            case INTERRUPCION -> nombre = "Interrupción";
            default -> nombre = "Manifestación de Exodia";
        }
        return nombre;
    }

    private static String formatearCiclos(int cantidad) {
        String unidad = cantidad == 1 ? " ciclo" : " ciclos";
        String descripcion = cantidad + unidad;
        return descripcion;
    }

    private static String formatearPosicion(Posicion posicion) {
        String descripcion = "(" + posicion.obtenerFila() + ", "
                + posicion.obtenerColumna() + ")";
        return descripcion;
    }

    private static String formatearBonificacion(int bonificacion) {
        String signo = bonificacion > 0 ? "+" : "";
        String descripcion = signo + bonificacion;
        return descripcion;
    }
}
