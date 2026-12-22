package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.util.List;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.aplicacion.VistaPartida;

public class PantallaSeleccionComponentes extends PantallaConFondo {
    private static final int ANCHO_VIRTUAL = 800;
    private static final int ALTO_VIRTUAL = 600;
    private static final float ANCHO_OPCION = 500;
    private static final float ALTO_OPCION = 46;
    private static final float POSICION_X_OPCION = (ANCHO_VIRTUAL - ANCHO_OPCION) / 2;
    private static final float POSICION_Y_PRIMERA_OPCION = 365;
    private static final float SEPARACION_OPCIONES = 58;
    private static final int TAMANIO_FUENTE = 20;

    private final JuegoVentana juego;
    private final ServicioPartida servicio;
    private final List<VistaPartida.Componente> componentes;
    private final FitViewport vista;
    private final ShapeRenderer formas;
    private final SpriteBatch loteTexto;
    private final BitmapFont fuente;
    private final InputAdapter manejadorEntrada;
    private int opcionSeleccionada;

    public PantallaSeleccionComponentes(JuegoVentana juego, ServicioPartida servicio) {
        super("docs/Sprites/Menu.jpeg", 0.32f);
        this.juego = juego;
        this.servicio = servicio;
        componentes = servicio.obtenerVistaPartida().obtenerComponentes();
        vista = new FitViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL);
        formas = new ShapeRenderer();
        loteTexto = new SpriteBatch();
        fuente = FuenteInterfaz.crear(TAMANIO_FUENTE);
        manejadorEntrada = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                boolean moverArriba = keycode == Input.Keys.UP;
                boolean moverAbajo = keycode == Input.Keys.DOWN;
                boolean confirmar = keycode == Input.Keys.ENTER;
                boolean volver = keycode == Input.Keys.ESCAPE;
                boolean manejada = moverArriba || moverAbajo || confirmar || volver;
                if (moverArriba) {
                    opcionSeleccionada = (opcionSeleccionada + componentes.size() - 1)
                            % componentes.size();
                } else if (moverAbajo) {
                    opcionSeleccionada = (opcionSeleccionada + 1) % componentes.size();
                } else if (confirmar) {
                    PantallaSeleccionComponentes.this.seleccionarComponente();
                } else if (volver) {
                    PantallaSeleccionComponentes.this.juego.mostrarMenu();
                }
                return manejada;
            }

            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                Vector2 posicion = vista.unproject(new Vector2(x, y));
                int opcion = buscarOpcion(posicion.x, posicion.y);
                boolean botonPresionado = opcion >= 0;
                if (botonPresionado) {
                    opcionSeleccionada = opcion;
                    PantallaSeleccionComponentes.this.seleccionarComponente();
                }
                return botonPresionado;
            }

            @Override
            public boolean mouseMoved(int x, int y) {
                Vector2 posicion = vista.unproject(new Vector2(x, y));
                int opcion = buscarOpcion(posicion.x, posicion.y);
                boolean sobreOpcion = opcion >= 0;
                if (sobreOpcion) {
                    opcionSeleccionada = opcion;
                }
                return sobreOpcion;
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
        super.render(delta);
        vista.apply();
        formas.setProjectionMatrix(vista.getCamera().combined);
        dibujarOpciones();
    }

    @Override
    public void resize(int ancho, int alto) {
        super.resize(ancho, alto);
        vista.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        super.dispose();
        formas.dispose();
        loteTexto.dispose();
        fuente.dispose();
    }

    private void dibujarOpciones() {
        formas.begin(ShapeRenderer.ShapeType.Filled);
        for (int indice = 0; indice < componentes.size(); indice++) {
            boolean seleccionada = indice == opcionSeleccionada;
            if (seleccionada) {
                formas.setColor(0.02f, 0.24f, 0.09f, 0.96f);
            } else {
                formas.setColor(0.04f, 0.04f, 0.04f, 0.88f);
            }
            formas.rect(
                    POSICION_X_OPCION,
                    posicionYOpcion(indice),
                    ANCHO_OPCION,
                    ALTO_OPCION);
        }
        formas.end();

        formas.begin(ShapeRenderer.ShapeType.Line);
        for (int indice = 0; indice < componentes.size(); indice++) {
            boolean seleccionada = indice == opcionSeleccionada;
            if (seleccionada) {
                formas.setColor(Color.GOLD);
            } else {
                formas.setColor(0.48f, 0.39f, 0.19f, 1);
            }
            formas.rect(
                    POSICION_X_OPCION,
                    posicionYOpcion(indice),
                    ANCHO_OPCION,
                    ALTO_OPCION);
        }
        formas.end();

        loteTexto.setProjectionMatrix(vista.getCamera().combined);
        loteTexto.begin();
        dibujarTextoCentrado(
                "ELIGE UN COMPONENTE INICIAL",
                530,
                1,
                0.85f,
                0.55f,
                1);
        dibujarTextoCentrado(
                "COMPONENTES POR ELEGIR: "
                        + servicio.obtenerComponentesInicialesRestantes(),
                495,
                0.82f,
                0.78f,
                0.62f,
                1);
        for (int indice = 0; indice < componentes.size(); indice++) {
            boolean seleccionada = indice == opcionSeleccionada;
            if (seleccionada) {
                fuente.setColor(0.75f, 1, 0.75f, 1);
            } else {
                fuente.setColor(0.78f, 0.76f, 0.69f, 1);
            }
            GlyphLayout distribucion = new GlyphLayout(fuente, textoComponente(indice));
            float posicionXTexto =
                    POSICION_X_OPCION + (ANCHO_OPCION - distribucion.width) / 2;
            float posicionYTexto =
                    posicionYOpcion(indice) + (ALTO_OPCION + distribucion.height) / 2;
            fuente.draw(loteTexto, distribucion, posicionXTexto, posicionYTexto);
        }
        dibujarTextoCentrado("FLECHAS PARA ELEGIR  |  ENTER PARA CONFIRMAR", 72, 0.82f, 0.78f, 0.62f, 1);
        loteTexto.end();
    }

    private void dibujarTextoCentrado(
            String texto, float posicionY, float rojo, float verde, float azul, float alfa) {
        fuente.setColor(rojo, verde, azul, alfa);
        GlyphLayout distribucion = new GlyphLayout(fuente, texto);
        float posicionX = (ANCHO_VIRTUAL - distribucion.width) / 2;
        fuente.draw(loteTexto, distribucion, posicionX, posicionY);
    }

    private void seleccionarComponente() {
        juego.elegirComponenteInicial(opcionSeleccionada);
        if (servicio.obtenerComponentesInicialesRestantes() > 0) {
            opcionSeleccionada = 0;
        }
    }

    private int buscarOpcion(float x, float y) {
        int opcionEncontrada = -1;
        for (int indice = 0; indice < componentes.size(); indice++) {
            float posicionY = posicionYOpcion(indice);
            boolean dentroDeOpcion =
                    x >= POSICION_X_OPCION
                            && x <= POSICION_X_OPCION + ANCHO_OPCION
                            && y >= posicionY
                            && y <= posicionY + ALTO_OPCION;
            if (dentroDeOpcion) {
                opcionEncontrada = indice;
            }
        }
        return opcionEncontrada;
    }

    private String textoComponente(int indice) {
        VistaPartida.Componente componente = componentes.get(indice);
        String signo = componente.bonificacion() >= 0 ? "+" : "";
        return componente.nombre()
                + "   "
                + signo
                + componente.bonificacion()
                + " "
                + componente.estadistica();
    }

    private float posicionYOpcion(int indice) {
        return POSICION_Y_PRIMERA_OPCION - indice * SEPARACION_OPCIONES;
    }
}
