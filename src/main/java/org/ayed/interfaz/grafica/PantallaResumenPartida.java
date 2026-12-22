package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.aplicacion.VistaPartida;

public class PantallaResumenPartida extends PantallaConFondo {
    private static final int ANCHO_VIRTUAL = 800;
    private static final int ALTO_VIRTUAL = 600;
    private static final int TAMANIO_FUENTE = 26;

    private final JuegoVentana juego;
    private final ServicioPartida servicio;
    private final boolean partidaNueva;
    private final FitViewport vista;
    private final SpriteBatch loteTexto;
    private final BitmapFont fuente;
    private final InputAdapter manejadorEntrada;

    public PantallaResumenPartida(
            JuegoVentana juego, ServicioPartida servicio, boolean partidaNueva) {
        super("docs/Sprites/Menu.jpeg", 0.32f);
        this.juego = juego;
        this.servicio = servicio;
        this.partidaNueva = partidaNueva;
        vista = new FitViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL);
        loteTexto = new SpriteBatch();
        fuente = FuenteInterfaz.crear(TAMANIO_FUENTE);
        manejadorEntrada = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                boolean volver = keycode == Input.Keys.ESCAPE;
                if (volver) {
                    PantallaResumenPartida.this.juego.mostrarMenu();
                }
                return volver;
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

    @Override
    public void render(float delta) {
        super.render(delta);
        vista.apply();
        loteTexto.setProjectionMatrix(vista.getCamera().combined);
        loteTexto.begin();
        VistaPartida vistaPartida = servicio.obtenerVistaPartida();
        String encabezado = partidaNueva ? "NUEVA PARTIDA INICIADA" : "PARTIDA CARGADA";
        dibujarTextoCentrado(encabezado, 440);
        dibujarTextoCentrado(
                "NIVEL: " + vistaPartida.obtenerNivelActual()
                        + " / " + vistaPartida.obtenerMaximoCombates(),
                365);
        dibujarTextoCentrado("ORO: " + vistaPartida.obtenerOro(), 320);
        dibujarTextoCentrado(
                "OBJETOS EN INVENTARIO: " + vistaPartida.obtenerInventario().size(),
                275);
        dibujarTextoCentrado("PANTALLA DE PREPARACION EN DESARROLLO", 160);
        dibujarTextoCentrado("PRESIONA ESC PARA VOLVER AL MENU", 105);
        loteTexto.end();
    }

    @Override
    public void resize(int ancho, int alto) {
        super.resize(ancho, alto);
        vista.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        super.dispose();
        loteTexto.dispose();
        fuente.dispose();
    }

    private void dibujarTextoCentrado(String texto, float posicionY) {
        GlyphLayout distribucion = new GlyphLayout(fuente, texto);
        float posicionX = (ANCHO_VIRTUAL - distribucion.width) / 2;
        fuente.draw(loteTexto, distribucion, posicionX, posicionY);
    }
}
