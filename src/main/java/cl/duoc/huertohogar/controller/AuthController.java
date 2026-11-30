package cl.duoc.huertohogar.controller;

import cl.duoc.huertohogar.dto.AuthResponse;
import cl.duoc.huertohogar.dto.LoginRequest;
import cl.duoc.huertohogar.dto.RefreshRequest;
import cl.duoc.huertohogar.dto.UsuarioRequest;
import cl.duoc.huertohogar.dto.UsuarioResponse;
import cl.duoc.huertohogar.model.Usuario;
import cl.duoc.huertohogar.security.JwtService;
import cl.duoc.huertohogar.service.UsuarioService;
import io.jsonwebtoken.JwtException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import cl.duoc.huertohogar.exception.TokenInvalidoException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login, registro y renovación de tokens JWT")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, UsuarioService usuarioService,
                          JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y entrega access token + refresh token")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        // Verifica correo y contraseña (BCrypt). Si falla lanza BadCredentialsException -> 401
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.correo().trim(), req.password()));
        return emitirTokens(usuarioService.buscarPorCorreo(req.correo().trim()));
    }

    @PostMapping("/registro")
    @Operation(summary = "Registro público de clientes desde la tienda")
    public ResponseEntity<UsuarioResponse> registro(@Valid @RequestBody UsuarioRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrarCliente(req));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva el access token usando el refresh token")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest req) {
        try {
            String correo = jwtService.correoDesdeRefresh(req.refreshToken());
            return emitirTokens(usuarioService.buscarPorCorreo(correo));
        } catch (JwtException | IllegalArgumentException e) {
            throw new TokenInvalidoException("La sesión expiró o el token no es válido. Inicia sesión nuevamente.");
        }
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Datos del usuario autenticado (valida el token al recargar la página)")
    public UsuarioResponse me(Authentication auth) {
        return UsuarioResponse.desde(usuarioService.buscarPorCorreo(auth.getName()));
    }

    private AuthResponse emitirTokens(Usuario u) {
        String access = jwtService.generarAccessToken(u.getCorreo(), u.getRol().name());
        String refresh = jwtService.generarRefreshToken(u.getCorreo());
        return new AuthResponse(access, refresh, "Bearer", jwtService.getSegundosAccess(), UsuarioResponse.desde(u));
    }
}
