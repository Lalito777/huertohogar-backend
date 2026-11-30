package cl.duoc.huertohogar.controller;

import cl.duoc.huertohogar.dto.BoletaRequest;
import cl.duoc.huertohogar.dto.BoletaResponse;
import cl.duoc.huertohogar.dto.EstadoBoletaRequest;
import cl.duoc.huertohogar.service.BoletaService;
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
@RequestMapping("/api/v1/boletas")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Boletas (órdenes)", description = "Compras de la tienda y su detalle")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @PostMapping
    @Operation(summary = "Confirma el carrito y genera la boleta (usuario autenticado)")
    public ResponseEntity<BoletaResponse> crear(@Valid @RequestBody BoletaRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaService.crear(req, auth.getName()));
    }

    @GetMapping("/mis-boletas")
    @Operation(summary = "Boletas del usuario autenticado")
    public List<BoletaResponse> misBoletas(Authentication auth) {
        return boletaService.listarDeCliente(auth.getName());
    }

    @GetMapping("/mis-boletas/{id}")
    @Operation(summary = "Detalle de una boleta propia")
    public BoletaResponse miBoleta(@PathVariable Long id, Authentication auth) {
        return boletaService.obtenerDeCliente(id, auth.getName());
    }

    @GetMapping
    @Operation(summary = "Lista todas las órdenes (Administrador y Vendedor)")
    public List<BoletaResponse> listar() {
        return boletaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una orden (Administrador y Vendedor)")
    public BoletaResponse obtener(@PathVariable Long id) {
        return boletaService.obtener(id);
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Cambia el estado: PAGADA, DESPACHADA, ENTREGADA o ANULADA (Administrador)")
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoBoletaRequest req) {
        return boletaService.cambiarEstado(id, req.estado());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una orden y devuelve el stock (Administrador)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boletaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
