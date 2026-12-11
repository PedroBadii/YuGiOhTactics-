package org.ayed.aplicacion;

import org.ayed.persistencia.PersistenciaPartida;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.partida.EstadoPartida;
import org.ayed.tft.partida.Partida;
import org.ayed.tft.tablero.Tablero;

/**
 * Casos de uso de una partida.
 * <p>
 * Esta capa coordina el dominio y la persistencia para que cualquier interfaz
 * (consola, libGDX u otra) ejecute las mismas operaciones sin duplicar reglas.
 * No conoce detalles de presentación ni de formato de archivo.
 */
public class ServicioPartida {
    private final Partida partida;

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
    }

    /**
     * Obtiene la partida administrada por el servicio.
     *
     * @return la partida.
     */
    public Partida obtenerPartida() {
        return this.partida;
    }

    /**
     * Obtiene la etapa actual de la partida.
     *
     * @return el estado de la partida.
     */
    public EstadoPartida obtenerEstado() {
        return this.partida.obtenerEstado();
    }

    /**
     * Obtiene el nivel/combate que se está preparando.
     *
     * @return el nivel actual.
     */
    public int obtenerNivelActual() {
        return this.partida.obtenerNivelActual();
    }

    /**
     * Obtiene el ejército del jugador.
     *
     * @return el ejército del jugador.
     */
    public Ejercito obtenerEjercitoJugador() {
        return this.partida.obtenerEjercitoJugador();
    }

    /**
     * Obtiene cuántos componentes iniciales faltan elegir.
     *
     * @return la cantidad de elecciones iniciales pendientes.
     */
    public int obtenerComponentesInicialesRestantes() {
        return this.partida.obtenerComponentesInicialesRestantes();
    }

    /**
     * Indica si hay una recompensa de victoria sin reclamar.
     *
     * @return true si hay una recompensa pendiente.
     */
    public boolean hayRecompensaPendiente() {
        return this.partida.hayRecompensaPendiente();
    }

    /**
     * Agrega al inventario un componente elegido como equipamiento inicial.
     *
     * @param componente Componente elegido. No puede ser nulo.
     */
    public void elegirComponenteInicial(Componente componente) {
        this.partida.elegirComponenteInicial(componente);
    }

    /**
     * Agrega al inventario el componente elegido como recompensa por la victoria.
     *
     * @param componente Componente elegido. No puede ser nulo.
     */
    public void reclamarRecompensaDeVictoria(Componente componente) {
        this.partida.reclamarRecompensaDeVictoria(componente);
    }

    /**
     * Compra la oferta indicada de la tienda.
     *
     * @param oferta Índice de la oferta.
     */
    public void comprar(int oferta) {
        this.partida.obtenerEjercitoJugador().comprar(oferta);
    }

    /**
     * Refresca la tienda pagando el costo correspondiente.
     */
    public void refrescarTienda() {
        this.partida.obtenerEjercitoJugador().refrescarTienda();
    }

    /**
     * Vende el campeón indicado del banco.
     *
     * @param indice Índice del campeón en el banco.
     */
    public void venderDelBanco(int indice) {
        this.partida.obtenerEjercitoJugador().venderDelBanco(indice);
    }

    /**
     * Despliega un campeón del banco en el tablero aliado.
     *
     * @param indiceBanco Índice del campeón en el banco.
     * @param fila        Fila de destino.
     * @param columna     Columna de destino.
     */
    public void desplegar(int indiceBanco, int fila, int columna) {
        this.partida.obtenerEjercitoJugador().desplegar(indiceBanco, fila, columna);
    }

    /**
     * Repliega al banco el campeón desplegado en la casilla indicada.
     *
     * @param fila    Fila del campeón.
     * @param columna Columna del campeón.
     */
    public void replegar(int fila, int columna) {
        this.partida.obtenerEjercitoJugador().replegar(fila, columna);
    }

    /**
     * Combina dos componentes del inventario.
     *
     * @param primero Índice del primer componente.
     * @param segundo Índice del segundo componente.
     */
    public void combinarObjetos(int primero, int segundo) {
        this.partida.obtenerEjercitoJugador().combinarObjetosInventario(
                primero,
                segundo,
                this.partida.obtenerConfiguracion().obtenerCombinador());
    }

    /**
     * Equipa un objeto del inventario a un campeón desplegado.
     *
     * @param indiceObjeto Índice del objeto en el inventario.
     * @param fila         Fila del campeón.
     * @param columna      Columna del campeón.
     */
    public void equiparObjeto(int indiceObjeto, int fila, int columna) {
        this.partida.obtenerEjercitoJugador().equiparDesdeInventario(
                indiceObjeto, fila, columna);
    }

    /**
     * Devuelve al inventario un objeto equipado por un campeón desplegado.
     *
     * @param fila         Fila del campeón.
     * @param columna      Columna del campeón.
     * @param indiceObjeto Índice del objeto equipado.
     */
    public void desequiparObjeto(int fila, int columna, int indiceObjeto) {
        this.partida.obtenerEjercitoJugador().desequiparAlInventario(
                fila, columna, indiceObjeto);
    }

    /**
     * Guarda la partida en la ruta indicada.
     *
     * @param ruta Ruta del archivo.
     */
    public void guardarPartida(String ruta) {
        PersistenciaPartida.guardar(this.partida, ruta);
    }

    /**
     * Carga la partida desde la ruta indicada.
     *
     * @param ruta Ruta del archivo.
     */
    public void cargarPartida(String ruta) {
        PersistenciaPartida.cargar(this.partida, ruta);
    }

    /**
     * Inicia el combate correspondiente al nivel actual.
     */
    public void iniciarCombate() {
        this.partida.iniciarCombate();
    }

    /**
     * Avanza un ciclo del combate actual.
     */
    public void avanzarCiclo() {
        this.partida.avanzar();
    }

    /**
     * Resuelve el combate actual hasta que termine.
     *
     * @return el resultado final del combate.
     */
    public Resultado resolverCombate() {
        Resultado resultado = this.partida.resolverCombate();
        return resultado;
    }

    /**
     * Obtiene el combate actual.
     *
     * @return el combate en curso.
     */
    public Combate obtenerCombateActual() {
        return this.partida.obtenerCombateActual();
    }

    /**
     * Obtiene el tablero del combate actual.
     *
     * @return el tablero del combate.
     */
    public Tablero obtenerTableroCombate() {
        Tablero tablero = this.partida.obtenerCombateActual().obtenerTablero();
        return tablero;
    }

    /**
     * Obtiene el ciclo que se está disputando en el combate actual.
     *
     * @return la cantidad de ciclos completados.
     */
    public int obtenerCicloActual() {
        int ciclo = this.partida.obtenerCombateActual().obtenerCicloActual();
        return ciclo;
    }

    /**
     * Obtiene el resultado del último combate finalizado.
     *
     * @return el resultado del último combate.
     */
    public Resultado obtenerResultadoUltimoCombate() {
        return this.partida.obtenerResultadoUltimoCombate();
    }
}
