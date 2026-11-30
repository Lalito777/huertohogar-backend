package cl.duoc.huertohogar.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRETO = Base64.getEncoder().encodeToString(new byte[64]);
    private final JwtService jwt = new JwtService(SECRETO, 30, 60);

    @Test
    void accessTokenLlevaCorreoYRol() {
        Claims c = jwt.validar(jwt.generarAccessToken("admin@duoc.cl", "ADMINISTRADOR"));
        assertEquals("admin@duoc.cl", c.getSubject());
        assertEquals("ADMINISTRADOR", c.get("rol", String.class));
        assertTrue(jwt.esTipo(c, JwtService.TIPO_ACCESS));
    }

    @Test
    void refreshTokenDevuelveCorreo() {
        assertEquals("cliente@gmail.com", jwt.correoDesdeRefresh(jwt.generarRefreshToken("cliente@gmail.com")));
    }

    @Test
    void accessTokenNoSirveComoRefresh() {
        String access = jwt.generarAccessToken("admin@duoc.cl", "ADMINISTRADOR");
        assertThrows(JwtException.class, () -> jwt.correoDesdeRefresh(access));
    }

    @Test
    void tokenAlteradoEsRechazado() {
        String token = jwt.generarAccessToken("admin@duoc.cl", "ADMINISTRADOR");
        String alterado = token.substring(0, token.length() - 3) + "abc";
        assertThrows(JwtException.class, () -> jwt.validar(alterado));
    }

    @Test
    void tokenFirmadoConOtraClaveEsRechazado() {
        byte[] otra = new byte[64];
        otra[0] = 1;
        JwtService otroServicio = new JwtService(Base64.getEncoder().encodeToString(otra), 30, 60);
        String token = otroServicio.generarAccessToken("admin@duoc.cl", "ADMINISTRADOR");
        assertThrows(JwtException.class, () -> jwt.validar(token));
    }

    @Test
    void tokenExpiradoEsRechazado() {
        JwtService expirado = new JwtService(SECRETO, -1, -1);
        String token = expirado.generarAccessToken("admin@duoc.cl", "ADMINISTRADOR");
        assertThrows(JwtException.class, () -> jwt.validar(token));
    }
}
