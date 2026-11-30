package cl.duoc.huertohogar.controller;

import cl.duoc.huertohogar.dto.UsuarioRequest;
import cl.duoc.huertohogar.dto.UsuarioResponse;
import cl.duoc.huertohogar.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuarios", description = "Gestión de usuarios (solo Administrador)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Lista todos los usuarios")
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{run}")
    @Operation(summary = "Detalle de un usuario por RUN")
    public UsuarioResponse obtener(@PathVariable String run) {
        return usuarioService.obtenerPorRun(run);
    }

    @PostMapping
    @Operation(summary = "Crea un usuario de cualquier tipo")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(req));
    }

    @PutMapping("/{run}")
    @Operation(summary = "Actualiza un usuario (password vacío = no se cambia)")
    public UsuarioResponse actualizar(@PathVariable String run, @Valid @RequestBody UsuarioRequest req,
                                      Authentication auth) {
        return usuarioService.actualizar(run, req, auth.getName());
    }

    @DeleteMapping("/{run}")
    @Operation(summary = "Elimina un usuario sin compras (no puede eliminarse a sí mismo)")
    public ResponseEntity<Void> eliminar(@PathVariable String run, Authentication auth) {
        usuarioService.eliminar(run, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
