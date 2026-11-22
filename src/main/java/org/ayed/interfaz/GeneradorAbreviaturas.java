package org.ayed.interfaz;

import java.util.Locale;
import org.ayed.tda.vector.VectorDinamico;

final class GeneradorAbreviaturas {
    private static final int ANCHO_ABREVIATURA = 4;

    private final VectorDinamico<String> abreviaturas;

    GeneradorAbreviaturas() {
        this.abreviaturas = new VectorDinamico<>();
    }

    void reiniciar() {
        while (this.abreviaturas.tamanio() > 0) {
            this.abreviaturas.eliminar();
        }
    }

    String generar(String nombre) {
        String abreviatura = generar(nombre, null);
        return abreviatura;
    }

    String generar(String nombre, String abreviaturaConfigurada) {
        String base = abreviaturaConfigurada == null
                ? generarBase(nombre)
                : abreviaturaConfigurada;
        String abreviatura = base;
        int numero = 1;
        while (existe(abreviatura)) {
            String sufijo = String.format(Locale.ROOT, "%02d", numero);
            int longitudPrefijo = ANCHO_ABREVIATURA - sufijo.length();
            String prefijo = base.substring(0, Math.min(longitudPrefijo, base.length()));
            abreviatura = prefijo + sufijo;
            numero++;
        }
        this.abreviaturas.agregar(abreviatura);
        return abreviatura;
    }

    String generarBase(String nombre) {
        String[] palabras = nombre.split("(?=[A-Z])");
        StringBuilder base = new StringBuilder();
        int caracteresIniciales = Math.min(2, palabras[0].length());
        base.append(palabras[0], 0, caracteresIniciales);
        for (int i = 1; i < palabras.length && base.length() < ANCHO_ABREVIATURA; i++) {
            base.append(palabras[i].charAt(0));
        }
        for (int i = palabras.length - 1; i >= 0 && base.length() < ANCHO_ABREVIATURA; i--) {
            int inicio = i == 0 ? caracteresIniciales : 1;
            for (int j = inicio; j < palabras[i].length() && base.length() < ANCHO_ABREVIATURA;
                    j++) {
                base.append(palabras[i].charAt(j));
            }
        }
        return String.format(Locale.ROOT, "%-4s", base.toString().toUpperCase(Locale.ROOT));
    }

    private boolean existe(String abreviatura) {
        boolean existe = false;
        for (int i = 0; i < this.abreviaturas.tamanio(); i++) {
            if (this.abreviaturas.obtener(i).equals(abreviatura)) {
                existe = true;
            }
        }
        return existe;
    }
}
