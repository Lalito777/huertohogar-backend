package cl.duoc.huertohogar.service;

import cl.duoc.huertohogar.dto.CategoriaDto;
import cl.duoc.huertohogar.exception.RecursoNoEncontradoException;
import cl.duoc.huertohogar.exception.ReglaNegocioException;
import cl.duoc.huertohogar.model.Categoria;
import cl.duoc.huertohogar.repository.CategoriaRepository;
import cl.duoc.huertohogar.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDto> listar() {
        return categoriaRepository.findAll().stream().map(CategoriaDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaDto obtener(Long id) {
        return CategoriaDto.desde(buscar(id));
    }

    @Transactional
    public CategoriaDto crear(CategoriaDto dto) {
        String nombre = dto.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe una categoría con ese nombre.", true);
        }
        return CategoriaDto.desde(categoriaRepository.save(new Categoria(nombre)));
    }

    @Transactional
    public CategoriaDto actualizar(Long id, CategoriaDto dto) {
        Categoria categoria = buscar(id);
        String nombre = dto.nombre().trim();
        categoriaRepository.findByNombreIgnoreCase(nombre)
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> {
                    throw new ReglaNegocioException("Ya existe una categoría con ese nombre.", true);
                });
        categoria.setNombre(nombre);
        return CategoriaDto.desde(categoriaRepository.save(categoria));
    }

    /** Regla de negocio: no se elimina una categoría que todavía tiene productos. */
    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ReglaNegocioException("No se puede eliminar: la categoría tiene productos asociados.");
        }
        categoriaRepository.delete(categoria);
    }

    Categoria buscarPorNombre(String nombre) {
        return categoriaRepository.findByNombreIgnoreCase(nombre.trim())
                .orElseThrow(() -> new ReglaNegocioException("La categoría '" + nombre + "' no existe."));
    }

    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
    }
}
