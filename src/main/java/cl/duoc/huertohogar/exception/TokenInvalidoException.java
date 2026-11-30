package cl.duoc.huertohogar.exception;

/** El token enviado para renovar la sesión no es un refresh token válido o ya expiró. Se traduce a HTTP 401. */
public class TokenInvalidoException extends RuntimeException {
    public TokenInvalidoException(String mensaje) {
        super(mensaje);
    }
}
