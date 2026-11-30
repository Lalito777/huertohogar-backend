package cl.duoc.huertohogar.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

/**
 * Genera y verifica los JWT firmados con HMAC-SHA256.
 * - Access token: corta duración, lleva el rol del usuario.
 * - Refresh token: larga duración, solo sirve para pedir un nuevo access token (claim tipo=refresh).
 */
@Service
public class JwtService {

    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final SecretKey clave;
    private final long minutosAccess;
    private final long minutosRefresh;

    public JwtService(@Value("${jwt.secreto}") String secretoBase64,
                      @Value("${jwt.minutos-access:30}") long minutosAccess,
                      @Value("${jwt.minutos-refresh:10080}") long minutosRefresh) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.minutosAccess = minutosAccess;
        this.minutosRefresh = minutosRefresh;
    }

    public String generarAccessToken(String correo, String rol) {
        return generar(correo, Map.of("rol", rol, "tipo", TIPO_ACCESS), minutosAccess);
    }

    public String generarRefreshToken(String correo) {
        return generar(correo, Map.of("tipo", TIPO_REFRESH), minutosRefresh);
    }

    public long getSegundosAccess() {
        return minutosAccess * 60;
    }

    /** Devuelve los claims si la firma y la expiración son válidas; lanza JwtException si no. */
    public Claims validar(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    public boolean esTipo(Claims claims, String tipo) {
        return tipo.equals(claims.get("tipo", String.class));
    }

    /** Valida un refresh token y devuelve el correo del usuario. */
    public String correoDesdeRefresh(String refreshToken) {
        Claims claims = validar(refreshToken);
        if (!esTipo(claims, TIPO_REFRESH)) {
            throw new JwtException("El token enviado no es un refresh token");
        }
        return claims.getSubject();
    }

    private String generar(String sujeto, Map<String, Object> claims, long minutos) {
        Date ahora = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(sujeto)
                .claims(claims)
                .issuer("huertohogar-backend")
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + minutos * 60_000))
                .signWith(clave)
                .compact();
    }
}
