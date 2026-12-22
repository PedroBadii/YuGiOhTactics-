package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.util.Locale;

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

    private final JuegoVentana juego;
    private final FitViewport vistaMenu;
    private final SpriteBatch loteTexto;
    private final BitmapFont fuente;
    private final Texture botonNormal;
    private final Texture botonSeleccionado;
    private final InputAdapter manejadorEntrada;
    private int opcionSeleccionada;
    private float tiempoEntrada;
    private String mensaje;

    public PantallaMenu(JuegoVentana juego) {
        super("docs/Sprites/Menu.jpeg", 0.32f);
        this.juego = juego;
        vistaMenu = new FitViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL);
        loteTexto = new SpriteBatch();
        fuente = FuenteInterfaz.crear(TAMANIO_FUENTE);
        fuente.getRegion().getTexture().setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        botonNormal = TexturaBotonMenu.crear(false);
        botonSeleccionado = TexturaBotonMenu.crear(true);
        manejadorEntrada = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                boolean moverArriba = keycode == Input.Keys.UP;
                boolean moverAbajo = keycode == Input.Keys.DOWN;
                boolean confirmar = keycode == Input.Keys.ENTER;
                boolean manejada = moverArriba || moverAbajo || confirmar;
                if (moverArriba) {
                    opcionSeleccionada =
                            (opcionSeleccionada + CANTIDAD_BOTONES - 1) % CANTIDAD_BOTONES;
                } else if (moverAbajo) {
                    opcionSeleccionada = (opcionSeleccionada + 1) % CANTIDAD_BOTONES;
                } else if (confirmar) {
                    PantallaMenu.this.juego.elegirOpcionMenu(opcionSeleccionada);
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
                    PantallaMenu.this.juego.elegirOpcionMenu(opcion);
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

    public void mostrarMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    @Override
    public void render(float delta) {
        tiempoEntrada = Math.min(tiempoEntrada + delta, DURACION_ENTRADA);
        super.render(delta);
        vistaMenu.apply();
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
        loteTexto.dispose();
        fuente.dispose();
        botonNormal.dispose();
        botonSeleccionado.dispose();
    }

    private void dibujarBotones() {
        loteTexto.setProjectionMatrix(vistaMenu.getCamera().combined);
        loteTexto.begin();
        for (int opcion = 0; opcion < CANTIDAD_BOTONES; opcion++) {
            boolean seleccionada = opcion == opcionSeleccionada;
            if (seleccionada) {
                fuente.setColor(0.72f, 1, 0.74f, 1);
            } else {
                fuente.setColor(0.83f, 0.83f, 0.78f, 1);
            }
            Texture textura = seleccionada ? botonSeleccionado : botonNormal;
            loteTexto.draw(
                    textura,
                    posicionXBoton(opcion),
                    posicionYBoton(opcion),
                    ANCHO_BOTON,
                    ALTO_BOTON);
            String texto = textoBoton(opcion);
            GlyphLayout distribucion = new GlyphLayout(fuente, texto);
            float posicionXTexto =
                    posicionXBoton(opcion) + (ANCHO_BOTON - distribucion.width) / 2;
            float posicionYTexto =
                    posicionYBoton(opcion) + (ALTO_BOTON + distribucion.height) / 2;
            fuente.draw(loteTexto, distribucion, posicionXTexto, posicionYTexto);
        }
        if (mensaje != null) {
            fuente.setColor(Color.GOLD);
            GlyphLayout distribucion = new GlyphLayout(fuente, mensaje.toUpperCase(Locale.ROOT));
            float posicionXTexto = (ANCHO_VIRTUAL - distribucion.width) / 2;
            fuente.draw(loteTexto, distribucion, posicionXTexto, 112);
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
}
