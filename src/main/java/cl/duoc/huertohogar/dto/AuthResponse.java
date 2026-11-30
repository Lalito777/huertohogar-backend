package cl.duoc.huertohogar.dto;

/**
 * Respuesta del login/refresh.
 * accessToken: JWT de corta duración que se envía en "Authorization: Bearer ...".
 * refreshToken: JWT de larga duración que solo sirve para pedir un nuevo accessToken.
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tipoToken,
        long expiraEnSegundos,
        UsuarioResponse usuario) {
}
