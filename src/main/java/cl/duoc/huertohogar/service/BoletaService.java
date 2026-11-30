package cl.duoc.huertohogar.service;

import cl.duoc.huertohogar.dto.BoletaRequest;
import cl.duoc.huertohogar.dto.BoletaResponse;
import cl.duoc.huertohogar.exception.RecursoNoEncontradoException;
import cl.duoc.huertohogar.exception.ReglaNegocioException;
import cl.duoc.huertohogar.model.Boleta;
import cl.duoc.huertohogar.model.DetalleBoleta;
import cl.duoc.huertohogar.model.Producto;
import cl.duoc.huertohogar.model.Usuario;
import cl.duoc.huertohogar.repository.BoletaRepository;
import cl.duoc.huertohogar.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BoletaService {

    public static final Set<String> ESTADOS = Set.of("PAGADA", "DESPACHADA", "ENTREGADA", "ANULADA");

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;

    public BoletaService(BoletaRepository boletaRepository, ProductoRepository productoRepository,
                         ProductoService productoService, UsuarioService usuarioService) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.productoService = productoService;
        this.usuarioService = usuarioService;
    }

    /**
     * Lógica principal de compra:
     * 1) agrupa ítems repetidos, 2) valida que cada producto exista, tenga precio y stock suficiente,
     * 3) congela el precio en el detalle, 4) descuenta stock y 5) calcula el total en el servidor.
     * Todo ocurre en una transacción: si un producto falla, no se descuenta nada.
     */
    @Transactional
    public BoletaResponse crear(BoletaRequest req, String correoCliente) {
        Usuario cliente = usuarioService.buscarPorCorreo(correoCliente);

        Map<String, Integer> cantidades = new LinkedHashMap<>();
        for (BoletaRequest.Item item : req.items()) {
            cantidades.merge(item.idProducto().trim().toUpperCase(), item.cantidad(), Integer::sum);
        }

        Boleta boleta = new Boleta();
        boleta.setFecha(LocalDateTime.now());
        boleta.setEstado("PAGADA");
        boleta.setUsuario(cliente);

        int total = 0;
        for (Map.Entry<String, Integer> entrada : cantidades.entrySet()) {
            Producto producto = productoService.buscar(entrada.getKey());
            int cantidad = entrada.getValue();
            if (producto.getPrecio() == null) {
                throw new ReglaNegocioException("El producto '" + producto.getNombre() + "' no tiene precio y no se puede vender.");
            }
            int stock = producto.getStock() == null ? 0 : producto.getStock();
            if (cantidad > stock) {
                throw new ReglaNegocioException("Stock insuficiente para '" + producto.getNombre()
                        + "'. Disponible: " + stock + ".");
            }
            producto.setStock(stock - cantidad);
            productoRepository.save(producto);

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio() * cantidad);
            boleta.agregarDetalle(detalle);
            total += detalle.getSubtotal();
        }
        boleta.setTotal(total);
        return BoletaResponse.desde(boletaRepository.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletaRepository.findAllByOrderByFechaDesc().stream().map(BoletaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarDeCliente(String correo) {
        return boletaRepository.findByUsuarioCorreoIgnoreCaseOrderByFechaDesc(correo).stream()
                .map(BoletaResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id) {
        return BoletaResponse.desde(buscar(id));
    }

    /** Un cliente solo puede ver sus propias boletas. */
    @Transactional(readOnly = true)
    public BoletaResponse obtenerDeCliente(Long id, String correo) {
        Boleta b = buscar(id);
        if (!b.getUsuario().getCorreo().equalsIgnoreCase(correo)) {
            throw new RecursoNoEncontradoException("Boleta no encontrada: " + id);
        }
        return BoletaResponse.desde(b);
    }

    /** Cambia el estado. Si se anula, se devuelve el stock a los productos. */
    @Transactional
    public BoletaResponse cambiarEstado(Long id, String estado) {
        Boleta b = buscar(id);
        String nuevo = estado.trim().toUpperCase();
        if (!ESTADOS.contains(nuevo)) {
            throw new ReglaNegocioException("Estado no válido. Usa: " + String.join(", ", ESTADOS));
        }
        if ("ANULADA".equals(b.getEstado())) {
            throw new ReglaNegocioException("La boleta ya está anulada.");
        }
        if ("ANULADA".equals(nuevo)) {
            devolverStock(b);
        }
        b.setEstado(nuevo);
        return BoletaResponse.desde(boletaRepository.save(b));
    }

    @Transactional
    public void eliminar(Long id) {
        Boleta b = buscar(id);
        if (!"ANULADA".equals(b.getEstado())) {
            devolverStock(b);
        }
        boletaRepository.delete(b);
    }

    private void devolverStock(Boleta b) {
        for (DetalleBoleta d : b.getDetalles()) {
            Producto p = d.getProducto();
            p.setStock((p.getStock() == null ? 0 : p.getStock()) + d.getCantidad());
            productoRepository.save(p);
        }
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada: " + id));
    }
}
