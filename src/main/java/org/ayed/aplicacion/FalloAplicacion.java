package org.ayed.aplicacion;

/**
 * Error esperado de un caso de uso, independiente de las excepciones internas.
 */
public final class FalloAplicacion extends RuntimeException {
    private final CodigoErrorAplicacion codigo;

    public FalloAplicacion(CodigoErrorAplicacion codigo, Throwable causa) {
        super(causa);
        if (codigo == null || causa == null) {
            throw new IllegalArgumentException();
        }
        this.codigo = codigo;
    }

    public CodigoErrorAplicacion obtenerCodigo() {
        return this.codigo;
    }
}
