package org.ayed.tft.tienda;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tda.vector.VectorEstatico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.campeon.Campeon;

/**
 * Tienda de campeones.
 * <p>
 * Ofrece una cantidad fija de campeones tomados de una reserva compartida de
 * copias. Una copia sale de la reserva únicamente cuando se compra, y vuelve a
 * ella cuando el jugador vende el campeón: la cantidad total de copias de cada
 * campeón se conserva a lo largo de toda la partida.
 * <p>
 * Un mismo campeón puede aparecer en más de una oferta del mismo refresco.
 */



public class Tienda {

    private VectorDinamico<Campeon> pool;
    private RNG rng;
    private VectorEstatico<Campeon> ofertas;
    final int TAMANIO_OFERTA = 5;
    private Catalogo catalogo;

    /**
     * Constructor de Tienda.
     * <p>
     * La reserva arranca con tantas copias de cada campeón del catálogo como
     * indique su rareza, y la tienda queda refrescada.
     *
     * @param catalogo Catálogo del que salen los campeones ofrecidos.
     *                 No puede ser nulo.
     * @param rng      Fuente de aleatoriedad con la que se sortean las ofertas.
     *                 No puede ser nula.
     * @throws IllegalArgumentException si el catálogo o la fuente de aleatoriedad son nulos.
     */

    public Tienda(Catalogo catalogo, RNG rng) {

        if (catalogo == null || rng == null) {
            throw new IllegalArgumentException();
        }

        this.pool = new VectorDinamico<>();
        this.rng = rng;
        this.ofertas = new VectorEstatico<Campeon>(TAMANIO_OFERTA);
        this.catalogo = catalogo;

        //esto es para crear una lista de rarezas y poder iterarla
        Rareza[] listaRarezas = Rareza.values(); //se hace así por Rareza ser un enum

        //itero cada rareza
        for (int i=0; i < listaRarezas.length; i++) {
            Rareza rarezaActual = listaRarezas[i];
            int cantCampeones = catalogo.obtenerCantidad(rarezaActual);

            //itero cada campeón dentro de cada rareza
            for (int j=0; j < cantCampeones; j++) {
                Campeon campeonAInsertar = catalogo.obtener(rarezaActual, j);

                //agrego el campeon la cantidad de veces que diga la rareza
                for (int k=0; k < rarezaActual.obtenerCopiasIniciales(); k++) {
                    //uso el metodo de copia para usar un nuevo espacio de memoria
                    pool.agregar(new Campeon(campeonAInsertar));
                }
            }
        }

        this.refrescar();
    }

    public Catalogo obtenerCatalogo() {
        return catalogo;
    }


    /**
     * Sortea una rareza entre las que todavía tienen copias disponibles en la tienda
     *
     * @return
     */
    //el uso es para el mét odo refrescar

    public Rareza sortearRareza() {

        Rareza rarezaGanadora = null;

        VectorDinamico<Rareza> rarezasValidas = new VectorDinamico<>();
        for (int i = 0; i < Rareza.values().length; i++) {
            Rareza rarezaActual = Rareza.values()[i];

            boolean rarezaTieneStock = false;
            int j = 0;
            while (j < pool.tamanio() && !rarezaTieneStock) {
                if (rarezaActual == pool.obtener(j).obtenerRareza()) {
                    rarezasValidas.agregar(pool.obtener(j).obtenerRareza());
                    rarezaTieneStock = true;
                }
                j++;
            }
        }
        if (rarezasValidas.tamanio() > 0) {
            int indiceGanador = rng.entero(0, rarezasValidas.tamanio());
            rarezaGanadora = rarezasValidas.obtener(indiceGanador);
        }
        return rarezaGanadora;
    }

    /**
     * Sortea un campeon de entre los campeones del pool de una cierta rareza que aún tienen copias
     */

    public Campeon sortearCampeon(Rareza rareza) {
        Campeon campeonGanador = null;

        if (rareza != null) {
            VectorDinamico<Campeon> campeonesValidos = new VectorDinamico<>();

            for (int i = 0; i < pool.tamanio(); i++) {
                Campeon campeonActual = pool.obtener(i);

                if (campeonActual.obtenerRareza() == rareza) {
                    boolean yaEstaGuardado = false;

                    int j = 0;
                    while (j < campeonesValidos.tamanio() && !yaEstaGuardado) {
                        if (campeonesValidos.obtener(j).obtenerNombre().equals(campeonActual.obtenerNombre())) {
                            yaEstaGuardado = true;
                        }
                        j++;
                    }
                    if (!yaEstaGuardado) {
                        campeonesValidos.agregar(campeonActual);
                    }
                }
            }
            if (campeonesValidos.tamanio() > 0) {
                int indiceGanador = rng.entero(0, campeonesValidos.tamanio());
                campeonGanador = campeonesValidos.obtener(indiceGanador);
            }
        }
        return campeonGanador;
    }

    /**
     * Vuelve a sortear los campeones que la tienda ofrece.
     * <p>
     * Cada oferta se resuelve sorteando primero una rareza entre las que todavía
     * tienen copias disponibles, y después un campeón entre los de esa rareza que
     * tienen copias. Una oferta queda vacía solamente si ningún campeón del
     * catálogo tiene copias disponibles.
     */

    public void refrescar() {
        for (int i = 0; i < TAMANIO_OFERTA; i++) {
            Rareza rarezaSorteada = sortearRareza();
            Campeon campeonSorteado = sortearCampeon(rarezaSorteada);
            ofertas.asignar(i, campeonSorteado);
        }
    }

    /**
     * Obtiene la cantidad de campeones que la tienda ofrece a la vez.
     *
     * @return la cantidad de ofertas.
     */
    public int obtenerCantidadOfertas() {
        return TAMANIO_OFERTA;
    }

    /**
     * Obtiene el campeón que la tienda ofrece en la oferta indicada, sin comprarlo.
     *
     * @param indice Oferta a consultar.
     *               Debe estar entre 0 y obtenerCantidadOfertas() - 1.
     * @return el campeón ofrecido, o null si la oferta está vacía.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     */
    public Campeon obtenerOferta(int indice) {
        if (indice < 0 || indice > obtenerCantidadOfertas()-1) {
            throw new PosicionInvalidaException();
        }

        return ofertas.obtener(indice);
    }

    /**
     * Compra el campeón ofrecido en la oferta indicada.
     * <p>
     * Descuenta una copia de la reserva y deja la oferta vacía. No verifica el oro
     * del jugador ni el espacio disponible: eso es responsabilidad de quien compra.
     *
     * @param indice Oferta a comprar.
     *               Debe estar entre 0 y obtenerCantidadOfertas() - 1 y no estar vacía.
     * @return el campeón comprado.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     * @throws OfertaVaciaException      si la oferta está vacía.
     */
    public Campeon comprar(int indice) {

        if (indice < 0 || indice > obtenerCantidadOfertas()-1) {
            throw new PosicionInvalidaException();
        }
        if (ofertas.obtener(indice) == null) {
            throw new OfertaVaciaException();
        }
        Campeon campeonParaComparar = ofertas.obtener(indice);
        Campeon campeonComprado = null;

        int i =0;
        boolean encontrado = false;
        while (i < pool.tamanio() && !encontrado) {
            //comparo con el campeon creado para eso, para pasar los tests
            if (campeonParaComparar.obtenerNombre().equals(pool.obtener(i).obtenerNombre())) {
                campeonComprado = pool.obtener(i);
                pool.eliminar(i);
                encontrado = true;
            }
            i++;
        }

        ofertas.limpiar(indice);

        return campeonComprado;
    }

    /**
     * Método administrativo para ajustar el stock al cargar una partida.
     */
    public void setearReserva(String nombre, int cantidadDeseada) {
        if (cantidadDeseada < 0) {
            throw new IllegalArgumentException();
        }
        int actuales = obtenerCopiasDisponibles(nombre);
        if (actuales > cantidadDeseada) {
            int aEliminar = actuales - cantidadDeseada;
            for (int j = 0; j < aEliminar; j++) {
                for (int i = 0; i < pool.tamanio(); i++) {
                    if (pool.obtener(i).obtenerNombre().equals(nombre)) {
                        pool.eliminar(i);
                        break;
                    }
                }
            }
        } else if (actuales < cantidadDeseada) {
            Campeon base = catalogo.obtener(nombre);
            for (int i = actuales; i < cantidadDeseada; i++) {
                pool.agregar(new Campeon(base));
            }
        }
    }

    /**
     * Devuelve a la reserva las copias que representa un campeón.
     * <p>
     * Un campeón de una estrella devuelve una copia, uno de dos estrellas devuelve
     * tres, y uno de tres estrellas devuelve nueve.
     *
     * @param campeon Campeón a devolver.
     *                No puede ser nulo y debe pertenecer al catálogo.
     * @throws IllegalArgumentException     si el campeón es nulo.
     * @throws CampeonNoEncontradoException si el campeón no pertenece al catálogo.
     */
    public void devolver(Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException();
        }

        Campeon campeonParaCopiar = catalogo.obtener(campeon.obtenerNombre());
        //si no está el campeón, catalogo va a tirar el error

        int multiplicadorEstrella = 1;
        if (campeon.obtenerEstrellas() == 3) {
            multiplicadorEstrella = 9;
        } else if (campeon.obtenerEstrellas() == 2) {
            multiplicadorEstrella = 3;
        }

        for (int j=0; j < multiplicadorEstrella; j++) {
            pool.agregar(new Campeon(campeonParaCopiar));
        }
    }

    /**
     * Obtiene cuántas copias de un campeón quedan en la reserva.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return la cantidad de copias disponibles.
     * @throws IllegalArgumentException     si el nombre es nulo.
     * @throws CampeonNoEncontradoException si no hay un campeón con ese nombre en el catálogo.
     */
    public int obtenerCopiasDisponibles(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException();
        }
        catalogo.obtener(nombre); //si no está en el catálogo, este méto do se encarga de tirar
        //la excepcion

        int copiasRestantes = 0;
        for (int i=0; i < pool.tamanio(); i++) {
            if (nombre.equals(pool.obtener(i).obtenerNombre())) {
                copiasRestantes++;
            }
        }
        return copiasRestantes;
    }
}
