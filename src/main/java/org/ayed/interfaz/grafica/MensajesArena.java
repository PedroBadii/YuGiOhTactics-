package org.ayed.interfaz.grafica;

import org.ayed.aplicacion.CodigoErrorAplicacion;

final class MensajesArena {
    private MensajesArena() {
    }

    static String paraFallo(CodigoErrorAplicacion codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("El código de error no puede ser nulo.");
        }

        String mensaje;
        switch (codigo) {
            case ARGUMENTO_INVALIDO -> mensaje = "La acción solicitada no es válida.";
            case ESTADO_INVALIDO -> mensaje = "Esa acción no está disponible ahora.";
            case POSICION_INVALIDA -> mensaje = "Esa posición no es válida.";
            case OFERTA_VACIA -> mensaje = "Esa oferta ya no está disponible.";
            case ORO_INSUFICIENTE -> mensaje = "No tienes oro suficiente.";
            case BANCO_LLENO -> mensaje = "La banca está llena.";
            case ZONA_NO_PERMITIDA -> mensaje = "No puedes usar esa zona del tablero.";
            case ESPACIO_OCUPADO -> mensaje = "Esa posición ya está ocupada.";
            case LIMITE_DE_UNIDADES -> mensaje = "Alcanzaste el límite de unidades.";
            case COMBINACION_NO_ENCONTRADA -> mensaje = "Esos objetos no forman una combinación.";
            case OBJETOS_LLENO -> mensaje = "El campeón no puede llevar más objetos.";
            case CAMPEON_NO_ENCONTRADO -> mensaje = "No se encontró ese campeón.";
            case ARCHIVO_NO_EXISTE -> mensaje = "No hay una partida guardada.";
            case ARCHIVO_NO_GUARDADO -> mensaje = "No se pudo acceder a la partida guardada.";
            default -> throw new IllegalStateException("Código de error no reconocido.");
        }
        return mensaje;
    }
}
