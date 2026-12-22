package org.ayed.interfaz.grafica.escritorio;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import org.ayed.FabricaAplicacion;
import org.ayed.interfaz.grafica.JuegoVentana;

public class LanzadorEscritorio {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration configuracion =
                new Lwjgl3ApplicationConfiguration();
        configuracion.setTitle("Yu-Gi-Oh! Tactics");
        configuracion.setWindowedMode(800, 600);
        configuracion.setResizable(true);

        new Lwjgl3Application(
                new JuegoVentana(FabricaAplicacion::crearServicioPartida), configuracion);
    }
}
