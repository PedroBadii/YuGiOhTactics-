package org.ayed.interfaz;

import org.ayed.aplicacion.EventoCombateAplicacion;
import org.ayed.aplicacion.ResultadoCombateAplicacion;

/**
 * Convierte los eventos de aplicación en las oraciones que muestra la consola.
 */
final class FormateadorEventos {
    private FormateadorEventos() {
    }

    static String formatear(EventoCombateAplicacion evento) {
        String descripcion;
        if (evento instanceof EventoCombateAplicacion.VictoriaForzada victoria) {
            descripcion = "La habilidad de " + victoria.campeon()
                    + " fuerza la victoria de "
                    + (victoria.aliado() ? "los aliados." : "los enemigos.");
        } else if (evento instanceof EventoCombateAplicacion.Ataque ataque) {
            descripcion = "Ciclo " + ataque.ciclo() + ": "
                    + ataque.atacante() + " ataca a "
                    + ataque.objetivo() + " e inflige "
                    + ataque.danio() + " de daño (PV "
                    + ataque.vidaActual() + "/" + ataque.vidaMaxima() + ").";
        } else if (evento instanceof EventoCombateAplicacion.Movimiento movimiento) {
            descripcion = "Ciclo " + movimiento.ciclo() + ": "
                    + movimiento.campeon() + " se mueve de "
                    + formatearPosicion(movimiento.origen()) + " a "
                    + formatearPosicion(movimiento.destino())
                    + " para acercarse a " + movimiento.objetivo() + ".";
        } else if (evento instanceof EventoCombateAplicacion.SinCamino sinCamino) {
            descripcion = "Ciclo " + sinCamino.ciclo() + ": "
                    + sinCamino.campeon() + " no puede llegar a "
                    + sinCamino.objetivo() + "; no hay camino transitable.";
        } else if (evento instanceof EventoCombateAplicacion.HabilidadLanzada lanzada) {
            descripcion = "Ciclo " + lanzada.ciclo() + ": "
                    + lanzada.lanzador() + " lanza "
                    + formatearHabilidad(lanzada.habilidad())
                    + (lanzada.objetivo() == null
                            ? " (sin objetivo único)."
                            : " contra " + lanzada.objetivo() + ".");
        } else if (evento instanceof EventoCombateAplicacion.HabilidadSinEfecto sinEfecto) {
            descripcion = "Ciclo " + sinEfecto.ciclo() + ": "
                    + formatearHabilidad(sinEfecto.habilidad())
                    + " no produjo cambios visibles.";
        } else if (evento instanceof EventoCombateAplicacion.DanioPorHabilidad danio) {
            descripcion = "Ciclo " + danio.ciclo() + ": "
                    + formatearHabilidad(danio.habilidad()) + " de "
                    + danio.lanzador() + " inflige "
                    + danio.danio() + " de daño a "
                    + danio.afectado()
                    + " (PV " + danio.vidaActual() + "/" + danio.vidaMaxima() + ").";
        } else if (evento instanceof EventoCombateAplicacion.CuracionPorHabilidad curacion) {
            descripcion = "Ciclo " + curacion.ciclo() + ": "
                    + formatearHabilidad(curacion.habilidad()) + " de "
                    + curacion.lanzador() + " cura "
                    + curacion.curacion() + " PV a "
                    + curacion.afectado()
                    + " (PV " + curacion.vidaActual() + "/" + curacion.vidaMaxima() + ").";
        } else if (evento instanceof EventoCombateAplicacion.CambioMana cambio) {
            descripcion = "Ciclo " + cambio.ciclo() + ": "
                    + cambio.campeon()
                    + (cambio.diferencia() > 0
                            ? " gana " + cambio.diferencia()
                            : " pierde " + (-cambio.diferencia()))
                    + " de maná "
                    + formatearMotivoMana(cambio.motivo(), cambio.habilidad())
                    + " (" + cambio.manaActual() + "/" + cambio.manaMaximo() + ").";
        } else if (evento instanceof EventoCombateAplicacion.Derrota derrota) {
            descripcion = "Ciclo " + derrota.ciclo() + ": "
                    + derrota.campeon() + " fue derrotado.";
        } else if (evento instanceof EventoCombateAplicacion.ContribucionSinergia contribucion) {
            descripcion = "Sinergia " + contribucion.sinergia()
                    + " aporta " + formatearBonificacion(contribucion.bonificacion())
                    + " " + contribucion.estadistica() + " a "
                    + contribucion.campeon()
                    + formatearContextoContribucion(contribucion) + ".";
        } else if (evento instanceof EventoCombateAplicacion.ResultadoCombate resultado) {
            descripcion = formatearResultado(resultado);
        } else {
            throw new IllegalStateException("Tipo de evento de aplicación no reconocido.");
        }
        return descripcion;
    }

    private static String formatearContextoContribucion(
            EventoCombateAplicacion.ContribucionSinergia contribucion) {
        String contexto;
        if ("INICIO_VIDA".equals(contribucion.motivo())) {
            contexto = " al inicio; vida máxima " + contribucion.valorContexto();
        } else if ("INICIO_CADENCIA".equals(contribucion.motivo())) {
            contexto = " al inicio; intervalo de "
                    + formatearCiclos(contribucion.valorContexto());
        } else if ("PROXIMO_TURNO".equals(contribucion.motivo())) {
            contexto = " al próximo turno ("
                    + formatearCiclos(contribucion.valorContexto()) + ")";
        } else if ("RANGO_ATAQUE_CONTRA".equals(contribucion.motivo())) {
            contexto = " al rango de ataque contra " + contribucion.objetivo();
        } else if ("DANIO_ATAQUE_CONTRA".equals(contribucion.motivo())) {
            contexto = " en el ataque contra " + contribucion.objetivo();
        } else if ("MANA_POR_ATAQUE".equals(contribucion.motivo())) {
            contexto = " al maná ganado por atacar";
        } else if ("UMBRAL_LANZAMIENTO".equals(contribucion.motivo())) {
            contexto = " al umbral de lanzamiento (" + contribucion.valorContexto() + ")";
        } else if ("DANIO_CONTRA_OBJETIVO".equals(contribucion.motivo())) {
            contexto = " contra " + contribucion.objetivo();
        } else {
            contexto = "";
        }
        return contexto;
    }

    private static String formatearMotivoMana(String motivo, String habilidad) {
        String descripcion;
        if ("POR_ATACAR".equals(motivo)) {
            descripcion = "por atacar";
        } else if ("AL_LANZAR_HABILIDAD".equals(motivo)) {
            descripcion = "al lanzar " + formatearHabilidad(habilidad);
        } else if ("POR_HABILIDAD".equals(motivo)) {
            descripcion = "por " + formatearHabilidad(habilidad);
        } else {
            descripcion = "";
        }
        return descripcion;
    }

    private static String formatearResultado(
            EventoCombateAplicacion.ResultadoCombate resultado) {
        String descripcion;
        switch (resultado.resultado()) {
            case EN_CURSO -> descripcion = "El combate sigue en curso.";
            case GANAN_ALIADOS ->
                    descripcion = "¡Victoria! Ganaste la recompensa de oro y un componente.";
            case GANAN_ENEMIGOS -> descripcion = "Derrota. La partida terminó.";
            case EMPATE -> descripcion = "Empate. Avanzás al siguiente nivel sin recompensa.";
            default -> throw new IllegalStateException("Resultado de combate desconocido.");
        }
        return descripcion;
    }

    private static String formatearHabilidad(String habilidad) {
        String nombre;
        switch (habilidad) {
            case "DANIO_DIRECTO" -> nombre = "Daño directo";
            case "CURACION_PROPIA" -> nombre = "Curación propia";
            case "CURACION_ALIADO" -> nombre = "Curación de aliado";
            case "DRENAJE" -> nombre = "Drenaje";
            case "ONDA_EXPANSIVA" -> nombre = "Onda expansiva";
            case "AUMENTO_MANA_ALIADOS" -> nombre = "Aumento de maná a aliados";
            case "EJECUCION" -> nombre = "Ejecución";
            case "INTERRUPCION" -> nombre = "Interrupción";
            default -> nombre = "Manifestación de Exodia";
        }
        return nombre;
    }

    private static String formatearCiclos(int cantidad) {
        String unidad = cantidad == 1 ? " ciclo" : " ciclos";
        String descripcion = cantidad + unidad;
        return descripcion;
    }

    private static String formatearPosicion(EventoCombateAplicacion.Posicion posicion) {
        String descripcion = "(" + posicion.fila() + ", "
                + posicion.columna() + ")";
        return descripcion;
    }

    private static String formatearBonificacion(int bonificacion) {
        String signo = bonificacion > 0 ? "+" : "";
        String descripcion = signo + bonificacion;
        return descripcion;
    }
}
