package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.Screen;

public class JuegoVentana extends Game {
    private Music musicaPrincipal;

    @Override
    public void create() {
        musicaPrincipal = Gdx.audio.newMusic(Gdx.files.internal("docs/Musica/Start.mp3"));
        musicaPrincipal.setLooping(true);
        musicaPrincipal.play();
        setScreen(new PantallaInicio(this));
    }

    public void mostrarMenu() {
        cambiarPantalla(new PantallaMenu());
    }

    private void cambiarPantalla(Screen pantallaNueva) {
        Screen pantallaAnterior = getScreen();
        setScreen(pantallaNueva);
        if (pantallaAnterior != null) {
            pantallaAnterior.dispose();
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        musicaPrincipal.dispose();
    }
}
