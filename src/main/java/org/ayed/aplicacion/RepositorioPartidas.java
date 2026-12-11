package org.ayed.aplicacion;

import org.ayed.tft.partida.Partida;

/**
 * Puerto de aplicación para almacenar y recuperar el estado de una partida.
 */
public interface RepositorioPartidas {
    boolean existePartidaGuardada();

    void guardar(Partida partida);

    void cargar(Partida partida);
}
