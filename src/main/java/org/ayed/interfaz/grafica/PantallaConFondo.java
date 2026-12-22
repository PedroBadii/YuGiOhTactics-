package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;

abstract class PantallaConFondo extends ScreenAdapter {
    private static final int ANCHO_VIRTUAL = 800;
    private static final int ALTO_VIRTUAL = 600;

    private final FitViewport vista;
    private final SpriteBatch lote;
    private final Texture fondo;
    private final float opacidadOscurecimiento;

    PantallaConFondo(String rutaFondo, float opacidadOscurecimiento) {
        vista = new FitViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL);
        lote = new SpriteBatch();
        fondo = new Texture(Gdx.files.internal(rutaFondo));
        fondo.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        this.opacidadOscurecimiento = opacidadOscurecimiento;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        vista.apply();
        lote.setProjectionMatrix(vista.getCamera().combined);
        lote.begin();
        lote.setColor(Color.WHITE);
        lote.draw(fondo, 0, 0, ANCHO_VIRTUAL, ALTO_VIRTUAL);
        if (opacidadOscurecimiento > 0) {
            lote.setColor(0, 0, 0, opacidadOscurecimiento);
            lote.draw(fondo, 0, 0, ANCHO_VIRTUAL, ALTO_VIRTUAL);
            lote.setColor(Color.WHITE);
        }
        lote.end();
    }

    @Override
    public void resize(int ancho, int alto) {
        vista.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        lote.dispose();
        fondo.dispose();
    }
}
