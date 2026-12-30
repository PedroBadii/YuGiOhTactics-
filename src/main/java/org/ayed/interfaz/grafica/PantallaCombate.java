package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.ayed.aplicacion.EstadoPartidaAplicacion;
import org.ayed.aplicacion.FalloAplicacion;
import org.ayed.aplicacion.ResultadoCombateAplicacion;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.aplicacion.VistaCombate;
import org.ayed.aplicacion.VistaPartida;

final class PantallaCombate extends ScreenAdapter {
    private static final int ANCHO_VIRTUAL = 800;
    private static final int ALTO_VIRTUAL = 600;
    private static final int TAMANIO_CASILLA = 64;
    private static final int CANTIDAD_FILAS = 8;
    private static final int CANTIDAD_COLUMNAS = 8;
    private static final int POSICION_X_TABLERO =
            (ANCHO_VIRTUAL - TAMANIO_CASILLA * CANTIDAD_COLUMNAS) / 2;
    private static final int POSICION_Y_TABLERO = 40;
    private static final int ANCHO_TABLERO = TAMANIO_CASILLA * CANTIDAD_COLUMNAS;
    private static final int ALTO_TABLERO = TAMANIO_CASILLA * CANTIDAD_FILAS;
    private static final int ALTO_BARRA_SUPERIOR = 40;
    private static final int INTERVALO_AVANCE_MS = 650;
    private static final int CANTIDAD_COMPONENTES_VISIBLE = 6;

    private final JuegoVentana juego;
    private final ServicioPartida servicio;
    private final FitViewport vista;
    private final ShapeRenderer formas;
    private final SpriteBatch lote;
    private final BitmapFont fuente;
    private final Texture atlasCartas;
    private final Map<String, TextureRegion> retratosCampeones;
    private final InputAdapter manejadorEntrada;
    private VistaCombate vistaCombate;
    private VistaPartida vistaPartida;
    private ResultadoCombateAplicacion resultado;
    private int primerComponenteVisible;
    private int opcionComponente;
    private float tiempoAcumulado;
    private boolean errorDeAvance;
    private String mensajeError;

    PantallaCombate(JuegoVentana juego, ServicioPartida servicio) {
        if (juego == null || servicio == null) {
            throw new IllegalArgumentException();
        }
        this.juego = juego;
        this.servicio = servicio;
        vista = new FitViewport(ANCHO_VIRTUAL, ALTO_VIRTUAL);
        Map<String, MapaSpritesCampeones.Coordenada> mapaSprites =
                MapaSpritesCampeones.parsear(
                        Gdx.files.internal("interfaz/campeones.csv").readString("UTF-8"));
        atlasCartas = new Texture(Gdx.files.internal("docs/Sprites/Cartas.png"));
        atlasCartas.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest);
        retratosCampeones = crearRetratos(mapaSprites);
        formas = new ShapeRenderer();
        lote = new SpriteBatch();
        fuente = FuenteInterfaz.crear(14);
        vistaCombate = servicio.obtenerVistaCombate();
        vistaPartida = servicio.obtenerVistaPartida();
        primerComponenteVisible = 0;
        opcionComponente = 0;
        manejadorEntrada = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                boolean manejada = false;
                if (servicio.obtenerEstado() != EstadoPartidaAplicacion.COMBATE) {
                    if (vistaPartida.hayRecompensaPendiente()
                            && (keycode == Input.Keys.UP || keycode == Input.Keys.LEFT)) {
                        moverSeleccionRecompensa(-1);
                        manejada = true;
                    } else if (vistaPartida.hayRecompensaPendiente()
                            && (keycode == Input.Keys.DOWN || keycode == Input.Keys.RIGHT)) {
                        moverSeleccionRecompensa(1);
                        manejada = true;
                    } else if (vistaPartida.hayRecompensaPendiente()
                            && keycode == Input.Keys.ENTER) {
                        reclamarRecompensa();
                        manejada = true;
                    } else if (keycode == Input.Keys.ENTER) {
                        confirmarPantallaResultado();
                        manejada = true;
                    }
                }
                return manejada;
            }

            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                boolean manejada = button == Input.Buttons.LEFT;
                if (manejada && servicio.obtenerEstado() != EstadoPartidaAplicacion.COMBATE) {
                    Vector2 posicion = vista.unproject(new Vector2(x, y));
                    if (vistaPartida.hayRecompensaPendiente()) {
                        elegirRecompensaEn(posicion.x, posicion.y);
                    } else if (estaSobreBotonResultado(posicion.x, posicion.y)) {
                        confirmarPantallaResultado();
                    }
                }
                return manejada;
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                boolean manejado = servicio.obtenerEstado() != EstadoPartidaAplicacion.COMBATE
                        && vistaPartida.hayRecompensaPendiente();
                if (manejado && amountY != 0) {
                    moverSeleccionRecompensa(amountY > 0 ? 1 : -1);
                }
                return manejado;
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
        actualizarCombate(delta);
        Gdx.gl.glClearColor(0.035f, 0.035f, 0.04f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        vista.apply();
        dibujarFormas();
        dibujarRetratos();
        if (servicio.obtenerEstado() != EstadoPartidaAplicacion.COMBATE) {
            dibujarModalResultado();
        }
        dibujarTextos();
    }

    @Override
    public void resize(int ancho, int alto) {
        vista.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        formas.dispose();
        lote.dispose();
        fuente.dispose();
        atlasCartas.dispose();
    }

    private void actualizarCombate(float delta) {
        if (servicio.obtenerEstado() == EstadoPartidaAplicacion.COMBATE && !errorDeAvance) {
            tiempoAcumulado += delta;
            if (tiempoAcumulado >= INTERVALO_AVANCE_MS / 1000f) {
                tiempoAcumulado -= INTERVALO_AVANCE_MS / 1000f;
                avanzarCiclo();
            }
        }
    }

    private void avanzarCiclo() {
        boolean avanzado = false;
        try {
            servicio.avanzarCiclo();
            avanzado = true;
        } catch (FalloAplicacion fallo) {
            errorDeAvance = true;
            mensajeError = MensajesArena.paraFallo(fallo.obtenerCodigo());
        }
        if (avanzado) {
            vistaCombate = servicio.obtenerVistaCombate();
            vistaPartida = servicio.obtenerVistaPartida();
            if (servicio.obtenerEstado() != EstadoPartidaAplicacion.COMBATE) {
                resultado = servicio.obtenerResultadoUltimoCombate();
                opcionComponente = 0;
                primerComponenteVisible = 0;
            }
        }
    }

    private void dibujarFormas() {
        formas.begin(ShapeRenderer.ShapeType.Filled);
        formas.setColor(0.035f, 0.035f, 0.04f, 1);
        formas.rect(0, 0, ANCHO_VIRTUAL, ALTO_VIRTUAL);
        dibujarPaneles();
        dibujarTablero();
        dibujarFichasYBarras();
        formas.end();
    }

    private void dibujarModalResultado() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        formas.begin(ShapeRenderer.ShapeType.Filled);
        dibujarContenedorModalResultado();
        formas.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void dibujarContenedorModalResultado() {
        formas.setColor(0, 0, 0, 0.72f);
        formas.rect(0, 0, ANCHO_VIRTUAL, ALTO_VIRTUAL);
        formas.setColor(0.10f, 0.12f, 0.13f, 1);
        formas.rect(130, 105, 540, 390);
        formas.setColor(0.52f, 0.42f, 0.22f, 1);
        formas.rect(135, 110, 530, 380);
        formas.setColor(0.10f, 0.12f, 0.13f, 1);
        formas.rect(142, 117, 516, 366);
        if (vistaPartida.hayRecompensaPendiente()) {
            List<VistaPartida.Componente> componentes = vistaPartida.obtenerComponentes();
            int cantidadVisible = Math.min(
                    CANTIDAD_COMPONENTES_VISIBLE,
                    componentes.size() - primerComponenteVisible);
            for (int indice = 0; indice < cantidadVisible; indice++) {
                int y = posicionYComponente(indice);
                formas.setColor(
                        primerComponenteVisible + indice == opcionComponente
                                ? 0.43f
                                : 0.22f,
                        0.20f,
                        0.13f,
                        1);
                formas.rect(165, y, 470, 34);
            }
        } else {
            formas.setColor(0.22f, 0.20f, 0.16f, 1);
            formas.rect(300, 160, 200, 42);
        }
    }

    private void dibujarPaneles() {
        formas.setColor(0.11f, 0.12f, 0.13f, 1);
        formas.rect(0, ALTO_VIRTUAL - ALTO_BARRA_SUPERIOR, ANCHO_VIRTUAL, ALTO_BARRA_SUPERIOR);
    }

    private void dibujarTablero() {
        formas.setColor(0.16f, 0.10f, 0.055f, 1);
        formas.rect(
                POSICION_X_TABLERO - 16,
                POSICION_Y_TABLERO - 16,
                ANCHO_TABLERO + 32,
                ALTO_TABLERO + 32);
        formas.setColor(0.31f, 0.21f, 0.09f, 1);
        formas.rect(
                POSICION_X_TABLERO - 10,
                POSICION_Y_TABLERO - 10,
                ANCHO_TABLERO + 20,
                ALTO_TABLERO + 20);
        formas.setColor(0.69f, 0.51f, 0.25f, 1);
        formas.rect(POSICION_X_TABLERO, POSICION_Y_TABLERO, ANCHO_TABLERO, ALTO_TABLERO);
        for (int filaVisual = 0; filaVisual < CANTIDAD_FILAS; filaVisual++) {
            int filaModelo = CANTIDAD_FILAS - 1 - filaVisual;
            for (int columna = 0; columna < CANTIDAD_COLUMNAS; columna++) {
                int x = POSICION_X_TABLERO + columna * TAMANIO_CASILLA;
                int y = POSICION_Y_TABLERO + filaVisual * TAMANIO_CASILLA;
                boolean alternada = (filaVisual + columna) % 2 == 0;
                if (filaModelo >= CANTIDAD_FILAS / 2) {
                    formas.setColor(alternada ? 0.76f : 0.71f, alternada ? 0.59f : 0.53f, 0.30f, 1);
                } else {
                    formas.setColor(alternada ? 0.66f : 0.61f, alternada ? 0.47f : 0.42f, 0.23f, 1);
                }
                formas.rect(x + 1, y + 1, TAMANIO_CASILLA - 2, TAMANIO_CASILLA - 2);
            }
        }
    }

    private void dibujarFichasYBarras() {
        for (VistaCombate.Unidad unidad : vistaCombate.obtenerUnidades()) {
            if (unidad.fila() >= 0 && unidad.columna() >= 0) {
                int filaVisual = CANTIDAD_FILAS - 1 - unidad.fila();
                int x = POSICION_X_TABLERO + unidad.columna() * TAMANIO_CASILLA;
                int y = POSICION_Y_TABLERO + filaVisual * TAMANIO_CASILLA;
                formas.setColor(
                        unidad.aliada() ? 0.10f : 0.55f,
                        0.18f,
                        unidad.aliada() ? 0.63f : 0.15f,
                        1);
                formas.rect(x + 3, y + 3, TAMANIO_CASILLA - 6, TAMANIO_CASILLA - 6);
                int anchoVida = anchoBarra(unidad.vidaActual(), unidad.vidaMaxima());
                int anchoMana = anchoBarra(
                        unidad.manaActual(),
                        unidad.estadisticas().manaMaximo());
                formas.setColor(0.08f, 0.08f, 0.08f, 1);
                formas.rect(x + 6, y + 6, TAMANIO_CASILLA - 12, 5);
                formas.setColor(
                        unidad.viva() ? 0.20f : 0.45f,
                        unidad.viva() ? 0.78f : 0.12f,
                        0.22f,
                        1);
                formas.rect(x + 6, y + 6, anchoVida, 5);
                formas.setColor(0.08f, 0.08f, 0.08f, 1);
                formas.rect(x + 6, y + 1, TAMANIO_CASILLA - 12, 4);
                formas.setColor(0.22f, 0.58f, 0.90f, 1);
                formas.rect(x + 6, y + 1, anchoMana, 4);
            }
        }
    }

    private int anchoBarra(int valor, int maximo) {
        int ancho = 0;
        if (maximo > 0 && valor > 0) {
            ancho = Math.min(
                    TAMANIO_CASILLA - 12,
                    Math.max(1, (TAMANIO_CASILLA - 12) * valor / maximo));
        }
        return ancho;
    }

    private void dibujarTextos() {
        lote.setProjectionMatrix(vista.getCamera().combined);
        lote.begin();
        fuente.setColor(Color.GOLD);
        dibujarTextoCentrado(
                "COMBATE  |  NIVEL " + vistaCombate.obtenerNivel()
                        + "  |  CICLO " + vistaCombate.obtenerCiclo(),
                586);
        dibujarEstadoAvance();
        if (servicio.obtenerEstado() != EstadoPartidaAplicacion.COMBATE) {
            dibujarTextosModalResultado();
        }
        lote.end();
    }

    private void dibujarRetratos() {
        lote.setProjectionMatrix(vista.getCamera().combined);
        lote.begin();
        for (VistaCombate.Unidad unidad : vistaCombate.obtenerUnidades()) {
            if (unidad.fila() >= 0 && unidad.columna() >= 0) {
                TextureRegion retrato = retratosCampeones.get(unidad.nombre());
                if (retrato == null) {
                    throw new IllegalStateException(
                            "No hay sprite configurado para el campeón " + unidad.nombre() + ".");
                }
                int filaVisual = CANTIDAD_FILAS - 1 - unidad.fila();
                int xCelda = POSICION_X_TABLERO + unidad.columna() * TAMANIO_CASILLA;
                int yCelda = POSICION_Y_TABLERO + filaVisual * TAMANIO_CASILLA;
                int anchoMaximo = TAMANIO_CASILLA - 8;
                int altoMaximo = TAMANIO_CASILLA - 18;
                float escala = Math.min(
                        anchoMaximo / (float) retrato.getRegionWidth(),
                        altoMaximo / (float) retrato.getRegionHeight());
                float ancho = retrato.getRegionWidth() * escala;
                float alto = retrato.getRegionHeight() * escala;
                float x = xCelda + (TAMANIO_CASILLA - ancho) / 2;
                float y = yCelda + 13 + (altoMaximo - alto) / 2;
                lote.draw(retrato, x, y, ancho, alto);
            }
        }
        lote.end();
    }

    private void dibujarEstadoAvance() {
        if (errorDeAvance) {
            fuente.setColor(new Color(1, 0.48f, 0.42f, 1));
            dibujarTexto(mensajeError, 18, 18);
        }
    }

    private void dibujarTextosModalResultado() {
        fuente.setColor(Color.GOLD);
        if (vistaPartida.hayRecompensaPendiente()) {
            dibujarTextoCentrado("VICTORIA - ELIGE UNA RECOMPENSA", 455);
            fuente.setColor(0.88f, 0.84f, 0.75f, 1);
            List<VistaPartida.Componente> componentes = vistaPartida.obtenerComponentes();
            int cantidadVisible = Math.min(
                    CANTIDAD_COMPONENTES_VISIBLE,
                    componentes.size() - primerComponenteVisible);
            for (int indice = 0; indice < cantidadVisible; indice++) {
                int indiceComponente = primerComponenteVisible + indice;
                VistaPartida.Componente componente = componentes.get(indiceComponente);
                String signo = componente.bonificacion() >= 0 ? "+" : "";
                String texto = componente.nombre()
                        + "  "
                        + signo
                        + componente.bonificacion()
                        + " "
                        + componente.estadistica();
                fuente.setColor(indiceComponente == opcionComponente ? Color.GOLD : Color.WHITE);
                dibujarTexto(texto, 180, posicionYComponente(indice) + 11);
            }
            fuente.setColor(0.78f, 0.78f, 0.73f, 1);
            dibujarTextoCentrado("FLECHAS PARA ELEGIR  |  ENTER O CLIC PARA CONFIRMAR", 132);
        } else {
            String titulo;
            if (servicio.obtenerEstado() == EstadoPartidaAplicacion.PERDIDA) {
                titulo = "DERROTA";
            } else if (servicio.obtenerEstado() == EstadoPartidaAplicacion.COMPLETADA) {
                titulo = "PARTIDA COMPLETADA";
            } else if (resultado == ResultadoCombateAplicacion.EMPATE) {
                titulo = "COMBATE TERMINADO EN EMPATE";
            } else {
                titulo = "COMBATE TERMINADO";
            }
            dibujarTextoCentrado(titulo, 355);
            fuente.setColor(0.88f, 0.84f, 0.75f, 1);
            String accion = servicio.obtenerEstado() == EstadoPartidaAplicacion.PREPARACION
                    ? "CONTINUAR"
                    : "VOLVER AL MENU";
            dibujarTextoCentrado(accion, 178);
            dibujarTextoCentrado("ENTER O CLIC", 140);
        }
    }

    private void dibujarTextoCentrado(String texto, float y) {
        GlyphLayout distribucion = new GlyphLayout(fuente, texto);
        float x = (ANCHO_VIRTUAL - distribucion.width) / 2;
        dibujarTexto(texto, x, y);
    }

    private void dibujarTexto(String texto, float x, float y) {
        fuente.draw(lote, texto, x, y);
    }

    private int posicionYComponente(int indiceVisible) {
        int posicion = 390 - indiceVisible * 42;
        return posicion;
    }

    private void elegirRecompensaEn(float x, float y) {
        List<VistaPartida.Componente> componentes = vistaPartida.obtenerComponentes();
        int cantidadVisible = Math.min(
                CANTIDAD_COMPONENTES_VISIBLE,
                componentes.size() - primerComponenteVisible);
        for (int indice = 0; indice < cantidadVisible; indice++) {
            int posicionY = posicionYComponente(indice);
            if (x >= 165 && x <= 635 && y >= posicionY && y <= posicionY + 34) {
                opcionComponente = primerComponenteVisible + indice;
                reclamarRecompensa();
            }
        }
    }

    private void reclamarRecompensa() {
        boolean reclamada = false;
        try {
            servicio.reclamarRecompensaDeVictoria(opcionComponente);
            reclamada = true;
        } catch (FalloAplicacion fallo) {
            mensajeError = MensajesArena.paraFallo(fallo.obtenerCodigo());
            errorDeAvance = true;
        }
        if (reclamada) {
            vistaPartida = servicio.obtenerVistaPartida();
            if (servicio.obtenerEstado() == EstadoPartidaAplicacion.PREPARACION) {
                juego.mostrarArena();
            }
        }
    }

    private void moverSeleccionRecompensa(float direccion) {
        int cantidad = vistaPartida.obtenerComponentes().size();
        if (cantidad > 0) {
            int desplazamiento = direccion > 0 ? 1 : -1;
            opcionComponente = Math.max(
                    0,
                    Math.min(cantidad - 1, opcionComponente + desplazamiento));
            int ultimoPrimerComponente = Math.max(0, cantidad - CANTIDAD_COMPONENTES_VISIBLE);
            if (opcionComponente < primerComponenteVisible) {
                primerComponenteVisible = opcionComponente;
            } else if (opcionComponente >= primerComponenteVisible + CANTIDAD_COMPONENTES_VISIBLE) {
                primerComponenteVisible = Math.min(
                        ultimoPrimerComponente,
                        opcionComponente - CANTIDAD_COMPONENTES_VISIBLE + 1);
            }
        }
    }

    private boolean estaSobreBotonResultado(float x, float y) {
        boolean sobreBoton = x >= 300 && x <= 500 && y >= 160 && y <= 202;
        return sobreBoton;
    }

    private void confirmarPantallaResultado() {
        if (!vistaPartida.hayRecompensaPendiente()) {
            if (servicio.obtenerEstado() == EstadoPartidaAplicacion.PREPARACION) {
                juego.mostrarArena();
            } else {
                juego.mostrarMenu();
            }
        }
    }

    private Map<String, TextureRegion> crearRetratos(
            Map<String, MapaSpritesCampeones.Coordenada> mapaSprites) {
        Map<String, TextureRegion> retratos = new HashMap<>();
        int anchoAtlas = atlasCartas.getWidth();
        int altoAtlas = atlasCartas.getHeight();
        for (Map.Entry<String, MapaSpritesCampeones.Coordenada> entrada : mapaSprites.entrySet()) {
            MapaSpritesCampeones.RectanguloAtlas rectangulo =
                    MapaSpritesCampeones.obtenerRectangulo(
                            entrada.getValue(),
                            anchoAtlas,
                            altoAtlas);
            TextureRegion retrato = new TextureRegion(
                    atlasCartas,
                    rectangulo.x(),
                    rectangulo.y(),
                    rectangulo.ancho(),
                    rectangulo.alto());
            retratos.put(entrada.getKey(), retrato);
        }
        return Map.copyOf(retratos);
    }
}
