package cl.duoc.huertohogar.config;

import cl.duoc.huertohogar.model.Categoria;
import cl.duoc.huertohogar.model.Producto;
import cl.duoc.huertohogar.model.Rol;
import cl.duoc.huertohogar.model.Usuario;
import cl.duoc.huertohogar.repository.CategoriaRepository;
import cl.duoc.huertohogar.repository.ProductoRepository;
import cl.duoc.huertohogar.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/** Carga categorías, productos y usuarios de prueba solo si la base de datos está vacía. */
@Component
public class CargaDatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaDatosIniciales.class);

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public CargaDatosIniciales(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
                               UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            cargarCatalogo();
        }
        if (usuarioRepository.count() == 0) {
            usuario("111111111", "Admin", "HuertoHogar", "admin@duoc.cl", "admin123", Rol.ADMINISTRADOR);
            usuario("222222222", "Vendedor", "Demo", "vendedor@duoc.cl", "vend1234", Rol.VENDEDOR);
            usuario("333333333", "Cliente", "Demo", "cliente@gmail.com", "cliente1", Rol.CLIENTE);
            log.info("Usuarios de prueba creados (admin@duoc.cl / vendedor@duoc.cl / cliente@gmail.com)");
        }
    }

    private void cargarCatalogo() {
        Map<String, Categoria> cat = new HashMap<>();
        for (String nombre : new String[]{"Frutas Frescas", "Verduras Orgánicas", "Productos Orgánicos", "Productos Lácteos"}) {
            cat.put(nombre, categoriaRepository.save(new Categoria(nombre)));
        }
        producto("FR001", "Manzanas Fuji", cat.get("Frutas Frescas"), 1200, "kilo", 150,
                "Manzanas Fuji crujientes y dulces, cultivadas en el Valle del Maule. Perfectas para meriendas saludables o como ingrediente en postres.",
                "/img/manzanas-fuji.jpg");
        producto("FR002", "Naranjas Valencia", cat.get("Frutas Frescas"), 1000, "kilo", 200,
                "Jugosas y ricas en vitamina C, estas naranjas Valencia son ideales para zumos frescos y refrescantes.",
                "/img/naranjas-valencia.jpg");
        producto("FR003", "Plátanos Cavendish", cat.get("Frutas Frescas"), 800, "kilo", 250,
                "Plátanos maduros y dulces, perfectos para el desayuno o como snack energético. Ricos en potasio y vitaminas.",
                "/img/platanos-cavendish.jpg");
        producto("VR001", "Zanahorias Orgánicas", cat.get("Verduras Orgánicas"), 900, "kilo", 100,
                "Zanahorias crujientes cultivadas sin pesticidas en la Región de O'Higgins. Excelente fuente de vitamina A y fibra.",
                "/img/zanahorias-organicas.jpg");
        producto("VR002", "Espinacas Frescas", cat.get("Verduras Orgánicas"), 700, "bolsa de 500g", 80,
                "Espinacas frescas y nutritivas, perfectas para ensaladas y batidos verdes, cultivadas bajo prácticas orgánicas.",
                "/img/espinacas-frescas.jpg");
        producto("VR003", "Pimientos Tricolores", cat.get("Verduras Orgánicas"), 1500, "kilo", 120,
                "Pimientos rojos, amarillos y verdes, ideales para salteados y platos coloridos. Ricos en antioxidantes y vitaminas.",
                "/img/pimientos-tricolores.jpg");
        producto("PO001", "Miel Orgánica", cat.get("Productos Orgánicos"), 5000, "frasco de 500g", 50,
                "Miel pura y orgánica producida por apicultores locales. Rica en antioxidantes y con un sabor inigualable.",
                "/img/miel-organica.jpg");
        producto("PL001", "Leche Entera", cat.get("Productos Lácteos"), null, null, null,
                "Precio y stock no especificados en el documento del caso.", "/img/leche-entera.jpg");
        log.info("Catálogo inicial cargado: 4 categorías y 8 productos");
    }

    private void producto(String id, String nombre, Categoria categoria, Integer precio, String unidad,
                          Integer stock, String descripcion, String imagen) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre(nombre);
        p.setCategoria(categoria);
        p.setPrecio(precio);
        p.setUnidad(unidad);
        p.setStock(stock);
        p.setDescripcion(descripcion);
        p.setImagen(imagen);
        productoRepository.save(p);
    }

    private void usuario(String run, String nombre, String apellidos, String correo, String password, Rol rol) {
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setPassword(passwordEncoder.encode(password));
        u.setRol(rol);
        u.setDireccion("Sin dirección");
        usuarioRepository.save(u);
    }
}
