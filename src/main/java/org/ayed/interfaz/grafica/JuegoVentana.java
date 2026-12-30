package org.ayed.interfaz.grafica;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.Screen;
import java.util.function.Supplier;
import org.ayed.aplicacion.CodigoErrorAplicacion;
import org.ayed.aplicacion.FalloAplicacion;
import org.ayed.aplicacion.ServicioPartida;

public class JuegoVentana extends Game {
    private final Supplier<ServicioPartida> proveedorServicioPartida;
    private Music musicaPrincipal;
    private ServicioPartida servicioPartida;
    private PantallaMenu pantallaMenu;
    private PantallaArena pantallaArena;

    public JuegoVentana(Supplier<ServicioPartida> proveedorServicioPartida) {
        if (proveedorServicioPartida == null) {
            throw new IllegalArgumentException();
        }
        this.proveedorServicioPartida = proveedorServicioPartida;
    }

    @Override
    public void create() {
        musicaPrincipal = Gdx.audio.newMusic(Gdx.files.internal("docs/Musica/Start.mp3"));
        musicaPrincipal.setLooping(true);
        musicaPrincipal.play();
        setScreen(new PantallaInicio(this));
    }

    public void mostrarMenu() {
        pantallaMenu = new PantallaMenu(this);
        cambiarPantalla(pantallaMenu);
    }

    public void elegirOpcionMenu(int opcion) {
        switch (opcion) {
            case 0 -> iniciarNuevaPartida();
            case 1 -> cargarPartida();
            default -> throw new IllegalArgumentException("La opción del menú no es válida.");
        }
    }

    public void elegirComponenteInicial(int indice) {
        servicioPartida.elegirComponenteInicial(indice);
        pantallaArena.actualizarVista();
    }

    public void mostrarMensajeMenu(String mensaje) {
        pantallaMenu.mostrarMensaje(mensaje);
    }

    public void mostrarArena() {
        pantallaArena = new PantallaArena(this, servicioPartida);
        cambiarPantalla(pantallaArena);
    }

    public void mostrarCombate() {
        cambiarPantalla(new PantallaCombate(this, servicioPartida));
    }

    private void iniciarNuevaPartida() {
        servicioPartida = proveedorServicioPartida.get();
        pantallaArena = new PantallaArena(this, servicioPartida);
        cambiarPantalla(pantallaArena);
    }

    private void cargarPartida() {
        ServicioPartida servicioNuevo = proveedorServicioPartida.get();
        if (servicioNuevo.hayPartidaGuardada()) {
            try {
                servicioNuevo.cargarPartida();
                servicioPartida = servicioNuevo;
                pantallaArena = new PantallaArena(this, servicioPartida);
                cambiarPantalla(pantallaArena);
            } catch (FalloAplicacion fallo) {
                mostrarMensajeMenu(describirFalloCarga(fallo));
            }
        } else {
            mostrarMensajeMenu("No hay una partida guardada.");
        }
    }

    private String describirFalloCarga(FalloAplicacion fallo) {
        String mensaje;
        CodigoErrorAplicacion codigo = fallo.obtenerCodigo();
        if (codigo == CodigoErrorAplicacion.ARCHIVO_NO_EXISTE) {
            mensaje = "No hay una partida guardada.";
        } else if (codigo == CodigoErrorAplicacion.ARCHIVO_NO_GUARDADO) {
            mensaje = "No se pudo leer la partida guardada.";
        } else {
            mensaje = "No se pudo cargar la partida guardada.";
        }
        return mensaje;
    }

    private void cambiarPantalla(Screen pantallaNueva) {
        Screen pantallaAnterior = getScreen();
        setScreen(pantallaNueva);
        if (pantallaAnterior != null) {
            pantallaAnterior.dispose();
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        musicaPrincipal.dispose();
    }
}
