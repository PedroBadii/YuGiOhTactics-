package org.ayed.tft.ejercito;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.ObjetosLlenosException;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.CampeonNoEncontradoException;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.OfertaVaciaException;
import org.ayed.tft.tienda.Tienda;

/**
 * Ejército del jugador.
 * <p>
 * Coordina la tienda, el banco, el tablero, el inventario de objetos y el oro.
 * Es el único punto por el que pasan las operaciones de la fase de preparación:
 * comprar, vender, refrescar la tienda, desplegar y replegar campeones, y
 * equipar objetos.
 * <p>
 * El jugador solamente puede desplegar en su mitad del tablero, y a lo sumo
 * tantos campeones como indique su nivel.
 */
public class Ejercito {
    /**
     * Constructor de Ejercito.
     * <p>
     * El ejército arranca en nivel uno, sin oro y sin objetos.
     *
     * @param tienda  Tienda en la que compra el jugador.
     *                No puede ser nula.
     * @param banco   Banco de campeones del jugador.
     *                No puede ser nulo.
     * @param tablero Tablero sobre el que despliega el jugador.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si algún parámetro es nulo.
     */
    public Ejercito(Tienda tienda, Banco banco, Tablero tablero) {
        // TODO: Completar.
    }

    /**
     * Obtiene el oro del jugador.
     *
     * @return la cantidad de oro disponible.
     */
    public int obtenerOro() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Suma oro al jugador.
     *
     * @param cantidad Oro a sumar.
     *                 No puede ser negativa.
     * @throws IllegalArgumentException si la cantidad es negativa.
     */
    public void agregarOro(int cantidad) {
        // TODO: Completar.
    }

    /**
     * Obtiene el nivel del jugador.
     *
     * @return el nivel actual, que es también el máximo de campeones desplegables.
     */
    public int obtenerNivel() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Sube al jugador un nivel, permitiéndole desplegar un campeón más.
     */
    public void subirNivel() {
        // TODO: Completar.
    }

    /**
     * Compra el campeón que la tienda ofrece en la oferta indicada y lo coloca en el banco.
     * <p>
     * Al incorporarse el campeón, tres copias de un mismo campeón con la misma
     * cantidad de estrellas, estén donde estén, se combinan en una sola con una
     * estrella más, y esa combinación puede volver a disparar otra (hasta el máximo).
     * Los objetos que llevaran las copias combinadas vuelven al inventario del jugador.
     * <p>
     * La operación es atómica: si el jugador no tiene oro suficiente o no hay lugar
     * en el banco, no se descuenta oro, no se consume la copia de la reserva y la
     * oferta de la tienda queda intacta.
     *
     * @param oferta Oferta de la tienda a comprar.
     *               Debe estar entre cero y la cantidad de ofertas de la tienda
     *               menos uno, y no estar vacía.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     * @throws OfertaVaciaException      si la oferta está vacía.
     * @throws OroInsuficienteException  si el jugador no tiene oro para pagarlo.
     * @throws BancoLlenoException       si no hay lugar en el banco.
     */
    public void comprar(int oferta) {
        // TODO: Completar.
    }

    /**
     * Vende el campeón que está en la posición indicada del banco.
     * <p>
     * Devuelve al jugador el oro que corresponde a la rareza y las estrellas del
     * campeón, devuelve sus copias a la reserva de la tienda, y sus objetos
     * equipados al inventario del jugador.
     *
     * @param indice Posición del banco.
     *               Debe estar entre 0 y la capacidad del banco menos uno, y estar ocupada.
     * @throws PosicionInvalidaException si el índice está fuera de rango o la posición está libre.
     */
    public void venderDelBanco(int indice) {
        // TODO: Completar.
    }

    /**
     * Vende el campeón que está en la celda indicada del tablero.
     * <p>
     * Devuelve al jugador el oro que corresponde a la rareza y las estrellas del
     * campeón, devuelve sus copias a la reserva de la tienda, y sus objetos
     * equipados al inventario del jugador.
     *
     * @param fila    Fila de la celda. Debe estar dentro de la mitad del jugador.
     * @param columna Columna de la celda. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     */
    public void venderDelTablero(int fila, int columna) {
        // TODO: Completar.
    }

    /**
     * Refresca la tienda a cambio de oro.
     *
     * @throws OroInsuficienteException si el jugador no tiene oro suficiente para
     *                                  refrescarla.
     */
    public void refrescarTienda() {
        // TODO: Completar.
    }

    /**
     * Mueve un campeón del banco a una celda del tablero.
     *
     * @param indiceBanco Posición del banco.
     *                    Debe estar dentro del banco y estar ocupada.
     * @param fila        Fila de destino. Debe estar dentro de la mitad del jugador.
     * @param columna     Columna de destino. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException   si la posición del banco o la celda no son válidas.
     * @throws ZonaNoPermitidaException    si la celda no pertenece a la mitad del jugador.
     * @throws EspacioOcupadoException     si la celda ya aloja un campeón.
     * @throws LimiteDeUnidadesException   si el jugador ya tiene desplegados tantos
     *                                     campeones como su nivel.
     */
    public void desplegar(int indiceBanco, int fila, int columna) {
        // TODO: Completar.
    }

    /**
     * Mueve un campeón del tablero al banco.
     *
     * @param fila    Fila de la celda. Debe estar dentro de la mitad del jugador.
     * @param columna Columna de la celda. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     * @throws BancoLlenoException       si no hay lugar en el banco.
     */
    public void replegar(int fila, int columna) {
        // TODO: Completar.
    }

    /**
     * Agrega un objeto al inventario del jugador.
     *
     * @param objeto Objeto a agregar.
     *               No puede ser nulo.
     * @throws IllegalArgumentException si el objeto es nulo.
     */
    public void agregarObjeto(Objeto objeto) {
        // TODO: Completar.
    }

    /**
     * Equipa un objeto del inventario a un campeón del tablero.
     * <p>
     * El objeto sale del inventario del jugador.
     *
     * @param indiceObjeto Posición del objeto en el inventario.
     *                     Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @param fila         Fila del campeón. Debe estar dentro de la mitad del jugador.
     * @param columna      Columna del campeón. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si el índice o la celda no son válidos, o la
     *                                   celda está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     * @throws ObjetosLlenosException    si el campeón ya lleva la cantidad máxima de
     *                                   objetos.
     */
    public void equiparDesdeInventario(int indiceObjeto, int fila, int columna) {
        // TODO: Completar.
    }

    /**
     * Obtiene la cantidad de objetos que hay en el inventario del jugador.
     *
     * @return la cantidad de objetos sin equipar.
     */
    public int obtenerCantidadObjetos() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene un objeto del inventario del jugador, sin quitarlo.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto en esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto obtenerObjeto(int indice) {
        // TODO: Completar.
        return null;
    }

    /**
     * Obtiene la cantidad de posiciones que tiene el banco del jugador.
     *
     * @return la capacidad del banco.
     */
    public int obtenerCapacidadDelBanco() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene el campeón que ocupa una posición del banco, sin quitarlo.
     *
     * @param indice Posición del banco.
     *               Debe estar entre 0 y obtenerCapacidadDelBanco() - 1.
     * @return el campeón en esa posición, o null si está libre.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtenerDelBanco(int indice) {
        // TODO: Completar.
        return null;
    }

    /**
     * Obtiene la cantidad de filas del tablero sobre el que juega el jugador.
     *
     * @return la cantidad de filas.
     */
    public int obtenerFilasDelTablero() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene la cantidad de columnas del tablero sobre el que juega el jugador.
     *
     * @return la cantidad de columnas.
     */
    public int obtenerColumnasDelTablero() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene el campeón que ocupa una celda del tablero, sin quitarlo.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilasDelTablero() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnasDelTablero() - 1.
     * @return el campeón en esa celda, o null si está vacía.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     */
    public Campeon obtenerDelTablero(int fila, int columna) {
        // TODO: Completar.
        return null;
    }

    /**
     * Obtiene cuántas copias de un campeón quedan en la reserva de la tienda.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return la cantidad de copias disponibles.
     * @throws IllegalArgumentException     si el nombre es nulo.
     * @throws CampeonNoEncontradoException si no hay un campeón con ese nombre en el catálogo.
     */
    public int obtenerCopiasEnReserva(String nombre) {
        // TODO: Completar.
        return 0;
    }

    /**
     * Guarda el estado completo del ejército en un archivo.
     * <p>
     * Se guarda el oro, el nivel, los campeones del banco y del tablero con sus
     * posiciones, estrellas y objetos equipados, los objetos del inventario y las
     * copias que quedan en la reserva de la tienda.
     *
     * @param ruta Ruta del archivo a escribir.
     *             No puede ser nula ni vacía.
     * @throws IllegalArgumentException si la ruta es nula o vacía.
     */
    public void guardar(String ruta) {
        // TODO: Completar.
    }

    /**
     * Reconstruye un ejército a partir de un archivo guardado.
     *
     * @param ruta      Ruta del archivo a leer.
     *                  No puede ser nula ni vacía y debe existir.
     * @param catalogo  Catálogo con el que se resuelven los campeones guardados.
     *                  No puede ser nulo.
     * @param rng Fuente de aleatoriedad para la tienda reconstruida.
     *                  No puede ser nula.
     * @return el ejército reconstruido.
     * @throws IllegalArgumentException     si algún parámetro es nulo, o la ruta es vacía.
     * @throws ArchivoNoExistenteException  si el archivo no existe o no puede leerse.
     * @throws CampeonNoEncontradoException si el archivo menciona un campeón que no está
     *                                      en el catálogo.
     */
    public static Ejercito cargar(String ruta, Catalogo catalogo, RNG rng) {
        // TODO: Completar.
        return null;
    }
}
