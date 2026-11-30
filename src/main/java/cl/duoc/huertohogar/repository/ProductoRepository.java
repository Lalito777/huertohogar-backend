package cl.duoc.huertohogar.repository;

import cl.duoc.huertohogar.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, String> {
    List<Producto> findByCategoriaNombreIgnoreCase(String categoria);
    Page<Producto> findByCategoriaNombreIgnoreCase(String categoria, Pageable pageable);
    boolean existsByCategoriaId(Long idCategoria);
}
