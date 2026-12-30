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
import org.ayed.aplicacion.FalloAplicacion;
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
    private static final int ANCHO_CARTA_BANCO = 54;
    private static final int ESPACIADO_CARTAS_BANCO = 58;
    private static final int POSICION_X_PRIMERA_CARTA_BANCO = 8;
    private static final int POSICION_X_BOTON_VENDER = 442;
    private static final int POSICION_Y_BOTON_VENDER = 134;
    private static final int ANCHO_BOTON_VENDER = 80;
    private static final int POSICION_X_BOTON_COMBINAR = 18;
    private static final int POSICION_Y_BOTON_COMBINAR = 302;
    private static final int ANCHO_BOTON_COMBINAR = 144;
    private static final int ALTO_BOTON_COMBINAR = 24;
    private static final int POSICION_Y_PRIMER_OBJETO_INVENTARIO = 282;
    private static final int ESPACIADO_OBJETOS_INVENTARIO = 18;
    private static final int CANTIDAD_OBJETOS_INVENTARIO_VISIBLE = 6;
    private static final int POSICION_X_TIENDA = ANCHO_ZONA_BANCO + 10;
    private static final int ANCHO_CARTA_TIENDA = 50;
    private static final int ESPACIADO_CARTAS_TIENDA = 50;
    private static final int POSICION_Y_CARTAS_INFERIORES = 18;
    private static final int ALTO_CARTA_INFERIOR = 124;
    private static final int POSICION_Y_ARTE_CARTA = 47;
    private static final int ALTO_ARTE_CARTA = 68;
    private static final int POSICION_X_BOTONES_BARRA = 578;
    private static final int ANCHO_BOTON_BARRA = 70;
    private static final int ESPACIADO_BOTON_BARRA = 74;
    private static final int INDICE_BOTON_COMBATIR = 1;
    private static final int INDICE_BOTON_GUARDAR = 2;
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
    private String mensajeInterfaz;
    private float tiempoMensaje;
    private boolean mensajeEsError;
    private int opcionSeleccionada;
    private int primerObjetoVisible;
    private int indiceObjetoCombinacion;
    private boolean selectorComponentesVisible;
    private boolean modoCombinacionObjetos;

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
        primerObjetoVisible = 0;
        indiceObjetoCombinacion = -1;
        modoCombinacionObjetos = false;
        identificadorSeleccionado = "";
        manejadorEntrada = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                boolean subir = keycode == Input.Keys.UP || keycode == Input.Keys.LEFT;
                boolean bajar = keycode == Input.Keys.DOWN || keycode == Input.Keys.RIGHT;
                boolean confirmar = keycode == Input.Keys.ENTER;
                boolean cancelar = keycode == Input.Keys.ESCAPE;
                boolean refrescar = keycode == Input.Keys.D;
                boolean vender = keycode == Input.Keys.E;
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
                } else if (refrescar) {
                    PantallaArena.this.refrescarTienda();
                    manejada = true;
                } else if (vender) {
                    PantallaArena.this.venderCampeonSeleccionado();
                    manejada = true;
                } else if (cancelar && modoCombinacionObjetos) {
                    PantallaArena.this.cancelarCombinacionObjetos();
                    manejada = true;
                } else if (cancelar && !identificadorSeleccionado.isEmpty()) {
                    PantallaArena.this.limpiarSeleccion();
                    PantallaArena.this.limpiarMensaje();
                    manejada = true;
                }
                return manejada;
            }

            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                Vector2 posicion = vista.unproject(new Vector2(x, y));
                boolean manejado = button == Input.Buttons.LEFT;
                if (manejado && selectorComponentesVisible) {
                    int opcion = buscarOpcionComponente(posicion.x, posicion.y);
                    if (opcion >= 0) {
                        opcionSeleccionada = opcion;
                        PantallaArena.this.elegirComponente();
                    }
                } else if (manejado) {
                    PantallaArena.this.seleccionarElemento(posicion.x, posicion.y);
                }
                return manejado;
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                Vector2 posicion = vista.unproject(
                        new Vector2(Gdx.input.getX(), Gdx.input.getY()));
                boolean sobreInventario =
                        posicion.x >= 10
                                && posicion.x <= ANCHO_PANEL_LATERAL - 10
                                && posicion.y >= 184
                                && posicion.y <= POSICION_Y_BOTON_COMBINAR;
                if (sobreInventario) {
                    PantallaArena.this.desplazarInventario(amountY);
                }
                return sobreInventario;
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
        actualizarMensaje(delta);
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

    private boolean seleccionarObjetoInventario(float x, float y) {
        boolean sobreLista =
                x >= 10
                        && x <= ANCHO_PANEL_LATERAL - 10
                        && y >= 184
                        && y <= POSICION_Y_PRIMER_OBJETO_INVENTARIO + 4;
        boolean manejado = false;
        if (sobreLista) {
            int cantidadVisible = Math.min(
                    CANTIDAD_OBJETOS_INVENTARIO_VISIBLE,
                    vistaPartida.obtenerInventario().size() - primerObjetoVisible);
            for (int indice = 0; indice < cantidadVisible; indice++) {
                int yObjeto = posicionYObjetoInventario(indice);
                if (y >= yObjeto - 15 && y <= yObjeto + 3) {
                    seleccionarObjetoInventario(primerObjetoVisible + indice);
                    manejado = true;
                }
            }
        }
        return manejado;
    }

    private void seleccionarObjetoInventario(int indiceObjeto) {
        if (modoCombinacionObjetos) {
            if (indiceObjetoCombinacion < 0) {
                indiceObjetoCombinacion = indiceObjeto;
                mostrarMensaje("Elige otro componente para combinar.", false);
            } else if (indiceObjetoCombinacion == indiceObjeto) {
                indiceObjetoCombinacion = -1;
                mostrarMensaje("Selección de combinación cancelada.", false);
            } else {
                int primerObjeto = indiceObjetoCombinacion;
                ejecutarAccionObjetos(
                        () -> servicio.combinarObjetos(primerObjeto, indiceObjeto),
                        "Objetos combinados.",
                        true);
            }
        } else if (identificadorSeleccionado.startsWith("TABLERO:")) {
            int[] posicion = obtenerCoordenadasTableroSeleccionado();
            ejecutarAccionObjetos(
                    () -> servicio.equiparObjeto(indiceObjeto, posicion[0], posicion[1]),
                    "Objeto equipado.",
                    false);
        } else {
            mostrarMensaje(
                    "Selecciona una unidad aliada desplegada para equipar un objeto.",
                    true);
        }
    }

    private boolean seleccionarObjetoEquipado(float x, float y) {
        boolean manejado = false;
        if (campeonSeleccionado != null
                && identificadorSeleccionado.startsWith("TABLERO:")
                && x >= 630
                && x <= ANCHO_VIRTUAL - 8) {
            int primerY = 500 - 164;
            List<String> objetosEquipados = campeonSeleccionado.objetos();
            for (int indice = 0; indice < objetosEquipados.size(); indice++) {
                int yObjeto = primerY - indice * 17;
                if (y >= yObjeto - 15 && y <= yObjeto + 3) {
                    int[] posicion = obtenerCoordenadasTableroSeleccionado();
                    int indiceObjeto = indice;
                    ejecutarAccionObjetos(
                            () -> servicio.desequiparObjeto(
                                    posicion[0],
                                    posicion[1],
                                    indiceObjeto),
                            "Objeto devuelto al inventario.",
                            false);
                    manejado = true;
                }
            }
        }
        return manejado;
    }

    private void alternarModoCombinacionObjetos() {
        modoCombinacionObjetos = !modoCombinacionObjetos;
        indiceObjetoCombinacion = -1;
        String mensaje = modoCombinacionObjetos
                ? "Elige dos componentes del inventario para combinarlos."
                : "Modo de combinación cancelado.";
        mostrarMensaje(mensaje, false);
    }

    private void cancelarCombinacionObjetos() {
        modoCombinacionObjetos = false;
        indiceObjetoCombinacion = -1;
        mostrarMensaje("Modo de combinación cancelado.", false);
    }

    private void desplazarInventario(float cantidad) {
        int ultimoPrimerObjeto = Math.max(
                0,
                vistaPartida.obtenerInventario().size()
                        - CANTIDAD_OBJETOS_INVENTARIO_VISIBLE);
        if (cantidad > 0) {
            primerObjetoVisible = Math.min(ultimoPrimerObjeto, primerObjetoVisible + 1);
        } else if (cantidad < 0) {
            primerObjetoVisible = Math.max(0, primerObjetoVisible - 1);
        }
    }

    private int posicionYObjetoInventario(int indiceVisible) {
        int posicionY = POSICION_Y_PRIMER_OBJETO_INVENTARIO
                - indiceVisible * ESPACIADO_OBJETOS_INVENTARIO;
        return posicionY;
    }

    private void ejecutarAccionObjetos(
            Runnable accion,
            String mensajeExito,
            boolean reiniciarSeleccionCombinacion) {
        boolean ejecutada = false;
        try {
            accion.run();
            ejecutada = true;
        } catch (FalloAplicacion fallo) {
            mostrarMensaje(MensajesArena.paraFallo(fallo.obtenerCodigo()), true);
        }
        if (ejecutada) {
            actualizarVista();
            actualizarCampeonSeleccionado();
            if (reiniciarSeleccionCombinacion) {
                indiceObjetoCombinacion = -1;
            }
            mostrarMensaje(mensajeExito, false);
        }
    }

    private void actualizarCampeonSeleccionado() {
        if (identificadorSeleccionado.startsWith("TABLERO:")) {
            int[] posicion = obtenerCoordenadasTableroSeleccionado();
            campeonSeleccionado = vistaPartida
                    .obtenerCampeonEnTablero(posicion[0], posicion[1])
                    .orElse(null);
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
        int ultimoPrimerObjeto = Math.max(
                0,
                vistaPartida.obtenerInventario().size()
                        - CANTIDAD_OBJETOS_INVENTARIO_VISIBLE);
        primerObjetoVisible = Math.min(primerObjetoVisible, ultimoPrimerObjeto);
    }

    private void dibujarFormas() {
        formas.begin(ShapeRenderer.ShapeType.Filled);
        dibujarPaneles();
        dibujarPlataformaYTablero();
        dibujarTarjetasInferiores();
        dibujarBotonesBarraSuperior();
        dibujarControlesObjetos();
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
            dibujarMarcoTarjeta(
                    x,
                    POSICION_Y_CARTAS_INFERIORES,
                    ANCHO_CARTA_BANCO,
                    ALTO_CARTA_INFERIOR);
        }
    }

    private void dibujarSlotsTienda() {
        List<Optional<VistaPartida.Campeon>> ofertas = vistaPartida.obtenerOfertas();
        for (int indice = 0; indice < ofertas.size(); indice++) {
            int x = POSICION_X_TIENDA + indice * ESPACIADO_CARTAS_TIENDA;
            dibujarMarcoTarjeta(
                    x,
                    POSICION_Y_CARTAS_INFERIORES,
                    ANCHO_CARTA_TIENDA,
                    ALTO_CARTA_INFERIOR);
        }
    }

    private void dibujarMarcoTarjeta(int x, int y, int ancho, int alto) {
        formas.setColor(0.035f, 0.035f, 0.035f, 1);
        formas.rect(x, y, ancho, alto);
        formas.setColor(0.42f, 0.34f, 0.19f, 1);
        formas.rect(x + 2, y + 2, ancho - 4, alto - 4);
        formas.setColor(0.12f, 0.12f, 0.12f, 1);
        formas.rect(
                x + 3,
                y + POSICION_Y_ARTE_CARTA - 2,
                ancho - 6,
                ALTO_ARTE_CARTA + 4);
    }

    private void dibujarBotonesBarraSuperior() {
        for (int indice = 0; indice < 3; indice++) {
            formas.setColor(0.22f, 0.20f, 0.16f, 1);
            int x = POSICION_X_BOTONES_BARRA + indice * ESPACIADO_BOTON_BARRA;
            formas.rect(x, POSICION_Y_BOTON_BARRA, ANCHO_BOTON_BARRA, 32);
        }
        formas.setColor(0.22f, 0.20f, 0.16f, 1);
        formas.rect(POSICION_X_BOTON_VENDER, POSICION_Y_BOTON_VENDER, ANCHO_BOTON_VENDER, 30);
    }

    private void dibujarControlesObjetos() {
        formas.setColor(
                modoCombinacionObjetos ? 0.38f : 0.22f,
                modoCombinacionObjetos ? 0.28f : 0.20f,
                modoCombinacionObjetos ? 0.12f : 0.16f,
                1);
        formas.rect(
                POSICION_X_BOTON_COMBINAR,
                POSICION_Y_BOTON_COMBINAR,
                ANCHO_BOTON_COMBINAR,
                ALTO_BOTON_COMBINAR);
        List<String> inventario = vistaPartida.obtenerInventario();
        int cantidadVisible = Math.min(
                CANTIDAD_OBJETOS_INVENTARIO_VISIBLE,
                inventario.size() - primerObjetoVisible);
        for (int indice = 0; indice < cantidadVisible; indice++) {
            int indiceObjeto = primerObjetoVisible + indice;
            int y = posicionYObjetoInventario(indice);
            if (indiceObjeto == indiceObjetoCombinacion) {
                formas.setColor(0.38f, 0.30f, 0.13f, 1);
            } else {
                formas.setColor(0.08f, 0.09f, 0.09f, 1);
            }
            formas.rect(12, y - 15, ANCHO_PANEL_LATERAL - 24, 18);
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
            formas.rect(
                    x,
                    POSICION_Y_CARTAS_INFERIORES,
                    ANCHO_CARTA_BANCO,
                    ALTO_CARTA_INFERIOR);
            if (("BANCO:" + indice).equals(identificadorSeleccionado)) {
                formas.setColor(1, 0.87f, 0.34f, 1);
                formas.rect(
                        x + 2,
                        POSICION_Y_CARTAS_INFERIORES + 2,
                        ANCHO_CARTA_BANCO - 4,
                        ALTO_CARTA_INFERIOR - 4);
                formas.setColor(0.08f, 0.08f, 0.08f, 1);
            }
        }
        for (int indice = 0; indice < vistaPartida.obtenerOfertas().size(); indice++) {
            int x = POSICION_X_TIENDA + indice * ESPACIADO_CARTAS_TIENDA;
            formas.rect(
                    x,
                    POSICION_Y_CARTAS_INFERIORES,
                    ANCHO_CARTA_TIENDA,
                    ALTO_CARTA_INFERIOR);
            if (("TIENDA:" + indice).equals(identificadorSeleccionado)) {
                formas.setColor(1, 0.87f, 0.34f, 1);
                formas.rect(
                        x + 2,
                        POSICION_Y_CARTAS_INFERIORES + 2,
                        ANCHO_CARTA_TIENDA - 4,
                        ALTO_CARTA_INFERIOR - 4);
                formas.setColor(0.08f, 0.08f, 0.08f, 1);
            }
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
        fuente.getData().setScale(0.75f);
        dibujarTexto("VENDER (E)", POSICION_X_BOTON_VENDER + 5, POSICION_Y_BOTON_VENDER + 19);
        dibujarTexto(
                modoCombinacionObjetos ? "CANCELAR COMBINAR" : "MODO COMBINAR",
                POSICION_X_BOTON_COMBINAR + 7,
                POSICION_Y_BOTON_COMBINAR + 16);
        fuente.getData().setScale(1);
        dibujarTexto("ALIADOS", 246, 548);
        dibujarSinergias();
        dibujarInspector();
        dibujarInventario();
        dibujarTarjetasBanco();
        dibujarTarjetasTienda();
        dibujarBotonesBarraSuperiorTexto();
        dibujarMensajeInterfaz();
        lote.end();
    }

    private void dibujarMensajeInterfaz() {
        if (mensajeInterfaz != null) {
            fuente.setColor(mensajeEsError
                    ? new Color(1, 0.48f, 0.42f, 1)
                    : new Color(1, 0.87f, 0.34f, 1));
            GlyphLayout distribucion = new GlyphLayout(fuente, mensajeInterfaz);
            float x = (ANCHO_VIRTUAL - distribucion.width) / 2;
            dibujarTexto(mensajeInterfaz, x, 137);
        }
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
            fuente.getData().setScale(0.75f);
            dibujarTexto("Clic para devolver", 634, posicionY - 143);
            fuente.getData().setScale(1);
            int objetoY = posicionY - 164;
            List<String> objetosEquipados = campeonSeleccionado.objetos();
            for (int indice = 0; indice < objetosEquipados.size(); indice++) {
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
        dibujarTexto("INVENTARIO", 18, 340);
        List<String> inventario = vistaPartida.obtenerInventario();
        int cantidadVisible = Math.min(
                CANTIDAD_OBJETOS_INVENTARIO_VISIBLE,
                inventario.size() - primerObjetoVisible);
        for (int indice = 0; indice < cantidadVisible; indice++) {
            int indiceObjeto = primerObjetoVisible + indice;
            fuente.setColor(indiceObjeto == indiceObjetoCombinacion
                    ? Color.GOLD
                    : Color.WHITE);
            String nombreObjeto = inventario.get(indiceObjeto);
            fuente.getData().setScale(0.72f);
            dibujarTexto(
                    nombreObjeto,
                    16,
                    posicionYObjetoInventario(indice) - 2);
            fuente.getData().setScale(1);
        }
        if (primerObjetoVisible > 0 || inventario.size() > primerObjetoVisible + cantidadVisible) {
            fuente.setColor(0.72f, 0.72f, 0.68f, 1);
            dibujarTexto("Rueda para ver mas", 18, 184);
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
        dibujarTextoCentradoEnBoton("REFRESCAR D", 0);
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
        int componenteElegido = opcionSeleccionada;
        ejecutarAccion(
                () -> juego.elegirComponenteInicial(componenteElegido),
                "Componente elegido.");
        if (vistaPartida.obtenerComponentesInicialesRestantes() > 0) {
            opcionSeleccionada = 0;
        }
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
        boolean dentroDelBotonVender =
                x >= POSICION_X_BOTON_VENDER
                        && x < POSICION_X_BOTON_VENDER + ANCHO_BOTON_VENDER
                        && y >= POSICION_Y_BOTON_VENDER
                        && y < POSICION_Y_BOTON_VENDER + 30;
        boolean dentroDelBotonRefrescar =
                x >= POSICION_X_BOTONES_BARRA
                        && x < POSICION_X_BOTONES_BARRA + ANCHO_BOTON_BARRA
                        && y >= POSICION_Y_BOTON_BARRA
                        && y < POSICION_Y_BOTON_BARRA + 32;
        boolean dentroDelBotonCombatir =
                estaDentroDeBotonBarra(x, y, INDICE_BOTON_COMBATIR);
        boolean dentroDelBotonGuardar =
                estaDentroDeBotonBarra(x, y, INDICE_BOTON_GUARDAR);
        boolean dentroDelBotonCombinar =
                x >= POSICION_X_BOTON_COMBINAR
                        && x < POSICION_X_BOTON_COMBINAR + ANCHO_BOTON_COMBINAR
                        && y >= POSICION_Y_BOTON_COMBINAR
                        && y < POSICION_Y_BOTON_COMBINAR + ALTO_BOTON_COMBINAR;
        boolean dentroDelTablero =
                x >= POSICION_X_TABLERO
                        && x < POSICION_X_TABLERO + ANCHO_TABLERO
                        && y >= POSICION_Y_TABLERO
                        && y < POSICION_Y_TABLERO + ALTO_TABLERO;
        if (dentroDelBotonVender) {
            venderCampeonSeleccionado();
        } else if (dentroDelBotonRefrescar) {
            refrescarTienda();
        } else if (dentroDelBotonCombatir) {
            iniciarCombate();
        } else if (dentroDelBotonGuardar) {
            guardarPartida();
        } else if (dentroDelBotonCombinar) {
            alternarModoCombinacionObjetos();
        } else if (seleccionarObjetoEquipado(x, y)) {
            // Desequipar se resuelve al hacer clic sobre el objeto del inspector.
        } else if (seleccionarObjetoInventario(x, y)) {
            // La selección del inventario ya ejecutó la acción correspondiente.
        } else if (dentroDelTablero) {
            int columna = (int) ((x - POSICION_X_TABLERO) / TAMANIO_CASILLA);
            int filaVisual = (int) ((y - POSICION_Y_TABLERO) / TAMANIO_CASILLA);
            int filaModelo = CANTIDAD_FILAS - 1 - filaVisual;
            seleccionarCasillaTablero(filaModelo, columna);
        } else if (y < ALTO_ZONA_INFERIOR) {
            seleccionarElementoInferior(x);
        }
    }

    private boolean estaDentroDeBotonBarra(float x, float y, int indice) {
        int xBoton = POSICION_X_BOTONES_BARRA + indice * ESPACIADO_BOTON_BARRA;
        boolean dentro =
                x >= xBoton
                        && x < xBoton + ANCHO_BOTON_BARRA
                        && y >= POSICION_Y_BOTON_BARRA
                        && y < POSICION_Y_BOTON_BARRA + 32;
        return dentro;
    }

    private void guardarPartida() {
        boolean guardada = false;
        try {
            servicio.guardarPartida();
            guardada = true;
        } catch (FalloAplicacion fallo) {
            mostrarMensaje(MensajesArena.paraFallo(fallo.obtenerCodigo()), true);
        }
        if (guardada) {
            mostrarMensaje("Partida guardada.", false);
        }
    }

    private void iniciarCombate() {
        boolean iniciado = false;
        try {
            servicio.iniciarCombate();
            iniciado = true;
        } catch (FalloAplicacion fallo) {
            mostrarMensaje(MensajesArena.paraFallo(fallo.obtenerCodigo()), true);
        }
        if (iniciado) {
            juego.mostrarCombate();
        }
    }

    private void seleccionarCasillaTablero(int fila, int columna) {
        String identificadorDestino = "TABLERO:" + fila + ":" + columna;
        Optional<VistaPartida.Campeon> campeon =
                vistaPartida.obtenerCampeonEnTablero(fila, columna);
        if (identificadorSeleccionado.isEmpty()
                || identificadorSeleccionado.equals(identificadorDestino)) {
            seleccionarCampeon(campeon, identificadorDestino);
        } else if (identificadorSeleccionado.startsWith("BANCO:")) {
            int indiceBanco = obtenerIndiceBancoSeleccionado();
            ejecutarAccion(
                    () -> servicio.desplegar(indiceBanco, fila, columna),
                    "Unidad desplegada.");
        } else if (identificadorSeleccionado.startsWith("TABLERO:")) {
            int[] origen = obtenerCoordenadasTableroSeleccionado();
            ejecutarAccion(
                    () -> servicio.moverEnTablero(
                            origen[0],
                            origen[1],
                            fila,
                            columna),
                    "Unidad movida.");
        } else {
            seleccionarCampeon(campeon, identificadorDestino);
        }
    }

    private void seleccionarElementoInferior(float x) {
        boolean esBanco = x < ANCHO_ZONA_BANCO;
        if (esBanco) {
            int indice = (int) ((x - POSICION_X_PRIMERA_CARTA_BANCO)
                    / ESPACIADO_CARTAS_BANCO);
            List<Optional<VistaPartida.Campeon>> banco = vistaPartida.obtenerBanco();
            if (indice >= 0 && indice < banco.size()) {
                seleccionarPosicionBanco(indice, banco.get(indice));
            }
        } else {
            int indice = (int) ((x - POSICION_X_TIENDA) / ESPACIADO_CARTAS_TIENDA);
            List<Optional<VistaPartida.Campeon>> ofertas = vistaPartida.obtenerOfertas();
            if (indice >= 0 && indice < ofertas.size()) {
                Optional<VistaPartida.Campeon> oferta = ofertas.get(indice);
                if (oferta.isPresent()) {
                    ejecutarAccion(
                            () -> servicio.comprar(indice),
                            "Unidad comprada.");
                } else {
                    seleccionarCampeon(oferta, "TIENDA:" + indice);
                }
            }
        }
    }

    private void seleccionarPosicionBanco(
            int indice,
            Optional<VistaPartida.Campeon> campeon) {
        String identificadorDestino = "BANCO:" + indice;
        if (identificadorSeleccionado.startsWith("TABLERO:")) {
            int[] origen = obtenerCoordenadasTableroSeleccionado();
            ejecutarAccion(
                    () -> servicio.replegar(origen[0], origen[1], indice),
                    "Unidad replegada.");
        } else {
            seleccionarCampeon(campeon, identificadorDestino);
        }
    }

    private void refrescarTienda() {
        ejecutarAccion(servicio::refrescarTienda, "Tienda actualizada.");
    }

    private void venderCampeonSeleccionado() {
        if (identificadorSeleccionado.startsWith("BANCO:")) {
            int indiceBanco = obtenerIndiceBancoSeleccionado();
            ejecutarAccion(
                    () -> servicio.venderDelBanco(indiceBanco),
                    "Unidad vendida.");
        } else if (identificadorSeleccionado.startsWith("TABLERO:")) {
            int[] posicion = obtenerCoordenadasTableroSeleccionado();
            ejecutarAccion(
                    () -> servicio.venderDelTablero(posicion[0], posicion[1]),
                    "Unidad vendida.");
        } else {
            mostrarMensaje(
                    "Selecciona un campeón de la banca o del tablero para vender.",
                    true);
        }
    }

    private int obtenerIndiceBancoSeleccionado() {
        int indice = Integer.parseInt(
                identificadorSeleccionado.substring("BANCO:".length()));
        return indice;
    }

    private int[] obtenerCoordenadasTableroSeleccionado() {
        String[] partes = identificadorSeleccionado.split(":");
        int[] coordenadas = {
                Integer.parseInt(partes[1]),
                Integer.parseInt(partes[2])
        };
        return coordenadas;
    }

    private void seleccionarCampeon(
            Optional<VistaPartida.Campeon> campeon, String identificador) {
        if (campeon.isPresent()) {
            if (identificador.equals(identificadorSeleccionado)) {
                limpiarSeleccion();
                limpiarMensaje();
            } else {
                campeonSeleccionado = campeon.get();
                identificadorSeleccionado = identificador;
                mostrarMensaje("Seleccionado: " + campeonSeleccionado.nombre() + ".", false);
            }
        } else if (identificadorSeleccionado.isEmpty()) {
            campeonSeleccionado = null;
        } else {
            mostrarMensaje("Origen seleccionado; elige un destino o pulsa Esc para cancelar.", false);
        }
    }

    private void ejecutarAccion(Runnable accion, String mensajeExito) {
        boolean ejecutada = false;
        try {
            accion.run();
            ejecutada = true;
        } catch (FalloAplicacion fallo) {
            mostrarMensaje(MensajesArena.paraFallo(fallo.obtenerCodigo()), true);
        }
        if (ejecutada) {
            actualizarVista();
            limpiarSeleccion();
            mostrarMensaje(mensajeExito, false);
        }
    }

    private void limpiarSeleccion() {
        campeonSeleccionado = null;
        identificadorSeleccionado = "";
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        mensajeInterfaz = mensaje;
        tiempoMensaje = 3;
        mensajeEsError = esError;
    }

    private void limpiarMensaje() {
        mensajeInterfaz = null;
        tiempoMensaje = 0;
    }

    private void actualizarMensaje(float delta) {
        if (mensajeInterfaz != null) {
            tiempoMensaje = Math.max(0, tiempoMensaje - delta);
            if (tiempoMensaje == 0) {
                limpiarMensaje();
            }
        }
    }
}
