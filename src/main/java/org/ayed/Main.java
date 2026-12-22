package org.ayed;

import org.ayed.aplicacion.ServicioPartida;
import org.ayed.interfaz.BienvenidaConsola;
import org.ayed.interfaz.MenuConsola;

public class Main {
    public static void main(String[] args) {
        ServicioPartida servicio = FabricaAplicacion.crearServicioPartida();
        BienvenidaConsola.mostrar(servicio);
        new MenuConsola(servicio).ejecutar();
    }
}
