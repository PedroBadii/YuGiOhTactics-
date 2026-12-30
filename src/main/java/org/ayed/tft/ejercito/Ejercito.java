package org.ayed.tft.ejercito;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Combinador;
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

//lo voy a hacer vector dinámico
public class Ejercito {

    private int nivel;
    private Tienda tienda;
    private Banco banco;
    private Tablero tablero; //esto se va a usar para guardar los campeones desplegados
    private VectorDinamico<Objeto> inventario;
    private int oro;

    private static final int ORO_PARA_REFRESCAR = 2;
    private static final int CAPACIDAD_BANCO = 9;
    private static final int FILAS_TABLERO = 8;
    private static final int COLUMNAS_TABLERO = 8;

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

        if (tienda == null || banco == null || tablero == null) {
            throw new IllegalArgumentException();
        }

        nivel = 1;
        this.tienda = tienda;
        this.banco = banco;
        this.tablero = tablero;
        inventario = new VectorDinamico<>();
        oro = 0;

    }

    /**
     * Obtiene el oro del jugador.
     *
     * @return la cantidad de oro disponible.
     */
    public int obtenerOro() {
        return oro;
    }

    /**
     * Suma oro al jugador.
     *
     * @param cantidad Oro a sumar.
     *                 No puede ser negativa.
     * @throws IllegalArgumentException si la cantidad es negativa.
     */
    public void agregarOro(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException();
        }
        oro += cantidad;
    }

    /**
     * Obtiene el nivel del jugador.
     *
     * @return el nivel actual, que es también el máximo de campeones desplegables.
     */
    public int obtenerNivel() {
        return nivel;
    }

    /**
     * Sube al jugador un nivel y actualiza la tienda sin costo.
     */
    public void subirNivel() {
        nivel++;
        tienda.refrescar();
    }

    //metodo agregado por mi
    private int obtenerCantidadCopias(Campeon campeon) {
        int contadorCopias = 0;

        //itero el banco y voy sumando copias

        for (int i=0; i < banco.obtenerCapacidad(); i++) {
            //tengo que comparar por nombre y por estrella, si uso el campeon completo estoy comparando
            //el espacio de memoria y fallan las pruebas
            if (banco.obtener(i) != null && banco.obtener(i).obtenerNombre().equals(campeon.obtenerNombre()) &&
                    banco.obtener(i).obtenerEstrellas() == campeon.obtenerEstrellas()) {
                contadorCopias++;
            }
        }

        //itero el ejercito y voy sumando copias
        for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon enTablero = tablero.obtener(fila, columna);

                if (enTablero != null &&
                        enTablero.obtenerNombre().equals(campeon.obtenerNombre()) &&
                        enTablero.obtenerEstrellas() == campeon.obtenerEstrellas()) {
                    contadorCopias++;
                }
            }
        }

        return contadorCopias;
    }

    //metodo agregado por mi
    //le saca los objetos al campeon y los agrega al inventario
    public void retirarObjetos(Campeon campeon) {
        while (campeon.obtenerCantidadObjetos() > 0) {
            inventario.agregar(campeon.desequipar(0));
        }
    }

    //metodo agregado por mi
    private void combinarCampeones(Campeon campeon) {
        int estrellasCampeon = campeon.obtenerEstrellas();
        campeon.subirEstrella();

        int eliminados = 0;

        //itero el banco
        int k = 0;
        while (eliminados < 2 && k < banco.obtenerCapacidad()) {
            Campeon enBanco = banco.obtener(k);

            if (enBanco != null &&
                    enBanco.obtenerNombre().equals(campeon.obtenerNombre()) &&
                    enBanco.obtenerEstrellas() == estrellasCampeon) {

                retirarObjetos(enBanco);
                banco.quitar(k);
                eliminados++;
            }
            k++;
        }

        //itero el tablero
        for (int fila = 0; fila < tablero.obtenerFilas() && eliminados < 2; fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas() && eliminados < 2; columna++) {
                Campeon enTablero = tablero.obtener(fila, columna);

                if (enTablero != null &&
                        enTablero.obtenerNombre().equals(campeon.obtenerNombre()) &&
                        enTablero.obtenerEstrellas() == estrellasCampeon) {

                    retirarObjetos(enTablero);
                    tablero.quitar(fila, columna);
                    eliminados++;
                }
            }
        }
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

        Campeon campeonComprado = null;

        if (oferta < 0 || oferta > tienda.obtenerCantidadOfertas()-1) {
            throw new PosicionInvalidaException();
        }
        if (tienda.obtenerOferta(oferta) == null) {
            throw new OfertaVaciaException();
        }
        if (oro < tienda.obtenerOferta(oferta).obtenerRareza().obtenerCosto()) { //oro<=costo según rareza
            throw new OroInsuficienteException();
        }
        if (banco.obtenerCantidad() == banco.obtenerCapacidad()) {
            throw new BancoLlenoException();
        }

        oro -= tienda.obtenerOferta(oferta).obtenerRareza().obtenerCosto();
        campeonComprado = tienda.comprar(oferta);
        banco.colocar(campeonComprado);
        int cantidadCopias = obtenerCantidadCopias(campeonComprado);

        //cantidadCopias ya tiene incorporado que sean del mismo nivel
        while (cantidadCopias >= 3 && campeonComprado.obtenerEstrellas() < 3) {
            combinarCampeones(campeonComprado);
            //vuelvo a preguntar cuantas copias quedan luego de combinar
            cantidadCopias = obtenerCantidadCopias(campeonComprado);
        }
    }

    /**
     * Obtiene el campeón que ofrece la tienda sin comprarlo.
     *
     * @param oferta Índice de la oferta.
     * @return el campeón ofrecido, o null si está vacía.
     */
    public Campeon obtenerOferta(int oferta) {
        return this.tienda.obtenerOferta(oferta);
    }

    /**
     * Obtiene la cantidad de ofertas de la tienda.
     *
     * @return la cantidad de ofertas disponibles.
     */
    public int obtenerCantidadOfertas() {
        return this.tienda.obtenerCantidadOfertas();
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
        if (indice < 0 || indice > banco.obtenerCapacidad()-1 || banco.obtener(indice) == null) {
            throw new PosicionInvalidaException();
        }
        Campeon campeonVenta = banco.obtener(indice);

        oro += (campeonVenta.obtenerRareza().obtenerCosto()*campeonVenta.obtenerEstrellas());
        retirarObjetos(campeonVenta);
        tienda.devolver(campeonVenta);
        banco.quitar(indice);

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
        if (!tablero.esPosicionValida(fila, columna) || tablero.obtener(fila, columna) == null) {
            throw new PosicionInvalidaException();
        }
        if (fila < tablero.obtenerPrimeraFilaAliada()) {
            throw new ZonaNoPermitidaException();
        }

        Campeon campeonVenta = tablero.obtener(fila, columna);
        oro += (campeonVenta.obtenerRareza().obtenerCosto()*campeonVenta.obtenerEstrellas());
        retirarObjetos(campeonVenta);
        tienda.devolver(campeonVenta);
        tablero.quitar(fila, columna);
    }

    /**
     * Refresca la tienda a cambio de oro.
     *
     * @throws OroInsuficienteException si el jugador no tiene oro suficiente para
     *                                  refrescarla.
     */
    public void refrescarTienda() {
        if (oro < ORO_PARA_REFRESCAR) {
            throw new OroInsuficienteException();
        }
        oro -= ORO_PARA_REFRESCAR;
        tienda.refrescar();
    }

    /**
     * Obtiene el costo en oro de refrescar la tienda.
     *
     * @return el costo de refresco.
     */
    public int obtenerCostoRefresco() {
        return ORO_PARA_REFRESCAR;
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
        if (!tablero.esPosicionValida(fila,columna) || indiceBanco < 0
                || indiceBanco >= banco.obtenerCapacidad() || banco.obtener(indiceBanco) == null) {
            throw new PosicionInvalidaException();
        }
        if (fila < tablero.obtenerPrimeraFilaAliada()) {
            throw new ZonaNoPermitidaException();
        }
        if (tablero.obtener(fila, columna) != null) {
            throw new EspacioOcupadoException();
        }
        if (tablero.obtenerCantidad() == nivel) {
            throw new LimiteDeUnidadesException();
        }

        Campeon campeonDesplegado = banco.quitar(indiceBanco);
        tablero.colocar(fila, columna, campeonDesplegado);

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
        if (!tablero.esPosicionValida(fila, columna)) {
            throw new PosicionInvalidaException();
        }
        if (fila < tablero.obtenerPrimeraFilaAliada()) {
            throw new ZonaNoPermitidaException();
        }
        if (banco.obtenerCapacidad() == banco.obtenerCantidad()) {
            throw new BancoLlenoException();
        }
        Campeon campeonReplegado = tablero.quitar(fila, columna);
        banco.colocar(campeonReplegado);
    }

    /**
     * Devuelve al banco una unidad desplegada en la posición indicada.
     *
     * @param fila fila aliada del campeón en el tablero.
     * @param columna columna del campeón en el tablero.
     * @param indiceBanco posición de destino en el banco; debe estar libre.
     * @throws PosicionInvalidaException si alguna posición está fuera de rango.
     * @throws ZonaNoPermitidaException si la unidad no está en la zona aliada.
     * @throws EspacioOcupadoException si la posición de destino del banco está ocupada.
     */
    public void replegar(int fila, int columna, int indiceBanco) {
        if (!tablero.esPosicionValida(fila, columna)
                || indiceBanco < 0
                || indiceBanco >= banco.obtenerCapacidad()) {
            throw new PosicionInvalidaException();
        }
        if (fila < tablero.obtenerPrimeraFilaAliada()) {
            throw new ZonaNoPermitidaException();
        }
        if (banco.obtener(indiceBanco) != null) {
            throw new EspacioOcupadoException();
        }

        Campeon campeonReplegado = tablero.quitar(fila, columna);
        banco.colocar(campeonReplegado, indiceBanco);
    }

    /**
     * Mueve una unidad desplegada entre dos casillas aliadas.
     *
     * @param filaOrigen fila de la unidad.
     * @param columnaOrigen columna de la unidad.
     * @param filaDestino fila de destino.
     * @param columnaDestino columna de destino.
     * @throws PosicionInvalidaException si alguna posición es inválida o el origen está vacío.
     * @throws ZonaNoPermitidaException si el origen o destino no pertenece a la zona aliada.
     * @throws EspacioOcupadoException si el destino está ocupado.
     */
    public void moverEnTablero(int filaOrigen, int columnaOrigen, int filaDestino, int columnaDestino) {
        boolean origenValido = tablero.esPosicionValida(filaOrigen, columnaOrigen);
        boolean destinoValido = tablero.esPosicionValida(filaDestino, columnaDestino);
        if (!origenValido || !destinoValido) {
            throw new PosicionInvalidaException();
        }
        if (filaOrigen < tablero.obtenerPrimeraFilaAliada()
                || filaDestino < tablero.obtenerPrimeraFilaAliada()) {
            throw new ZonaNoPermitidaException();
        }
        tablero.mover(filaOrigen, columnaOrigen, filaDestino, columnaDestino);
    }


    /**
     * Agrega un objeto al inventario del jugador.
     *
     * @param objeto Objeto a agregar.
     *               No puede ser nulo.
     * @throws IllegalArgumentException si el objeto es nulo.
     */
    public void agregarObjeto(Objeto objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException();
        }
        inventario.agregar(objeto);
    }

    /**
     * Combina dos componentes del inventario y los reemplaza por el objeto resultante.
     *
     * @param indicePrimero Índice del primer componente.
     * @param indiceSegundo Índice del segundo componente.
     * @param combinador Combinaciones disponibles.
     * @throws IllegalArgumentException si los índices son iguales, algún objeto no es
     *                                  un componente o el combinador es nulo.
     * @throws PosicionInvalidaException si alguno de los índices está fuera del inventario.
     */
    public void combinarObjetosInventario(
            int indicePrimero,
            int indiceSegundo,
            Combinador combinador) {
        if (combinador == null || indicePrimero == indiceSegundo) {
            throw new IllegalArgumentException();
        }
        if (indicePrimero < 0 || indicePrimero >= inventario.tamanio()
                || indiceSegundo < 0 || indiceSegundo >= inventario.tamanio()) {
            throw new PosicionInvalidaException();
        }

        Objeto objetoPrimero = inventario.obtener(indicePrimero);
        Objeto objetoSegundo = inventario.obtener(indiceSegundo);
        if (!(objetoPrimero instanceof Componente componentePrimero)
                || !(objetoSegundo instanceof Componente componenteSegundo)) {
            throw new IllegalArgumentException();
        }

        Objeto objetoCombinado = combinador.combinar(componentePrimero, componenteSegundo);
        int indiceMayor = Math.max(indicePrimero, indiceSegundo);
        int indiceMenor = Math.min(indicePrimero, indiceSegundo);
        inventario.eliminar(indiceMayor);
        inventario.eliminar(indiceMenor);
        inventario.agregar(objetoCombinado);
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
        if (!tablero.esPosicionValida(fila, columna) || indiceObjeto >= inventario.tamanio() || indiceObjeto < 0) {
            throw new PosicionInvalidaException();
        }

        if (fila < tablero.obtenerPrimeraFilaAliada()) {
            throw new ZonaNoPermitidaException();
        }

        if (tablero.obtener(fila, columna) == null) {
            throw new PosicionInvalidaException();
        }

        if (tablero.obtener(fila, columna).obtenerCantidadObjetos() == 3) {
            throw new ObjetosLlenosException();
        }
        Objeto objetoEquipar = inventario.eliminar(indiceObjeto);
        tablero.obtener(fila, columna).equipar(objetoEquipar);

    }

    /**
     * Desequipa un objeto de un campeón aliado y lo devuelve al inventario.
     *
     * @param fila Fila del campeón en el tablero.
     * @param columna Columna del campeón en el tablero.
     * @param indiceObjeto Posición del objeto equipado.
     * @throws PosicionInvalidaException si la posición está vacía o el índice de objeto no es válido.
     * @throws ZonaNoPermitidaException si la posición no pertenece a la mitad aliada.
     */
    public void desequiparAlInventario(int fila, int columna, int indiceObjeto) {
        if (!tablero.esPosicionValida(fila, columna)) {
            throw new PosicionInvalidaException();
        }
        if (fila < tablero.obtenerPrimeraFilaAliada()) {
            throw new ZonaNoPermitidaException();
        }
        Campeon campeon = tablero.obtener(fila, columna);
        if (campeon == null) {
            throw new PosicionInvalidaException();
        }
        Objeto objeto = campeon.desequipar(indiceObjeto);
        inventario.agregar(objeto);
    }

    /**
     * Obtiene la cantidad de objetos que hay en el inventario del jugador.
     *
     * @return la cantidad de objetos sin equipar.
     */
    public int obtenerCantidadObjetos() {
        return inventario.tamanio();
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
        if (indice < 0 || indice >= inventario.tamanio()) {
            throw new PosicionInvalidaException();
        }
        return inventario.obtener(indice);
    }

    /**
     * Obtiene la cantidad de posiciones que tiene el banco del jugador.
     *
     * @return la capacidad del banco.
     */
    public int obtenerCapacidadDelBanco() {
        return banco.obtenerCapacidad();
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
        if (indice < 0 || indice >= banco.obtenerCapacidad()) {
            throw new PosicionInvalidaException();
        }
        return banco.obtener(indice);
    }

    /**
     * Obtiene la cantidad de filas del tablero sobre el que juega el jugador.
     *
     * @return la cantidad de filas.
     */
    public int obtenerFilasDelTablero() {
        return tablero.obtenerFilas();
    }

    /**
     * Obtiene la cantidad de columnas del tablero sobre el que juega el jugador.
     *
     * @return la cantidad de columnas.
     */
    public int obtenerColumnasDelTablero() {
        return tablero.obtenerColumnas();
    }

    /**
     * Obtiene la primera fila de la zona aliada del tablero.
     *
     * @return la primera fila aliada.
     */
    public int obtenerPrimeraFilaAliada() {
        return tablero.obtenerPrimeraFilaAliada();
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
        if (!tablero.esPosicionValida(fila, columna)) {
            throw new PosicionInvalidaException();
        }
        return tablero.obtener(fila, columna);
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
        if (nombre == null) {
            throw new IllegalArgumentException();
        }
        return tienda.obtenerCopiasDisponibles(nombre);
    }

    /**
     * Crea una instantánea del estado completo del ejército.
     *
     * @return la instantánea del estado actual.
     */
    public InstantaneaEjercito crearInstantanea() {
        VectorDinamico<InstantaneaEjercito.CampeonEnBanco> campeonesEnBanco =
                new VectorDinamico<>();
        for (int i = 0; i < banco.obtenerCapacidad(); i++) {
            Campeon campeon = banco.obtener(i);
            if (campeon != null) {
                campeonesEnBanco.agregar(new InstantaneaEjercito.CampeonEnBanco(
                        i,
                        campeon.obtenerNombre(),
                        campeon.obtenerEstrellas(),
                        copiarObjetos(campeon)));
            }
        }
        VectorDinamico<InstantaneaEjercito.CampeonEnTablero> campeonesEnTablero =
                new VectorDinamico<>();
        for (int fila = 0; fila < tablero.obtenerFilas(); fila++) {
            for (int columna = 0; columna < tablero.obtenerColumnas(); columna++) {
                Campeon campeon = tablero.obtener(fila, columna);
                if (campeon != null) {
                    campeonesEnTablero.agregar(new InstantaneaEjercito.CampeonEnTablero(
                            fila,
                            columna,
                            campeon.obtenerNombre(),
                            campeon.obtenerEstrellas(),
                            copiarObjetos(campeon)));
                }
            }
        }
        VectorDinamico<Objeto> inventarioCopiado = new VectorDinamico<>();
        for (int i = 0; i < inventario.tamanio(); i++) {
            inventarioCopiado.agregar(inventario.obtener(i));
        }
        VectorDinamico<InstantaneaEjercito.Reserva> reservas = new VectorDinamico<>();
        Catalogo catalogo = tienda.obtenerCatalogo();
        for (int i = 0; i < catalogo.obtenerCantidad(); i++) {
            String nombre = catalogo.obtenerPorIndice(i).obtenerNombre();
            reservas.agregar(new InstantaneaEjercito.Reserva(
                    nombre, tienda.obtenerCopiasDisponibles(nombre)));
        }
        return new InstantaneaEjercito(
                oro, nivel, campeonesEnBanco, campeonesEnTablero, inventarioCopiado, reservas);
    }

    /**
     * Reconstruye un ejército a partir de una instantánea.
     *
     * @param instantanea Estado que se va a restaurar. No puede ser nulo.
     * @param catalogo    Catálogo con el que se resuelven los campeones.
     *                    No puede ser nulo.
     * @param rng         Fuente de aleatoriedad para la tienda reconstruida.
     *                    No puede ser nula.
     * @return el ejército reconstruido.
     * @throws IllegalArgumentException     si algún parámetro es nulo.
     * @throws CampeonNoEncontradoException si la instantánea menciona un campeón que no
     *                                      está en el catálogo.
     */
    public static Ejercito desdeInstantanea(
            InstantaneaEjercito instantanea,
            Catalogo catalogo,
            RNG rng) {
        if (instantanea == null || catalogo == null || rng == null) {
            throw new IllegalArgumentException();
        }
        Tienda tiendaReconstruida = new Tienda(catalogo, rng);
        Banco bancoReconstruido = new Banco(CAPACIDAD_BANCO);
        Tablero tableroReconstruido = new Tablero(FILAS_TABLERO, COLUMNAS_TABLERO);
        Ejercito ejercito = new Ejercito(
                tiendaReconstruida, bancoReconstruido, tableroReconstruido);
        ejercito.restaurar(instantanea, catalogo);
        return ejercito;
    }

    private void restaurar(InstantaneaEjercito instantanea, Catalogo catalogo) {
        this.oro = instantanea.obtenerOro();
        this.nivel = instantanea.obtenerNivel();
        for (int i = 0; i < instantanea.obtenerCampeonesEnBanco().tamanio(); i++) {
            InstantaneaEjercito.CampeonEnBanco guardado =
                    instantanea.obtenerCampeonesEnBanco().obtener(i);
            this.banco.colocar(
                    reconstruirCampeon(guardado, catalogo), guardado.indice());
        }
        for (int i = 0; i < instantanea.obtenerCampeonesEnTablero().tamanio(); i++) {
            InstantaneaEjercito.CampeonEnTablero guardado =
                    instantanea.obtenerCampeonesEnTablero().obtener(i);
            this.tablero.colocar(
                    guardado.fila(),
                    guardado.columna(),
                    reconstruirCampeon(guardado, catalogo));
        }
        for (int i = 0; i < instantanea.obtenerInventario().tamanio(); i++) {
            this.inventario.agregar(instantanea.obtenerInventario().obtener(i));
        }
        for (int i = 0; i < instantanea.obtenerReservas().tamanio(); i++) {
            InstantaneaEjercito.Reserva reserva = instantanea.obtenerReservas().obtener(i);
            this.tienda.setearReserva(reserva.nombre(), reserva.cantidad());
        }
        this.tienda.refrescar();
    }

    private static Campeon reconstruirCampeon(
            InstantaneaEjercito.CampeonEnBanco guardado,
            Catalogo catalogo) {
        return reconstruirCampeon(
                guardado.nombre(),
                guardado.estrellas(),
                guardado.objetos(),
                catalogo);
    }

    private static Campeon reconstruirCampeon(
            InstantaneaEjercito.CampeonEnTablero guardado,
            Catalogo catalogo) {
        return reconstruirCampeon(
                guardado.nombre(),
                guardado.estrellas(),
                guardado.objetos(),
                catalogo);
    }

    private static Campeon reconstruirCampeon(
            String nombre,
            int estrellas,
            VectorDinamico<Objeto> objetos,
            Catalogo catalogo) {
        Campeon campeon = new Campeon(catalogo.obtener(nombre));
        while (campeon.obtenerEstrellas() < estrellas) {
            campeon.subirEstrella();
        }
        for (int i = 0; i < objetos.tamanio(); i++) {
            campeon.equipar(objetos.obtener(i));
        }
        return campeon;
    }

    private static VectorDinamico<Objeto> copiarObjetos(Campeon campeon) {
        VectorDinamico<Objeto> objetos = new VectorDinamico<>();
        for (int i = 0; i < campeon.obtenerCantidadObjetos(); i++) {
            objetos.agregar(campeon.obtenerObjeto(i));
        }
        return objetos;
    }
}
