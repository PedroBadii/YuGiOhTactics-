package org.ayed.interfaz.grafica;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import java.util.Random;

final class TexturaBotonMenu {
    private static final int ANCHO = 155;
    private static final int ALTO = 28;

    private TexturaBotonMenu() {
    }

    static Texture crear(boolean resaltada) {
        Pixmap pixmap = new Pixmap(ANCHO, ALTO, Pixmap.Format.RGBA8888);
        Texture textura;
        try {
            dibujarPiedra(pixmap, resaltada);
            textura = new Texture(pixmap);
        } finally {
            pixmap.dispose();
        }
        textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return textura;
    }

    private static void dibujarPiedra(Pixmap pixmap, boolean resaltada) {
        establecerColor(pixmap, 17, 18, 18);
        pixmap.fill();
        establecerColor(pixmap, resaltada ? 46 : 43, resaltada ? 39 : 43, resaltada ? 34 : 41);
        pixmap.fillRectangle(1, 1, ANCHO - 2, ALTO - 2);
        establecerColor(pixmap, resaltada ? 42 : 48, resaltada ? 48 : 48, resaltada ? 40 : 45);
        pixmap.fillRectangle(3, 3, ANCHO - 6, ALTO - 6);
        dibujarTexturaGranulada(pixmap, resaltada);
        dibujarRelieve(pixmap, resaltada);
        dibujarLineasDecorativas(pixmap, resaltada);
    }

    private static void dibujarTexturaGranulada(Pixmap pixmap, boolean resaltada) {
        Random aleatorio = new Random(resaltada ? 23 : 11);
        for (int indice = 0; indice < 190; indice++) {
            int x = aleatorio.nextInt(ANCHO - 12) + 6;
            int y = aleatorio.nextInt(ALTO - 14) + 7;
            int variacion = aleatorio.nextInt(3);
            if (resaltada) {
                establecerColor(pixmap, 41 + variacion, 48 + variacion * 2, 39 + variacion);
            } else {
                establecerColor(pixmap, 40 + variacion * 3, 40 + variacion * 3, 38 + variacion * 2);
            }
            pixmap.drawPixel(x, y);
        }
    }

    private static void dibujarRelieve(Pixmap pixmap, boolean resaltada) {
        if (resaltada) {
            establecerColor(pixmap, 15, 58, 25);
            pixmap.drawRectangle(0, 0, ANCHO, ALTO);
            establecerColor(pixmap, 143, 239, 143);
            pixmap.drawLine(2, 2, ANCHO - 3, 2);
            pixmap.drawLine(2, 2, 2, ALTO - 3);
            establecerColor(pixmap, 29, 100, 45);
            pixmap.drawLine(2, ALTO - 3, ANCHO - 3, ALTO - 3);
            pixmap.drawLine(ANCHO - 3, 2, ANCHO - 3, ALTO - 3);
            establecerColor(pixmap, 70, 181, 82);
            pixmap.drawRectangle(3, 3, ANCHO - 6, ALTO - 6);
            establecerColor(pixmap, 25, 82, 37);
            pixmap.drawRectangle(5, 5, ANCHO - 10, ALTO - 10);
        } else {
            establecerColor(pixmap, 126, 124, 115);
            pixmap.drawLine(1, 1, ANCHO - 2, 1);
            pixmap.drawLine(1, 1, 1, ALTO - 2);
            establecerColor(pixmap, 22, 23, 22);
            pixmap.drawLine(1, ALTO - 2, ANCHO - 2, ALTO - 2);
            pixmap.drawLine(ANCHO - 2, 1, ANCHO - 2, ALTO - 2);
            establecerColor(pixmap, 91, 90, 83);
            pixmap.drawRectangle(3, 3, ANCHO - 6, ALTO - 6);
        }
    }

    private static void dibujarLineasDecorativas(Pixmap pixmap, boolean resaltada) {
        if (resaltada) {
            establecerColor(pixmap, 113, 207, 121);
        } else {
            establecerColor(pixmap, 112, 111, 102);
        }
        pixmap.drawLine(9, 5, ANCHO - 10, 5);
        pixmap.drawLine(9, ALTO - 7, ANCHO - 10, ALTO - 7);
        if (resaltada) {
            establecerColor(pixmap, 27, 91, 42);
        } else {
            establecerColor(pixmap, 32, 33, 32);
        }
        pixmap.drawLine(9, 6, ANCHO - 10, 6);
        pixmap.drawLine(9, ALTO - 6, ANCHO - 10, ALTO - 6);
    }

    private static void establecerColor(Pixmap pixmap, int rojo, int verde, int azul) {
        pixmap.setColor(rojo / 255f, verde / 255f, azul / 255f, 1);
    }
}
