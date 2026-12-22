package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class PantallaMenu extends PantallaConFondo {
    private static final int ANCHO_VIRTUAL = 800;
    private static final int ALTO_VIRTUAL = 600;
    private static final int CANTIDAD_BOTONES = 2;
    private static final float ANCHO_BOTON = 310;
    private static final float ALTO_BOTON = 56;
    private static final float POSICION_X_BOTON = (ANCHO_VIRTUAL - ANCHO_BOTON) / 2;
    private static final float POSICION_Y_PRIMER_BOTON = 280;
    private static final float SEPARACION_BOTONES = 70;
    private static final float DURACION_ENTRADA = 0.75f;
    private static final int TAMANIO_FUENTE = 24;
    private static final String RUTA_FUENTE =
            "docs/Fonts/EBGaramond-Italic-VariableFont_wght.ttf";

    private final FitViewport vistaMenu;
    private final ShapeRenderer formas;
    private final SpriteBatch loteTexto;
    private final BitmapFont fuente;
    private final InputAdapter manejadorEntrada;
    private int opcionSeleccionada;
    private float tiempoEntrada;

    public PantallaMenu() {
        super("docs/Sprites/Menu.jpeg", 0.32f);
        vistaMenu = new FitViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL);
        formas = new ShapeRenderer();
        loteTexto = new SpriteBatch();
        fuente = crearFuente();
        manejadorEntrada = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                boolean moverArriba = keycode == Input.Keys.UP;
                boolean moverAbajo = keycode == Input.Keys.DOWN;
                boolean manejada = moverArriba || moverAbajo;
                if (moverArriba) {
                    opcionSeleccionada =
                            (opcionSeleccionada + CANTIDAD_BOTONES - 1) % CANTIDAD_BOTONES;
                } else if (moverAbajo) {
                    opcionSeleccionada = (opcionSeleccionada + 1) % CANTIDAD_BOTONES;
                }
                return manejada;
            }

            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                Vector2 posicion = vistaMenu.unproject(new Vector2(x, y));
                int opcion = buscarOpcion(posicion.x, posicion.y);
                boolean botonPresionado = opcion >= 0;
                if (botonPresionado) {
                    opcionSeleccionada = opcion;
                }
                return botonPresionado;
            }

            @Override
            public boolean mouseMoved(int x, int y) {
                Vector2 posicion = vistaMenu.unproject(new Vector2(x, y));
                int opcion = buscarOpcion(posicion.x, posicion.y);
                boolean sobreBoton = opcion >= 0;
                if (sobreBoton) {
                    opcionSeleccionada = opcion;
                }
                return sobreBoton;
            }
        };
        opcionSeleccionada = 0;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(manejadorEntrada);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void render(float delta) {
        tiempoEntrada = Math.min(tiempoEntrada + delta, DURACION_ENTRADA);
        super.render(delta);
        vistaMenu.apply();
        formas.setProjectionMatrix(vistaMenu.getCamera().combined);
        dibujarBotones();
    }

    @Override
    public void resize(int ancho, int alto) {
        super.resize(ancho, alto);
        vistaMenu.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        super.dispose();
        formas.dispose();
        loteTexto.dispose();
        fuente.dispose();
    }

    private void dibujarBotones() {
        formas.begin(ShapeRenderer.ShapeType.Filled);
        for (int opcion = 0; opcion < CANTIDAD_BOTONES; opcion++) {
            boolean seleccionada = opcion == opcionSeleccionada;
            float posicionX = posicionXBoton(opcion);
            if (seleccionada) {
                formas.setColor(0.02f, 0.24f, 0.09f, 0.96f);
            } else {
                formas.setColor(0.04f, 0.04f, 0.04f, 0.88f);
            }
            formas.rect(posicionX, posicionYBoton(opcion), ANCHO_BOTON, ALTO_BOTON);
        }
        formas.end();

        formas.begin(ShapeRenderer.ShapeType.Line);
        for (int opcion = 0; opcion < CANTIDAD_BOTONES; opcion++) {
            boolean seleccionada = opcion == opcionSeleccionada;
            float posicionX = posicionXBoton(opcion);
            if (seleccionada) {
                formas.setColor(Color.GOLD);
            } else {
                formas.setColor(0.48f, 0.39f, 0.19f, 1);
            }
            formas.rect(posicionX, posicionYBoton(opcion), ANCHO_BOTON, ALTO_BOTON);
            formas.rect(
                    posicionX + 4,
                    posicionYBoton(opcion) + 4,
                    ANCHO_BOTON - 8,
                    ALTO_BOTON - 8
            );
        }
        formas.end();

        loteTexto.setProjectionMatrix(vistaMenu.getCamera().combined);
        loteTexto.begin();
        for (int opcion = 0; opcion < CANTIDAD_BOTONES; opcion++) {
            boolean seleccionada = opcion == opcionSeleccionada;
            if (seleccionada) {
                fuente.setColor(0.75f, 1, 0.75f, 1);
            } else {
                fuente.setColor(0.78f, 0.76f, 0.69f, 1);
            }
            String texto = textoBoton(opcion);
            GlyphLayout distribucion = new GlyphLayout(fuente, texto);
            float posicionXTexto =
                    posicionXBoton(opcion) + (ANCHO_BOTON - distribucion.width) / 2;
            float posicionYTexto =
                    posicionYBoton(opcion) + (ALTO_BOTON + distribucion.height) / 2;
            fuente.draw(loteTexto, distribucion, posicionXTexto, posicionYTexto);
        }
        loteTexto.end();
    }

    private int buscarOpcion(float x, float y) {
        int opcionEncontrada = -1;
        for (int opcion = 0; opcion < CANTIDAD_BOTONES; opcion++) {
            float posicionY = posicionYBoton(opcion);
            float posicionX = posicionXBoton(opcion);
            boolean dentroDelBoton =
                    x >= posicionX
                            && x <= posicionX + ANCHO_BOTON
                            && y >= posicionY
                            && y <= posicionY + ALTO_BOTON;
            if (dentroDelBoton) {
                opcionEncontrada = opcion;
            }
        }
        return opcionEncontrada;
    }

    private float posicionXBoton(int opcion) {
        float progreso = tiempoEntrada / DURACION_ENTRADA;
        float progresoSuavizado = Interpolation.sineOut.apply(progreso);
        float posicionInicial = opcion == 0 ? -ANCHO_BOTON : ANCHO_VIRTUAL;
        return posicionInicial
                + (POSICION_X_BOTON - posicionInicial) * progresoSuavizado;
    }

    private float posicionYBoton(int opcion) {
        return POSICION_Y_PRIMER_BOTON - opcion * SEPARACION_BOTONES;
    }

    private String textoBoton(int opcion) {
        return opcion == 0 ? "NUEVA PARTIDA" : "CARGAR PARTIDA";
    }

    private BitmapFont crearFuente() {
        FreeTypeFontGenerator generador =
                new FreeTypeFontGenerator(Gdx.files.internal(RUTA_FUENTE));
        BitmapFont fuenteGenerada;
        try {
            FreeTypeFontGenerator.FreeTypeFontParameter parametros =
                    new FreeTypeFontGenerator.FreeTypeFontParameter();
            parametros.size = TAMANIO_FUENTE;
            fuenteGenerada = generador.generateFont(parametros);
        } finally {
            generador.dispose();
        }
        return fuenteGenerada;
    }
}
