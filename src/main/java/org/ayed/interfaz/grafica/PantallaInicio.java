package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;

public class PantallaInicio extends PantallaConFondo {
    private final JuegoVentana juego;
    private final InputAdapter manejadorEntrada;

    public PantallaInicio(JuegoVentana juego) {
        super("docs/Sprites/Start.jpeg", 0);
        this.juego = juego;
        manejadorEntrada = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                boolean enter = keycode == Input.Keys.ENTER;
                if (enter) {
                    PantallaInicio.this.juego.mostrarMenu();
                }
                return enter;
            }

            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                PantallaInicio.this.juego.mostrarMenu();
                return true;
            }
        };
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(manejadorEntrada);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }
}
