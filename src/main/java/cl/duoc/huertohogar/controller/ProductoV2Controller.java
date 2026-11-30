package cl.duoc.huertohogar.controller;

import cl.duoc.huertohogar.dto.ProductoResponse;
import cl.duoc.huertohogar.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Versión 2 de la API de productos: agrega paginación y orden sin romper a los clientes de v1. */
@RestController
@RequestMapping("/api/v2/productos")
@Tag(name = "Productos v2", description = "Listado paginado de productos")
public class ProductoV2Controller {

    private final ProductoService productoService;

    public ProductoV2Controller(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Lista paginada (público): ?pagina=0&tamano=6&orden=nombre&categoria=")
    public Page<ProductoResponse> listar(@RequestParam(defaultValue = "0") int pagina,
                                         @RequestParam(defaultValue = "6") int tamano,
                                         @RequestParam(defaultValue = "nombre") String orden,
                                         @RequestParam(required = false) String categoria) {
        String campo = switch (orden) {
            case "precio", "stock", "id" -> orden;
            default -> "nombre";
        };
        int tamanoSeguro = Math.max(1, Math.min(tamano, 50));
        return productoService.listarPaginado(categoria,
                PageRequest.of(Math.max(0, pagina), tamanoSeguro, Sort.by(campo)));
    }
}
