package org.ayed.tft.ejercito;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.ObjetosLlenosException;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.objeto.ObjetoFusionado;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.CampeonNoEncontradoException;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.OfertaVaciaException;
import org.ayed.tft.tienda.Tienda;

//estos son para el guardado
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

//esto es para recuperar el guardado
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileNotFoundException;
import java.io.IOException;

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

    private static String serializarComponente(Componente componente) {
        return componente.obtenerNombre() + "," + componente.obtenerEstadistica().name()
                + "," + componente.obtenerBonificacionBase();
    }

    private static String serializarObjeto(Objeto objeto) {
        String serializacion;
        if (objeto instanceof Componente) {
            serializacion = "C," + serializarComponente((Componente) objeto);
        } else if (objeto instanceof ObjetoFusionado) {
            ObjetoFusionado fusionado = (ObjetoFusionado) objeto;
            serializacion = "F," + fusionado.obtenerNombre() + ","
                    + serializarComponente(fusionado.obtenerComponente1()) + ","
                    + serializarComponente(fusionado.obtenerComponente2());
        } else {
            throw new IllegalArgumentException("Tipo de objeto no soportado para guardar.");
        }
        return serializacion;
    }

    private static Objeto deserializarObjeto(String serializacion) {
        String[] datos = serializacion.split(",", -1);
        Objeto objeto;

        if (datos.length == 4 && "C".equals(datos[0])) {
            objeto = new Componente(datos[1], Estadistica.valueOf(datos[2]), Integer.parseInt(datos[3]));
        } else if (datos.length == 8 && "F".equals(datos[0])) {
            Componente componente1 = new Componente(
                    datos[2], Estadistica.valueOf(datos[3]), Integer.parseInt(datos[4]));
            Componente componente2 = new Componente(
                    datos[5], Estadistica.valueOf(datos[6]), Integer.parseInt(datos[7]));
            objeto = new ObjetoFusionado(datos[1], componente1, componente2);
        } else if (datos.length == 3) {
            objeto = new Componente(datos[0], Estadistica.valueOf(datos[1]), Integer.parseInt(datos[2]));
        } else {
            throw new IllegalArgumentException("Formato de objeto guardado no válido.");
        }

        return objeto;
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
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException();
        }

        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta))) {
            escritor.println("ORO;" + oro);
            escritor.println("NIVEL;" + nivel);

            for (int i = 0; i < banco.obtenerCapacidad(); i++) {
                Campeon enBanco = banco.obtener(i);
                if (enBanco != null) {
                    String linea = "BANCO;" + i + ";" + enBanco.obtenerNombre() + ";" + enBanco.obtenerEstrellas();
                    for (int j = 0; j < enBanco.obtenerCantidadObjetos(); j++) {
                        linea += ";" + serializarObjeto(enBanco.obtenerObjeto(j));
                    }
                    escritor.println(linea);
                }
            }

            for (int f = 0; f < tablero.obtenerFilas(); f++) {
                for (int c = 0; c < tablero.obtenerColumnas(); c++) {
                    Campeon enTablero = tablero.obtener(f, c);
                    if (enTablero != null) {
                        String linea = "TABLERO;" + f + ";" + c + ";" + enTablero.obtenerNombre() + ";" + enTablero.obtenerEstrellas();
                        for (int j = 0; j < enTablero.obtenerCantidadObjetos(); j++) {
                            linea += ";" + serializarObjeto(enTablero.obtenerObjeto(j));
                        }
                        escritor.println(linea);
                    }
                }
            }

            for (int i = 0; i < inventario.tamanio(); i++) {
                escritor.println("INVENTARIO;" + serializarObjeto(inventario.obtener(i)));
            }

            for (int i = 0; i < tienda.obtenerCatalogo().obtenerCantidad(); i++) {
                String nombre = tienda.obtenerCatalogo().obtenerPorIndice(i).obtenerNombre();
                escritor.println("RESERVA;" + nombre + ";" + tienda.obtenerCopiasDisponibles(nombre));
            }

        } catch (IOException e) {
            throw new ArchivoNoGuardadoException(
                    "Error al guardar el archivo: " + e.getMessage(), e);
        }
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
        if (ruta == null || ruta.isEmpty() || catalogo == null || rng == null) {
            throw new IllegalArgumentException();
        }

        // Instanciamos el ejército con sus dependencias reales
        Tienda tiendaReconstruida = new Tienda(catalogo, rng);
        Banco bancoReconstruido = new Banco(9);
        Tablero tableroReconstruido = new Tablero(8,8);
        Ejercito ejercitoReconstruido = new Ejercito(tiendaReconstruida, bancoReconstruido, tableroReconstruido);

        try (BufferedReader lector = new BufferedReader(new FileReader(ruta))) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                procesarLineaGuardado(linea, ejercitoReconstruido, catalogo);
            }

        } catch (FileNotFoundException e) {
            throw new ArchivoNoExistenteException();
        } catch (IOException e) {
            throw new ArchivoNoExistenteException();
        }

        ejercitoReconstruido.tienda.refrescar();
        return ejercitoReconstruido;
    }

    private static void procesarLineaGuardado(
            String linea,
            Ejercito ejercito,
            Catalogo catalogo) {
        String[] partes = linea.split(";");
        switch (partes[0]) {
            case "ORO" -> ejercito.oro = Integer.parseInt(partes[1]);
            case "NIVEL" -> ejercito.nivel = Integer.parseInt(partes[1]);
            case "BANCO" -> cargarCampeonEnBanco(partes, ejercito, catalogo);
            case "TABLERO" -> cargarCampeonEnTablero(partes, ejercito, catalogo);
            case "INVENTARIO" ->
                ejercito.inventario.agregar(deserializarObjeto(partes[1]));
            case "RESERVA" -> ejercito.tienda.setearReserva(
                    partes[1], Integer.parseInt(partes[2]));
        }
    }

    private static void cargarCampeonEnBanco(
            String[] partes,
            Ejercito ejercito,
            Catalogo catalogo) {
        int indice = Integer.parseInt(partes[1]);
        Campeon campeon = reconstruirCampeon(
                partes[2], Integer.parseInt(partes[3]), partes, 4, catalogo);
        ejercito.banco.colocar(campeon, indice);
    }

    private static void cargarCampeonEnTablero(
            String[] partes,
            Ejercito ejercito,
            Catalogo catalogo) {
        int fila = Integer.parseInt(partes[1]);
        int columna = Integer.parseInt(partes[2]);
        Campeon campeon = reconstruirCampeon(
                partes[3], Integer.parseInt(partes[4]), partes, 5, catalogo);
        ejercito.tablero.colocar(fila, columna, campeon);
    }

    private static Campeon reconstruirCampeon(
            String nombre,
            int estrellas,
            String[] partes,
            int indicePrimerObjeto,
            Catalogo catalogo) {
        Campeon campeon = new Campeon(catalogo.obtener(nombre));
        while (campeon.obtenerEstrellas() < estrellas) {
            campeon.subirEstrella();
        }
        for (int i = indicePrimerObjeto; i < partes.length; i++) {
            campeon.equipar(deserializarObjeto(partes[i]));
        }
        return campeon;
    }
}
