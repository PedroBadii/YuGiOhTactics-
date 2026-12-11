package org.ayed.aplicacion;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.ayed.persistencia.PersistenciaPartida;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.combate.evento.EventoCombate;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.partida.EstadoPartida;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.sinergia.SinergiaActiva;
import org.ayed.tft.tablero.Tablero;

/**
 * Casos de uso de una partida y consultas que entregan proyecciones de lectura.
 * <p>
 * Esta capa coordina el dominio y la persistencia para que cualquier interfaz
 * ejecute las mismas operaciones sin duplicar reglas.
 */
public class ServicioPartida {
    private final Partida partida;
    private final VectorDinamico<Campeon> campeonesDelCombate;
    private final VectorDinamico<Boolean> equiposDelCombate;

    /**
     * Crea el servicio para una partida ya inicializada.
     *
     * @param partida Partida sobre la que se van a ejecutar los casos de uso.
     *                No puede ser nula.
     * @throws IllegalArgumentException si la partida es nula.
     */
    public ServicioPartida(Partida partida) {
        if (partida == null) {
            throw new IllegalArgumentException();
        }
        this.partida = partida;
        this.campeonesDelCombate = new VectorDinamico<>();
        this.equiposDelCombate = new VectorDinamico<>();
    }

    /**
     * Obtiene una proyección independiente del estado visible de la partida.
     *
     * @return los datos necesarios para presentar la partida.
     */
    public VistaPartida obtenerVistaPartida() {
        Ejercito ejercito = this.partida.obtenerEjercitoJugador();
        List<Optional<VistaPartida.Campeon>> banco = new ArrayList<>();
        List<Optional<VistaPartida.Campeon>> ofertas = new ArrayList<>();
        List<List<Optional<VistaPartida.Campeon>>> tablero = new ArrayList<>();
        List<String> inventario = new ArrayList<>();
        List<VistaPartida.Componente> componentes = new ArrayList<>();
        List<VistaPartida.Sinergia> sinergias = new ArrayList<>();

        for (int indice = 0; indice < ejercito.obtenerCapacidadDelBanco(); indice++) {
            banco.add(Optional.ofNullable(
                    crearVistaCampeon(ejercito.obtenerDelBanco(indice))));
        }
        for (int indice = 0; indice < ejercito.obtenerCantidadOfertas(); indice++) {
            ofertas.add(Optional.ofNullable(
                    crearVistaCampeon(ejercito.obtenerOferta(indice))));
        }
        for (int fila = 0; fila < ejercito.obtenerFilasDelTablero(); fila++) {
            List<Optional<VistaPartida.Campeon>> filaTablero = new ArrayList<>();
            for (int columna = 0; columna < ejercito.obtenerColumnasDelTablero(); columna++) {
                filaTablero.add(Optional.ofNullable(
                        crearVistaCampeon(ejercito.obtenerDelTablero(fila, columna))));
            }
            tablero.add(filaTablero);
        }
        for (int indice = 0; indice < ejercito.obtenerCantidadObjetos(); indice++) {
            inventario.add(ejercito.obtenerObjeto(indice).obtenerNombre());
        }
        VectorDinamico<Componente> componentesDominio =
                this.partida.obtenerConfiguracion().obtenerComponentes();
        for (int indice = 0; indice < componentesDominio.tamanio(); indice++) {
            Componente componente = componentesDominio.obtener(indice);
            componentes.add(new VistaPartida.Componente(
                    componente.obtenerNombre(),
                    componente.obtenerEstadistica().toString(),
                    componente.obtenerBonificacionBase()));
        }
        VectorDinamico<SinergiaActiva> sinergiasDominio =
                this.partida.obtenerSinergiasAliadas();
        for (int indice = 0; indice < sinergiasDominio.tamanio(); indice++) {
            sinergias.add(crearVistaSinergia(sinergiasDominio.obtener(indice)));
        }

        VistaPartida vista = new VistaPartida(
                this.partida.obtenerEstado(),
                this.partida.obtenerNivelActual(),
                this.partida.obtenerMaximoCombates(),
                this.partida.obtenerComponentesInicialesRestantes(),
                this.partida.hayRecompensaPendiente(),
                ejercito.obtenerOro(),
                ejercito.obtenerCostoRefresco(),
                ejercito.obtenerPrimeraFilaAliada(),
                ejercito.obtenerFilasDelTablero(),
                ejercito.obtenerColumnasDelTablero(),
                banco,
                ofertas,
                tablero,
                inventario,
                componentes,
                sinergias);
        return vista;
    }

    /**
     * Obtiene una proyección del combate actual sin exponer sus objetos internos.
     *
     * @return el estado visible del combate.
     */
    public VistaCombate obtenerVistaCombate() {
        Combate combate = this.partida.obtenerCombateActual();
        Tablero tablero = combate.obtenerTablero();
        List<List<Integer>> casillas = crearCasillasVacias(
                tablero.obtenerFilas(), tablero.obtenerColumnas());
        List<VistaCombate.Unidad> unidades = new ArrayList<>();

        for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon campeon = tablero.obtener(fila, columna);
                if (campeon != null) {
                    int identificador = obtenerIdentificadorCampeon(campeon);
                    casillas.get(fila).set(columna, identificador);
                }
            }
        }
        for (int indice = 0; indice < this.campeonesDelCombate.tamanio(); indice++) {
            Campeon campeon = this.campeonesDelCombate.obtener(indice);
            int filaActual = -1;
            int columnaActual = -1;
            for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
                for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                    if (tablero.obtener(fila, columna) == campeon) {
                        filaActual = fila;
                        columnaActual = columna;
                    }
                }
            }
            unidades.add(new VistaCombate.Unidad(
                    indice,
                    filaActual,
                    columnaActual,
                    this.equiposDelCombate.obtener(indice),
                    campeon.obtenerNombre(),
                    campeon.obtenerAbreviatura(),
                    campeon.obtenerVidaActual(),
                    combate.obtenerEstadisticaEfectiva(campeon, Estadistica.VIDA),
                    obtenerNombreTipo(campeon),
                    obtenerNombreEstrellaGuardiana(campeon),
                    campeon.estaVivo()));
        }
        List<VistaPartida.Sinergia> sinergiasAliadas =
                crearVistasSinergia(combate.obtenerSinergiasAliadas());
        List<VistaPartida.Sinergia> sinergiasEnemigas =
                crearVistasSinergia(combate.obtenerSinergiasEnemigas());
        VistaCombate vista = new VistaCombate(
                this.partida.obtenerNivelActual(),
                combate.obtenerCicloActual(),
                casillas,
                unidades,
                sinergiasAliadas,
                sinergiasEnemigas);
        return vista;
    }

    public EstadoPartida obtenerEstado() {
        EstadoPartida estado = this.partida.obtenerEstado();
        return estado;
    }

    public int obtenerComponentesInicialesRestantes() {
        int restantes = this.partida.obtenerComponentesInicialesRestantes();
        return restantes;
    }

    public boolean hayRecompensaPendiente() {
        boolean pendiente = this.partida.hayRecompensaPendiente();
        return pendiente;
    }

    public void elegirComponenteInicial(int indice) {
        Componente componente =
                this.partida.obtenerConfiguracion().obtenerComponentes().obtener(indice);
        this.partida.elegirComponenteInicial(componente);
    }

    public void reclamarRecompensaDeVictoria(int indice) {
        Componente componente =
                this.partida.obtenerConfiguracion().obtenerComponentes().obtener(indice);
        this.partida.reclamarRecompensaDeVictoria(componente);
    }

    public void comprar(int oferta) {
        this.partida.obtenerEjercitoJugador().comprar(oferta);
    }

    public void refrescarTienda() {
        this.partida.obtenerEjercitoJugador().refrescarTienda();
    }

    public void venderDelBanco(int indice) {
        this.partida.obtenerEjercitoJugador().venderDelBanco(indice);
    }

    public void desplegar(int indiceBanco, int fila, int columna) {
        this.partida.obtenerEjercitoJugador().desplegar(indiceBanco, fila, columna);
    }

    public void replegar(int fila, int columna) {
        this.partida.obtenerEjercitoJugador().replegar(fila, columna);
    }

    public void combinarObjetos(int primero, int segundo) {
        this.partida.obtenerEjercitoJugador().combinarObjetosInventario(
                primero,
                segundo,
                this.partida.obtenerConfiguracion().obtenerCombinador());
    }

    public void equiparObjeto(int indiceObjeto, int fila, int columna) {
        this.partida.obtenerEjercitoJugador().equiparDesdeInventario(
                indiceObjeto, fila, columna);
    }

    public void desequiparObjeto(int fila, int columna, int indiceObjeto) {
        this.partida.obtenerEjercitoJugador().desequiparAlInventario(
                fila, columna, indiceObjeto);
    }

    public void guardarPartida(String ruta) {
        PersistenciaPartida.guardar(this.partida, ruta);
    }

    public void cargarPartida(String ruta) {
        PersistenciaPartida.cargar(this.partida, ruta);
        limpiarIdentidadesCombate();
    }

    public void iniciarCombate() {
        this.partida.iniciarCombate();
        capturarIdentidadesCombate();
    }

    public void avanzarCiclo() {
        this.partida.avanzar();
    }

    public VectorDinamico<EventoCombate> obtenerEventosCombateDesde(int indice) {
        VectorDinamico<EventoCombate> eventos =
                this.partida.obtenerCombateActual().obtenerEventosDesde(indice);
        return eventos;
    }

    public Resultado obtenerResultadoUltimoCombate() {
        Resultado resultado = this.partida.obtenerResultadoUltimoCombate();
        return resultado;
    }

    private VistaPartida.Campeon crearVistaCampeon(Campeon campeon) {
        VistaPartida.Campeon vista = null;
        if (campeon != null) {
            List<String> objetos = new ArrayList<>();
            for (int indice = 0; indice < campeon.obtenerCantidadObjetos(); indice++) {
                Objeto objeto = campeon.obtenerObjeto(indice);
                objetos.add(objeto.obtenerNombre());
            }
            vista = new VistaPartida.Campeon(
                    campeon.obtenerNombre(),
                    campeon.obtenerAbreviatura(),
                    campeon.obtenerRareza().toString(),
                    campeon.obtenerRareza().obtenerCosto(),
                    campeon.obtenerEstrellas(),
                    campeon.obtenerVidaActual(),
                    obtenerNombreEstrellaGuardiana(campeon),
                    obtenerNombreTipo(campeon),
                    objetos);
        }
        return vista;
    }

    private VistaPartida.Sinergia crearVistaSinergia(SinergiaActiva sinergia) {
        VistaPartida.Sinergia vista = new VistaPartida.Sinergia(
                sinergia.obtenerNombre(),
                sinergia.obtenerCantidadCampeones(),
                sinergia.obtenerNivel(),
                sinergia.obtenerBonificacion(),
                sinergia.obtenerEstadisticaBonificada().toString());
        return vista;
    }

    private List<VistaPartida.Sinergia> crearVistasSinergia(
            VectorDinamico<SinergiaActiva> sinergiasDominio) {
        List<VistaPartida.Sinergia> sinergias = new ArrayList<>();
        for (int indice = 0; indice < sinergiasDominio.tamanio(); indice++) {
            sinergias.add(crearVistaSinergia(sinergiasDominio.obtener(indice)));
        }
        return sinergias;
    }

    private List<List<Integer>> crearCasillasVacias(int filas, int columnas) {
        List<List<Integer>> casillas = new ArrayList<>();
        for (int fila = 0; fila < filas; fila++) {
            List<Integer> filaCasillas = new ArrayList<>();
            for (int columna = 0; columna < columnas; columna++) {
                filaCasillas.add(-1);
            }
            casillas.add(filaCasillas);
        }
        return casillas;
    }

    private void capturarIdentidadesCombate() {
        limpiarIdentidadesCombate();
        Combate combate = this.partida.obtenerCombateActual();
        Tablero tablero = combate.obtenerTablero();
        for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon campeon = tablero.obtener(fila, columna);
                if (campeon != null) {
                    this.campeonesDelCombate.agregar(campeon);
                    this.equiposDelCombate.agregar(combate.esAliado(campeon));
                }
            }
        }
    }

    private void limpiarIdentidadesCombate() {
        while (this.campeonesDelCombate.tamanio() > 0) {
            this.campeonesDelCombate.eliminar();
        }
        while (this.equiposDelCombate.tamanio() > 0) {
            this.equiposDelCombate.eliminar();
        }
    }

    private int obtenerIdentificadorCampeon(Campeon campeon) {
        int identificador = -1;
        for (int indice = 0; indice < this.campeonesDelCombate.tamanio(); indice++) {
            if (this.campeonesDelCombate.obtener(indice) == campeon) {
                identificador = indice;
            }
        }
        if (identificador < 0) {
            throw new IllegalStateException("El tablero contiene una unidad ajena al combate.");
        }
        return identificador;
    }

    private String obtenerNombreEstrellaGuardiana(Campeon campeon) {
        String nombre = campeon.obtenerEstrellaGuardiana() == null
                ? "-"
                : campeon.obtenerEstrellaGuardiana().obtenerNombre();
        return nombre;
    }

    private String obtenerNombreTipo(Campeon campeon) {
        String nombre = campeon.obtenerTipo() == null
                ? "-"
                : campeon.obtenerTipo().obtenerNombre();
        return nombre;
    }
}
