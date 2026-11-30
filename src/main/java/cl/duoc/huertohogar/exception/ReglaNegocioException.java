package cl.duoc.huertohogar.exception;

/** Error de validación o regla de negocio. Se traduce a HTTP 400 (o 409 si es duplicado). */
public class ReglaNegocioException extends RuntimeException {
    private final boolean conflicto;

    public ReglaNegocioException(String mensaje) {
        this(mensaje, false);
    }

    public ReglaNegocioException(String mensaje, boolean conflicto) {
        super(mensaje);
        this.conflicto = conflicto;
    }

    public boolean isConflicto() {
        return conflicto;
    }
}
