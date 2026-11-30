package cl.duoc.huertohogar.service;

import cl.duoc.huertohogar.dto.ProductoRequest;
import cl.duoc.huertohogar.dto.ProductoResponse;
import cl.duoc.huertohogar.exception.RecursoNoEncontradoException;
import cl.duoc.huertohogar.exception.ReglaNegocioException;
import cl.duoc.huertohogar.model.Producto;
import cl.duoc.huertohogar.repository.DetalleBoletaRepository;
import cl.duoc.huertohogar.repository.ProductoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private static final String IMAGEN_POR_DEFECTO = "/img/manzanas-fuji.jpg";

    private final ProductoRepository productoRepository;
    private final DetalleBoletaRepository detalleBoletaRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository, DetalleBoletaRepository detalleBoletaRepository,
                           CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.detalleBoletaRepository = detalleBoletaRepository;
        this.categoriaService = categoriaService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String categoria) {
        List<Producto> productos = (categoria == null || categoria.isBlank())
                ? productoRepository.findAll()
                : productoRepository.findByCategoriaNombreIgnoreCase(categoria.trim());
        return productos.stream().map(ProductoResponse::desde).toList();
    }

    /** Versión 2: listado paginado (y opcionalmente filtrado por categoría). */
    @Transactional(readOnly = true)
    public Page<ProductoResponse> listarPaginado(String categoria, Pageable pageable) {
        Page<Producto> pagina = (categoria == null || categoria.isBlank())
                ? productoRepository.findAll(pageable)
                : productoRepository.findByCategoriaNombreIgnoreCase(categoria.trim(), pageable);
        return pagina.map(ProductoResponse::desde);
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(String id) {
        return ProductoResponse.desde(buscar(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        String id = req.id().trim().toUpperCase();
        if (productoRepository.existsById(id)) {
            throw new ReglaNegocioException("Ya existe un producto con ese código.", true);
        }
        Producto p = new Producto();
        p.setId(id);
        aplicarDatos(p, req);
        return ProductoResponse.desde(productoRepository.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(String id, ProductoRequest req) {
        Producto p = buscar(id);
        aplicarDatos(p, req);
        return ProductoResponse.desde(productoRepository.save(p));
    }

    /** Regla de negocio: un producto que ya aparece en boletas no se borra (se perdería el historial). */
    @Transactional
    public void eliminar(String id) {
        Producto p = buscar(id);
        if (detalleBoletaRepository.existsByProductoId(p.getId())) {
            throw new ReglaNegocioException("No se puede eliminar: el producto tiene ventas registradas. "
                    + "Puedes dejar su stock en 0.");
        }
        productoRepository.delete(p);
    }

    Producto buscar(String id) {
        return productoRepository.findById(id.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
    }

    private void aplicarDatos(Producto p, ProductoRequest req) {
        p.setNombre(req.nombre().trim());
        p.setCategoria(categoriaService.buscarPorNombre(req.categoria()));
        p.setPrecio(req.precio());
        p.setUnidad(vacioANull(req.unidad()));
        p.setStock(req.stock());
        p.setStockCritico(req.stockCritico());
        p.setDescripcion(req.descripcion() == null ? "" : req.descripcion().trim());
        String imagen = vacioANull(req.imagen());
        p.setImagen(imagen == null ? IMAGEN_POR_DEFECTO : imagen);
    }

    private static String vacioANull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
