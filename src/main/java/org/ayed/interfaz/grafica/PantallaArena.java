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
import java.util.Optional;
import org.ayed.aplicacion.ServicioPartida;
import org.ayed.aplicacion.VistaPartida;

public class PantallaArena extends ScreenAdapter {
    private static final int ANCHO_VIRTUAL = 800;
    private static final int ALTO_VIRTUAL = 600;
    private static final int ANCHO_PANEL_LATERAL = 180;
    private static final int ALTO_ZONA_CENTRAL = 384;
    private static final int ALTO_ZONA_INFERIOR = 176;
    private static final int TAMANIO_CASILLA = 42;
    private static final int CANTIDAD_FILAS = 8;
    private static final int CANTIDAD_COLUMNAS = 8;
    private static final int ANCHO_TABLERO = TAMANIO_CASILLA * CANTIDAD_COLUMNAS;
    private static final int ALTO_TABLERO = TAMANIO_CASILLA * CANTIDAD_FILAS;
    private static final int POSICION_X_TABLERO = (ANCHO_VIRTUAL - ANCHO_TABLERO) / 2;
    private static final int POSICION_Y_TABLERO = ALTO_ZONA_INFERIOR + 24;
    private static final int POSICION_Y_ZONA_CENTRAL = ALTO_ZONA_INFERIOR;
    private static final int POSICION_Y_BARRA_SUPERIOR =
            ALTO_ZONA_INFERIOR + ALTO_ZONA_CENTRAL;
    private static final int ANCHO_ZONA_BANCO = 530;
    private static final int ANCHO_CARTA_BANCO = 50;
    private static final int ESPACIADO_CARTAS_BANCO = 56;
    private static final int POSICION_X_PRIMERA_CARTA_BANCO = 8;
    private static final int POSICION_X_TIENDA = ANCHO_ZONA_BANCO + 10;
    private static final int ANCHO_CARTA_TIENDA = 48;
    private static final int ESPACIADO_CARTAS_TIENDA = 50;
    private static final int ALTO_CARTA_INFERIOR = 90;
    private static final int POSICION_X_BOTONES_BARRA = 578;
    private static final int ANCHO_BOTON_BARRA = 70;
    private static final int ESPACIADO_BOTON_BARRA = 74;
    private static final int POSICION_Y_BOTON_BARRA = 563;
    private static final int ANCHO_BOTON_SELECTOR = 420;
    private static final int ALTO_BOTON_SELECTOR = 42;
    private static final int ESPACIADO_BOTON_SELECTOR = 49;
    private static final int POSICION_X_SELECTOR =
            (ANCHO_VIRTUAL - ANCHO_BOTON_SELECTOR) / 2;
    private static final int POSICION_Y_PRIMER_BOTON_SELECTOR = 370;

    private final JuegoVentana juego;
    private final ServicioPartida servicio;
    private final FitViewport vista;
    private final ShapeRenderer formas;
    private final SpriteBatch lote;
    private final BitmapFont fuente;
    private final Texture botonNormal;
    private final Texture botonSeleccionado;
    private final Texture atlasCartas;
    private final Map<String, TextureRegion> retratosCampeones;
    private final InputAdapter manejadorEntrada;
    private final List<VistaPartida.Componente> componentes;
    private VistaPartida vistaPartida;
    private VistaPartida.Campeon campeonSeleccionado;
    private String identificadorSeleccionado;
    private int opcionSeleccionada;
    private boolean selectorComponentesVisible;

    public PantallaArena(JuegoVentana juego, ServicioPartida servicio) {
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
        botonNormal = TexturaBotonMenu.crear(false);
        botonSeleccionado = TexturaBotonMenu.crear(true);
        vistaPartida = servicio.obtenerVistaPartida();
        componentes = vistaPartida.obtenerComponentes();
        selectorComponentesVisible = vistaPartida.obtenerComponentesInicialesRestantes() > 0;
        opcionSeleccionada = 0;
        identificadorSeleccionado = "";
        manejadorEntrada = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                boolean subir = keycode == Input.Keys.UP;
                boolean bajar = keycode == Input.Keys.DOWN;
                boolean confirmar = keycode == Input.Keys.ENTER;
                boolean manejada = false;
                if (selectorComponentesVisible) {
                    if (subir) {
                        opcionSeleccionada =
                                (opcionSeleccionada + componentes.size() - 1)
                                        % componentes.size();
                        manejada = true;
                    } else if (bajar) {
                        opcionSeleccionada = (opcionSeleccionada + 1) % componentes.size();
                        manejada = true;
                    } else if (confirmar) {
                        PantallaArena.this.elegirComponente();
                        manejada = true;
                    }
                }
                return manejada;
            }

            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                Vector2 posicion = vista.unproject(new Vector2(x, y));
                boolean manejado = true;
                if (selectorComponentesVisible) {
                    int opcion = buscarOpcionComponente(posicion.x, posicion.y);
                    if (opcion >= 0) {
                        opcionSeleccionada = opcion;
                        PantallaArena.this.elegirComponente();
                    }
                } else {
                    PantallaArena.this.seleccionarElemento(posicion.x, posicion.y);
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
        actualizarVista();
        Gdx.gl.glClearColor(0.035f, 0.035f, 0.04f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        vista.apply();
        dibujarFormas();
        dibujarTextos();
        if (selectorComponentesVisible) {
            dibujarSelectorComponentes();
        }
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
        botonNormal.dispose();
        botonSeleccionado.dispose();
        atlasCartas.dispose();
    }

    public void actualizarVista() {
        vistaPartida = servicio.obtenerVistaPartida();
        selectorComponentesVisible =
                vistaPartida.obtenerComponentesInicialesRestantes() > 0;
    }

    private void dibujarFormas() {
        formas.begin(ShapeRenderer.ShapeType.Filled);
        dibujarPaneles();
        dibujarPlataformaYTablero();
        dibujarTarjetasInferiores();
        dibujarBotonesBarraSuperior();
        formas.end();

        formas.begin(ShapeRenderer.ShapeType.Line);
        dibujarBordesPaneles();
        dibujarBordesTablero();
        dibujarBordesTarjetas();
        formas.end();
    }

    private void dibujarPaneles() {
        formas.setColor(0.11f, 0.12f, 0.13f, 1);
        formas.rect(0, POSICION_Y_BARRA_SUPERIOR, ANCHO_VIRTUAL, 40);
        formas.setColor(0.10f, 0.16f, 0.20f, 1);
        formas.rect(0, POSICION_Y_ZONA_CENTRAL, ANCHO_PANEL_LATERAL, ALTO_ZONA_CENTRAL);
        formas.rect(
                ANCHO_VIRTUAL - ANCHO_PANEL_LATERAL,
                POSICION_Y_ZONA_CENTRAL,
                ANCHO_PANEL_LATERAL,
                ALTO_ZONA_CENTRAL);
        formas.setColor(0.12f, 0.12f, 0.12f, 1);
        formas.rect(0, 0, ANCHO_ZONA_BANCO, ALTO_ZONA_INFERIOR);
        formas.rect(
                ANCHO_ZONA_BANCO,
                0,
                ANCHO_VIRTUAL - ANCHO_ZONA_BANCO,
                ALTO_ZONA_INFERIOR);
        formas.setColor(0.25f, 0.19f, 0.10f, 1);
        formas.rect(0, POSICION_Y_BARRA_SUPERIOR - 3, ANCHO_VIRTUAL, 3);
    }

    private void dibujarPlataformaYTablero() {
        int xPlataforma = (ANCHO_VIRTUAL - ALTO_TABLERO - 48) / 2;
        int yPlataforma = POSICION_Y_ZONA_CENTRAL;
        formas.setColor(0.16f, 0.10f, 0.055f, 1);
        formas.rect(xPlataforma, yPlataforma, ALTO_TABLERO + 48, ALTO_TABLERO + 48);
        formas.setColor(0.31f, 0.21f, 0.09f, 1);
        formas.rect(xPlataforma + 5, yPlataforma + 6, ALTO_TABLERO + 38, ALTO_TABLERO + 38);
        formas.setColor(0.48f, 0.35f, 0.16f, 1);
        formas.rect(
                POSICION_X_TABLERO - 4,
                POSICION_Y_TABLERO - 4,
                ANCHO_TABLERO + 8,
                ALTO_TABLERO + 8);
        formas.setColor(0.69f, 0.51f, 0.25f, 1);
        formas.rect(
                POSICION_X_TABLERO,
                POSICION_Y_TABLERO,
                ANCHO_TABLERO,
                ALTO_TABLERO);
        for (int filaVisual = 0; filaVisual < CANTIDAD_FILAS; filaVisual++) {
            for (int columna = 0; columna < CANTIDAD_COLUMNAS; columna++) {
                int filaModelo = CANTIDAD_FILAS - 1 - filaVisual;
                int x = POSICION_X_TABLERO + columna * TAMANIO_CASILLA;
                int y = POSICION_Y_TABLERO + filaVisual * TAMANIO_CASILLA;
                boolean casillaAlternada = (filaVisual + columna) % 2 == 0;
                if (filaModelo >= vistaPartida.obtenerPrimeraFilaAliada()) {
                    formas.setColor(
                            casillaAlternada ? 0.76f : 0.71f,
                            casillaAlternada ? 0.59f : 0.53f,
                            casillaAlternada ? 0.30f : 0.25f,
                            1);
                } else {
                    formas.setColor(
                            casillaAlternada ? 0.66f : 0.61f,
                            casillaAlternada ? 0.47f : 0.42f,
                            casillaAlternada ? 0.23f : 0.19f,
                            1);
                }
                formas.rect(x + 1, y + 1, TAMANIO_CASILLA - 2, TAMANIO_CASILLA - 2);
                Optional<VistaPartida.Campeon> campeon =
                        vistaPartida.obtenerCampeonEnTablero(filaModelo, columna);
                if (campeon.isPresent()) {
                    dibujarFicha(
                            campeon.get(),
                            x,
                            y,
                            filaModelo >= vistaPartida.obtenerPrimeraFilaAliada(),
                            "TABLERO:" + filaModelo + ":" + columna);
                }
            }
        }
    }

    private void dibujarFicha(
            VistaPartida.Campeon campeon, int x, int y, boolean aliada, String identificador) {
        int margen = 4;
        if (aliada) {
            formas.setColor(0.10f, 0.40f, 0.63f, 1);
        } else {
            formas.setColor(0.55f, 0.12f, 0.15f, 1);
        }
        formas.rect(
                x + margen,
                y + margen,
                TAMANIO_CASILLA - margen * 2,
                TAMANIO_CASILLA - margen * 2);
        formas.setColor(0.08f, 0.09f, 0.10f, 1);
        formas.rect(x + margen + 3, y + margen + 3, TAMANIO_CASILLA - 14, 14);
        formas.setColor(0.13f, 0.14f, 0.14f, 1);
        formas.rect(x + margen + 3, y + margen + 1, TAMANIO_CASILLA - 14, 3);
        if (identificador.equals(identificadorSeleccionado)) {
            formas.setColor(1, 0.87f, 0.34f, 1);
            formas.rect(x + 2, y + 2, TAMANIO_CASILLA - 4, 1);
            formas.rect(x + 2, y + TAMANIO_CASILLA - 3, TAMANIO_CASILLA - 4, 1);
        }
    }

    private void dibujarTarjetasInferiores() {
        dibujarSlotsBanco();
        dibujarSlotsTienda();
    }

    private void dibujarSlotsBanco() {
        List<Optional<VistaPartida.Campeon>> banco = vistaPartida.obtenerBanco();
        for (int indice = 0; indice < banco.size(); indice++) {
            int x = POSICION_X_PRIMERA_CARTA_BANCO
                    + indice * ESPACIADO_CARTAS_BANCO;
            dibujarMarcoTarjeta(x, 28, ANCHO_CARTA_BANCO, ALTO_CARTA_INFERIOR);
        }
    }

    private void dibujarSlotsTienda() {
        List<Optional<VistaPartida.Campeon>> ofertas = vistaPartida.obtenerOfertas();
        for (int indice = 0; indice < ofertas.size(); indice++) {
            int x = POSICION_X_TIENDA + indice * ESPACIADO_CARTAS_TIENDA;
            dibujarMarcoTarjeta(x, 28, ANCHO_CARTA_TIENDA, ALTO_CARTA_INFERIOR);
        }
    }

    private void dibujarMarcoTarjeta(int x, int y, int ancho, int alto) {
        formas.setColor(0.035f, 0.035f, 0.035f, 1);
        formas.rect(x, y, ancho, alto);
        formas.setColor(0.42f, 0.34f, 0.19f, 1);
        formas.rect(x + 2, y + 2, ancho - 4, alto - 4);
        formas.setColor(0.12f, 0.12f, 0.12f, 1);
        formas.rect(x + 5, y + 24, ancho - 10, 42);
    }

    private void dibujarBotonesBarraSuperior() {
        for (int indice = 0; indice < 3; indice++) {
            formas.setColor(0.22f, 0.20f, 0.16f, 1);
            int x = POSICION_X_BOTONES_BARRA + indice * ESPACIADO_BOTON_BARRA;
            formas.rect(x, POSICION_Y_BOTON_BARRA, ANCHO_BOTON_BARRA, 32);
        }
    }

    private void dibujarBordesPaneles() {
        formas.setColor(0.42f, 0.34f, 0.20f, 1);
        formas.rect(1, POSICION_Y_BARRA_SUPERIOR + 1, ANCHO_VIRTUAL - 2, 38);
        formas.rect(1, POSICION_Y_ZONA_CENTRAL + 1, ANCHO_PANEL_LATERAL - 2, ALTO_ZONA_CENTRAL - 2);
        formas.rect(
                ANCHO_VIRTUAL - ANCHO_PANEL_LATERAL + 1,
                POSICION_Y_ZONA_CENTRAL + 1,
                ANCHO_PANEL_LATERAL - 2,
                ALTO_ZONA_CENTRAL - 2);
        formas.rect(1, 1, ANCHO_ZONA_BANCO - 2, ALTO_ZONA_INFERIOR - 2);
        formas.rect(
                ANCHO_ZONA_BANCO + 1,
                1,
                ANCHO_VIRTUAL - ANCHO_ZONA_BANCO - 2,
                ALTO_ZONA_INFERIOR - 2);
    }

    private void dibujarBordesTablero() {
        formas.setColor(0.15f, 0.09f, 0.035f, 1);
        formas.rect(
                POSICION_X_TABLERO - 24,
                POSICION_Y_ZONA_CENTRAL,
                ANCHO_TABLERO + 48,
                ALTO_TABLERO + 48);
        formas.setColor(0.28f, 0.19f, 0.075f, 1);
        formas.rect(
                POSICION_X_TABLERO,
                POSICION_Y_TABLERO,
                ANCHO_TABLERO,
                ALTO_TABLERO);
    }

    private void dibujarBordesTarjetas() {
        formas.setColor(0.08f, 0.08f, 0.08f, 1);
        for (int indice = 0; indice < vistaPartida.obtenerBanco().size(); indice++) {
            int x = POSICION_X_PRIMERA_CARTA_BANCO
                    + indice * ESPACIADO_CARTAS_BANCO;
            formas.rect(x, 28, ANCHO_CARTA_BANCO, ALTO_CARTA_INFERIOR);
        }
        for (int indice = 0; indice < vistaPartida.obtenerOfertas().size(); indice++) {
            int x = POSICION_X_TIENDA + indice * ESPACIADO_CARTAS_TIENDA;
            formas.rect(x, 28, ANCHO_CARTA_TIENDA, ALTO_CARTA_INFERIOR);
        }
    }

    private void dibujarTextos() {
        lote.setProjectionMatrix(vista.getCamera().combined);
        lote.begin();
        fuente.setColor(Color.GOLD);
        dibujarTexto("ORO: " + vistaPartida.obtenerOro(), 20, 586);
        dibujarTexto(
                "NIVEL " + vistaPartida.obtenerNivelActual()
                        + " / " + vistaPartida.obtenerMaximoCombates(),
                350,
                586);
        fuente.setColor(0.83f, 0.82f, 0.74f, 1);
        dibujarTexto("SINERGIAS", 18, 535);
        dibujarTexto("INSPECTOR", 636, 535);
        dibujarTexto("BANCA", 18, 158);
        dibujarTexto("TIENDA", POSICION_X_TIENDA + 6, 158);
        dibujarTexto("ALIADOS", 246, 548);
        dibujarSinergias();
        dibujarInspector();
        dibujarInventario();
        dibujarTarjetasBanco();
        dibujarTarjetasTienda();
        dibujarBotonesBarraSuperiorTexto();
        lote.end();
    }

    private void dibujarSinergias() {
        int posicionY = 500;
        for (VistaPartida.Sinergia sinergia : vistaPartida.obtenerSinergiasAliadas()) {
            fuente.setColor(0.91f, 0.83f, 0.60f, 1);
            dibujarTexto(sinergia.nombre(), 20, posicionY);
            fuente.setColor(0.70f, 0.72f, 0.68f, 1);
            dibujarTexto(
                    sinergia.cantidadCampeones() + "  NIVEL " + sinergia.nivel(),
                    30,
                    posicionY - 18);
            posicionY -= 48;
        }
    }

    private void dibujarInspector() {
        int posicionY = 500;
        if (campeonSeleccionado != null) {
            fuente.setColor(Color.WHITE);
            dibujarTexto(campeonSeleccionado.nombre(), 634, posicionY);
            fuente.setColor(0.88f, 0.82f, 0.66f, 1);
            dibujarTexto(
                    campeonSeleccionado.rareza() + "  "
                            + campeonSeleccionado.estrellas() + " ESTRELLAS",
                    634,
                    posicionY - 22);
            dibujarTexto(
                    "PV " + campeonSeleccionado.vidaActual()
                            + "/" + campeonSeleccionado.estadisticas().vidaMaxima(),
                    634,
                    posicionY - 45);
            dibujarTexto(
                    "ATQ " + campeonSeleccionado.estadisticas().danio()
                            + "  RANGO " + campeonSeleccionado.estadisticas().rango(),
                    634,
                    posicionY - 65);
            dibujarTexto(
                    "CADENCIA " + campeonSeleccionado.estadisticas().cadencia(),
                    634,
                    posicionY - 85);
            dibujarTexto(
                    campeonSeleccionado.tipo() + " / " + campeonSeleccionado.estrellaGuardiana(),
                    634,
                    posicionY - 105);
            dibujarTexto("EQUIPADOS", 634, posicionY - 128);
            int objetoY = posicionY - 146;
            List<String> objetosEquipados = campeonSeleccionado.objetos();
            for (int indice = 0; indice < objetosEquipados.size() && indice < 2; indice++) {
                dibujarTexto(objetosEquipados.get(indice), 638, objetoY);
                objetoY -= 17;
            }
        } else {
            fuente.setColor(0.72f, 0.72f, 0.68f, 1);
            dibujarTexto("Selecciona una unidad", 634, posicionY);
            dibujarTexto("para ver sus estadisticas.", 634, posicionY - 20);
        }
    }

    private void dibujarInventario() {
        fuente.setColor(0.84f, 0.80f, 0.68f, 1);
        dibujarTexto("INVENTARIO", 18, 310);
        int inventarioY = 290;
        List<String> inventario = vistaPartida.obtenerInventario();
        for (int indice = 0; indice < inventario.size() && indice < 4; indice++) {
            dibujarTexto(inventario.get(indice), 22, inventarioY);
            inventarioY -= 19;
        }
    }

    private void dibujarTarjetasBanco() {
        List<Optional<VistaPartida.Campeon>> banco = vistaPartida.obtenerBanco();
        for (int indice = 0; indice < banco.size(); indice++) {
            Optional<VistaPartida.Campeon> campeon = banco.get(indice);
            int x = POSICION_X_PRIMERA_CARTA_BANCO + indice * ESPACIADO_CARTAS_BANCO;
            if (campeon.isPresent()) {
                VistaPartida.Campeon unidad = campeon.get();
                dibujarRetrato(unidad, x + 5, 52, ANCHO_CARTA_BANCO - 10, 42);
                fuente.setColor(Color.GOLD);
                dibujarTexto(Integer.toString(unidad.costo()), x + 5, 40);
            }
        }
    }

    private void dibujarTarjetasTienda() {
        List<Optional<VistaPartida.Campeon>> ofertas = vistaPartida.obtenerOfertas();
        for (int indice = 0; indice < ofertas.size(); indice++) {
            Optional<VistaPartida.Campeon> campeon = ofertas.get(indice);
            int x = POSICION_X_TIENDA + indice * ESPACIADO_CARTAS_TIENDA;
            if (campeon.isPresent()) {
                VistaPartida.Campeon oferta = campeon.get();
                dibujarRetrato(oferta, x + 5, 52, ANCHO_CARTA_TIENDA - 10, 42);
                fuente.setColor(Color.GOLD);
                dibujarTexto(Integer.toString(oferta.costo()), x + 5, 40);
            }
        }
    }

    private void dibujarRetrato(
            VistaPartida.Campeon campeon,
            int x,
            int y,
            int ancho,
            int alto) {
        TextureRegion retrato = retratosCampeones.get(campeon.nombre());
        if (retrato == null) {
            throw new IllegalStateException(
                    "No hay sprite configurado para el campeón " + campeon.nombre() + ".");
        }
        lote.draw(retrato, x, y, ancho, alto);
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

    private void dibujarBotonesBarraSuperiorTexto() {
        fuente.setColor(0.88f, 0.84f, 0.75f, 1);
        fuente.getData().setScale(0.75f);
        dibujarTextoCentradoEnBoton("REFRESCAR", 0);
        dibujarTextoCentradoEnBoton("COMBATIR", 1);
        dibujarTextoCentradoEnBoton("GUARDAR", 2);
        fuente.getData().setScale(1);
    }

    private void dibujarTextoCentradoEnBoton(String texto, int indice) {
        GlyphLayout distribucion = new GlyphLayout(fuente, texto);
        int xBoton = POSICION_X_BOTONES_BARRA + indice * ESPACIADO_BOTON_BARRA;
        float x = xBoton + (ANCHO_BOTON_BARRA - distribucion.width) / 2;
        dibujarTexto(texto, x, 582);
    }

    private void dibujarSelectorComponentes() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        formas.begin(ShapeRenderer.ShapeType.Filled);
        formas.setColor(0, 0, 0, 0.72f);
        formas.rect(0, 0, ANCHO_VIRTUAL, ALTO_VIRTUAL);
        formas.setColor(0.12f, 0.14f, 0.15f, 1);
        formas.rect(145, 94, 510, 412);
        formas.setColor(0.52f, 0.42f, 0.22f, 1);
        formas.rect(149, 98, 502, 404);
        formas.setColor(0.10f, 0.12f, 0.13f, 1);
        formas.rect(156, 105, 488, 390);
        formas.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        lote.begin();
        fuente.setColor(Color.GOLD);
        dibujarTextoCentrado("ELIGE UN COMPONENTE", 466);
        fuente.setColor(0.86f, 0.82f, 0.73f, 1);
        dibujarTextoCentrado(
                "COMPONENTES POR ELEGIR: "
                        + vistaPartida.obtenerComponentesInicialesRestantes(),
                438);
        for (int indice = 0; indice < componentes.size(); indice++) {
            int y = posicionYBotonComponente(indice);
            Texture textura = indice == opcionSeleccionada
                    ? botonSeleccionado
                    : botonNormal;
            lote.draw(
                    textura,
                    POSICION_X_SELECTOR,
                    y,
                    ANCHO_BOTON_SELECTOR,
                    ALTO_BOTON_SELECTOR);
            VistaPartida.Componente componente = componentes.get(indice);
            fuente.setColor(indice == opcionSeleccionada ? Color.WHITE : Color.LIGHT_GRAY);
            String signo = componente.bonificacion() >= 0 ? "+" : "";
            String texto = componente.nombre()
                    + "   "
                    + signo
                    + componente.bonificacion()
                    + " "
                    + componente.estadistica();
            dibujarTextoCentrado(texto, y + 27);
        }
        fuente.setColor(0.78f, 0.78f, 0.73f, 1);
        dibujarTextoCentrado("FLECHAS PARA ELEGIR  |  ENTER O CLIC PARA CONFIRMAR", 124);
        lote.end();
    }

    private void dibujarTexto(String texto, float x, float y) {
        fuente.draw(lote, texto, x, y);
    }

    private void dibujarTextoCentrado(String texto, float y) {
        GlyphLayout distribucion = new GlyphLayout(fuente, texto);
        float x = (ANCHO_VIRTUAL - distribucion.width) / 2;
        dibujarTexto(texto, x, y);
    }

    private void elegirComponente() {
        juego.elegirComponenteInicial(opcionSeleccionada);
        opcionSeleccionada = 0;
    }

    private int buscarOpcionComponente(float x, float y) {
        int opcionEncontrada = -1;
        for (int indice = 0; indice < componentes.size(); indice++) {
            int posicionY = posicionYBotonComponente(indice);
            boolean dentroDeOpcion =
                    x >= POSICION_X_SELECTOR
                            && x <= POSICION_X_SELECTOR + ANCHO_BOTON_SELECTOR
                            && y >= posicionY
                            && y <= posicionY + ALTO_BOTON_SELECTOR;
            if (dentroDeOpcion) {
                opcionEncontrada = indice;
            }
        }
        return opcionEncontrada;
    }

    private int posicionYBotonComponente(int indice) {
        int posicionY = POSICION_Y_PRIMER_BOTON_SELECTOR
                - indice * ESPACIADO_BOTON_SELECTOR;
        return posicionY;
    }

    private void seleccionarElemento(float x, float y) {
        boolean dentroDelTablero =
                x >= POSICION_X_TABLERO
                        && x < POSICION_X_TABLERO + ANCHO_TABLERO
                        && y >= POSICION_Y_TABLERO
                        && y < POSICION_Y_TABLERO + ALTO_TABLERO;
        if (dentroDelTablero) {
            int columna = (int) ((x - POSICION_X_TABLERO) / TAMANIO_CASILLA);
            int filaVisual = (int) ((y - POSICION_Y_TABLERO) / TAMANIO_CASILLA);
            int filaModelo = CANTIDAD_FILAS - 1 - filaVisual;
            seleccionarCampeon(
                    vistaPartida.obtenerCampeonEnTablero(filaModelo, columna),
                    "TABLERO:" + filaModelo + ":" + columna);
        } else if (y < ALTO_ZONA_INFERIOR) {
            seleccionarElementoInferior(x);
        }
    }

    private void seleccionarElementoInferior(float x) {
        boolean esBanco = x < ANCHO_ZONA_BANCO;
        if (esBanco) {
            int indice = (int) ((x - POSICION_X_PRIMERA_CARTA_BANCO)
                    / ESPACIADO_CARTAS_BANCO);
            List<Optional<VistaPartida.Campeon>> banco = vistaPartida.obtenerBanco();
            if (indice >= 0 && indice < banco.size()) {
                seleccionarCampeon(banco.get(indice), "BANCO:" + indice);
            }
        } else {
            int indice = (int) ((x - POSICION_X_TIENDA) / ESPACIADO_CARTAS_TIENDA);
            List<Optional<VistaPartida.Campeon>> ofertas = vistaPartida.obtenerOfertas();
            if (indice >= 0 && indice < ofertas.size()) {
                seleccionarCampeon(ofertas.get(indice), "TIENDA:" + indice);
            }
        }
    }

    private void seleccionarCampeon(
            Optional<VistaPartida.Campeon> campeon, String identificador) {
        if (campeon.isPresent()) {
            campeonSeleccionado = campeon.get();
            identificadorSeleccionado = identificador;
        } else {
            campeonSeleccionado = null;
            identificadorSeleccionado = "";
        }
    }
}
