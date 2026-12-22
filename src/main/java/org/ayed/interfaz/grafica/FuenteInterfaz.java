package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

final class FuenteInterfaz {
    private static final String RUTA_FUENTE =
            "docs/Fonts/EBGaramond-Italic-VariableFont_wght.ttf";

    private FuenteInterfaz() {
    }

    static BitmapFont crear(int tamanio) {
        FreeTypeFontGenerator generador =
                new FreeTypeFontGenerator(Gdx.files.internal(RUTA_FUENTE));
        BitmapFont fuenteGenerada;
        try {
            FreeTypeFontGenerator.FreeTypeFontParameter parametros =
                    new FreeTypeFontGenerator.FreeTypeFontParameter();
            parametros.size = tamanio;
            fuenteGenerada = generador.generateFont(parametros);
        } finally {
            generador.dispose();
        }
        return fuenteGenerada;
    }
}
