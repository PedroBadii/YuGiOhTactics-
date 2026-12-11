package org.ayed.persistencia;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.ejercito.InstantaneaEjercito;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.objeto.ObjetoFusionado;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tienda.Catalogo;

/**
 * Guarda y recupera ejércitos desde archivos de texto.
 * <p>
 * El formato de archivo es responsabilidad exclusiva de esta clase: el dominio
 * solamente expone y recibe instantáneas de su estado.
 */
public final class PersistenciaEjercito {
    private PersistenciaEjercito() {
    }

    /**
     * Guarda el estado completo de un ejército en un archivo.
     *
     * @param ejercito Ejército que se va a guardar. No puede ser nulo.
     * @param ruta     Ruta del archivo a escribir. No puede ser nula ni vacía.
     * @throws IllegalArgumentException   si algún parámetro es nulo o la ruta es vacía.
     * @throws ArchivoNoGuardadoException si no se puede escribir el archivo.
     */
    public static void guardar(Ejercito ejercito, String ruta) {
        if (ejercito == null || ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException();
        }
        InstantaneaEjercito instantanea = ejercito.crearInstantanea();
        try (PrintWriter escritor = new PrintWriter(new FileWriter(ruta))) {
            escribir(escritor, instantanea);
        } catch (IOException e) {
            throw new ArchivoNoGuardadoException(
                    "Error al guardar el archivo: " + e.getMessage(), e);
        }
    }

    /**
     * Reconstruye un ejército a partir de un archivo guardado.
     *
     * @param ruta     Ruta del archivo a leer.
     *                 No puede ser nula ni vacía y debe existir.
     * @param catalogo Catálogo con el que se resuelven los campeones guardados.
     *                 No puede ser nulo.
     * @param rng      Fuente de aleatoriedad para la tienda reconstruida.
     *                 No puede ser nula.
     * @return el ejército reconstruido.
     * @throws IllegalArgumentException si algún parámetro es nulo o la ruta es vacía.
     * @throws ArchivoNoExistenteException si el archivo no existe o no puede leerse.
     */
    public static Ejercito cargar(String ruta, Catalogo catalogo, RNG rng) {
        if (ruta == null || ruta.isEmpty() || catalogo == null || rng == null) {
            throw new IllegalArgumentException();
        }
        InstantaneaEjercito instantanea = leer(ruta);
        return Ejercito.desdeInstantanea(instantanea, catalogo, rng);
    }

    private static void escribir(PrintWriter escritor, InstantaneaEjercito instantanea) {
        escritor.println("ORO;" + instantanea.obtenerOro());
        escritor.println("NIVEL;" + instantanea.obtenerNivel());

        VectorDinamico<InstantaneaEjercito.CampeonEnBanco> campeonesEnBanco =
                instantanea.obtenerCampeonesEnBanco();
        for (int i = 0; i < campeonesEnBanco.tamanio(); i++) {
            InstantaneaEjercito.CampeonEnBanco guardado = campeonesEnBanco.obtener(i);
            String linea = "BANCO;" + guardado.indice() + ";" + guardado.nombre()
                    + ";" + guardado.estrellas();
            escritor.println(linea + serializarObjetos(guardado.objetos()));
        }

        VectorDinamico<InstantaneaEjercito.CampeonEnTablero> campeonesEnTablero =
                instantanea.obtenerCampeonesEnTablero();
        for (int i = 0; i < campeonesEnTablero.tamanio(); i++) {
            InstantaneaEjercito.CampeonEnTablero guardado = campeonesEnTablero.obtener(i);
            String linea = "TABLERO;" + guardado.fila() + ";" + guardado.columna()
                    + ";" + guardado.nombre() + ";" + guardado.estrellas();
            escritor.println(linea + serializarObjetos(guardado.objetos()));
        }

        VectorDinamico<Objeto> inventario = instantanea.obtenerInventario();
        for (int i = 0; i < inventario.tamanio(); i++) {
            escritor.println("INVENTARIO;" + serializarObjeto(inventario.obtener(i)));
        }

        VectorDinamico<InstantaneaEjercito.Reserva> reservas = instantanea.obtenerReservas();
        for (int i = 0; i < reservas.tamanio(); i++) {
            InstantaneaEjercito.Reserva reserva = reservas.obtener(i);
            escritor.println("RESERVA;" + reserva.nombre() + ";" + reserva.cantidad());
        }
    }

    private static InstantaneaEjercito leer(String ruta) {
        int oro = 0;
        int nivel = 1;
        VectorDinamico<InstantaneaEjercito.CampeonEnBanco> campeonesEnBanco =
                new VectorDinamico<>();
        VectorDinamico<InstantaneaEjercito.CampeonEnTablero> campeonesEnTablero =
                new VectorDinamico<>();
        VectorDinamico<Objeto> inventario = new VectorDinamico<>();
        VectorDinamico<InstantaneaEjercito.Reserva> reservas = new VectorDinamico<>();

        try (BufferedReader lector = new BufferedReader(new FileReader(ruta))) {
            String linea = lector.readLine();
            while (linea != null) {
                String[] partes = linea.split(";");
                switch (partes[0]) {
                    case "ORO" -> oro = Integer.parseInt(partes[1]);
                    case "NIVEL" -> nivel = Integer.parseInt(partes[1]);
                    case "BANCO" ->
                        campeonesEnBanco.agregar(leerCampeonEnBanco(partes));
                    case "TABLERO" ->
                        campeonesEnTablero.agregar(leerCampeonEnTablero(partes));
                    case "INVENTARIO" ->
                        inventario.agregar(deserializarObjeto(partes[1]));
                    case "RESERVA" -> reservas.agregar(new InstantaneaEjercito.Reserva(
                            partes[1], Integer.parseInt(partes[2])));
                    default -> {
                    }
                }
                linea = lector.readLine();
            }
        } catch (FileNotFoundException e) {
            throw new ArchivoNoExistenteException();
        } catch (IOException e) {
            throw new ArchivoNoExistenteException();
        }

        return new InstantaneaEjercito(
                oro, nivel, campeonesEnBanco, campeonesEnTablero, inventario, reservas);
    }

    private static InstantaneaEjercito.CampeonEnBanco leerCampeonEnBanco(
            String[] partes) {
        int indice = Integer.parseInt(partes[1]);
        String nombre = partes[2];
        int estrellas = Integer.parseInt(partes[3]);
        VectorDinamico<Objeto> objetos = leerObjetos(partes, 4);
        return new InstantaneaEjercito.CampeonEnBanco(indice, nombre, estrellas, objetos);
    }

    private static InstantaneaEjercito.CampeonEnTablero leerCampeonEnTablero(
            String[] partes) {
        int fila = Integer.parseInt(partes[1]);
        int columna = Integer.parseInt(partes[2]);
        String nombre = partes[3];
        int estrellas = Integer.parseInt(partes[4]);
        VectorDinamico<Objeto> objetos = leerObjetos(partes, 5);
        return new InstantaneaEjercito.CampeonEnTablero(
                fila, columna, nombre, estrellas, objetos);
    }

    private static VectorDinamico<Objeto> leerObjetos(String[] partes, int desde) {
        VectorDinamico<Objeto> objetos = new VectorDinamico<>();
        for (int i = desde; i < partes.length; i++) {
            objetos.agregar(deserializarObjeto(partes[i]));
        }
        return objetos;
    }

    private static String serializarObjetos(VectorDinamico<Objeto> objetos) {
        String linea = "";
        for (int i = 0; i < objetos.tamanio(); i++) {
            linea += ";" + serializarObjeto(objetos.obtener(i));
        }
        return linea;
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
            objeto = new Componente(
                    datos[1], Estadistica.valueOf(datos[2]), Integer.parseInt(datos[3]));
        } else if (datos.length == 8 && "F".equals(datos[0])) {
            Componente componente1 = new Componente(
                    datos[2], Estadistica.valueOf(datos[3]), Integer.parseInt(datos[4]));
            Componente componente2 = new Componente(
                    datos[5], Estadistica.valueOf(datos[6]), Integer.parseInt(datos[7]));
            objeto = new ObjetoFusionado(datos[1], componente1, componente2);
        } else if (datos.length == 3) {
            objeto = new Componente(
                    datos[0], Estadistica.valueOf(datos[1]), Integer.parseInt(datos[2]));
        } else {
            throw new IllegalArgumentException("Formato de objeto guardado no válido.");
        }

        return objeto;
    }
}
