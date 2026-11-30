package cl.duoc.huertohogar.service;

import cl.duoc.huertohogar.dto.UsuarioRequest;
import cl.duoc.huertohogar.dto.UsuarioResponse;
import cl.duoc.huertohogar.exception.RecursoNoEncontradoException;
import cl.duoc.huertohogar.exception.ReglaNegocioException;
import cl.duoc.huertohogar.model.Rol;
import cl.duoc.huertohogar.model.Usuario;
import cl.duoc.huertohogar.repository.BoletaRepository;
import cl.duoc.huertohogar.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, BoletaRepository boletaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.boletaRepository = boletaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorRun(String run) {
        return UsuarioResponse.desde(buscarPorRun(run));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + correo));
    }

    /** Registro público desde la tienda: siempre queda como Cliente. */
    @Transactional
    public UsuarioResponse registrarCliente(UsuarioRequest req) {
        if (req.region() == null || req.region().isBlank()) throw new ReglaNegocioException("Selecciona una región.");
        if (req.comuna() == null || req.comuna().isBlank()) throw new ReglaNegocioException("Selecciona una comuna.");
        return UsuarioResponse.desde(crearInterno(req, Rol.CLIENTE));
    }

    /** Creación desde el panel de administración: el administrador elige el tipo. */
    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        return UsuarioResponse.desde(crearInterno(req, Rol.desdeTexto(req.tipo())));
    }

    @Transactional
    public UsuarioResponse actualizar(String run, UsuarioRequest req, String correoSolicitante) {
        Usuario u = buscarPorRun(run);
        String correo = req.correo().trim();
        if (!ValidadorUsuario.correoEsValido(correo)) {
            throw new ReglaNegocioException("Correo inválido: solo @duoc.cl, @profesor.duoc.cl o @gmail.com.");
        }
        usuarioRepository.findByCorreoIgnoreCase(correo)
                .filter(otro -> !otro.getId().equals(u.getId()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Este correo ya está registrado.", true);
                });

        Rol nuevoRol = Rol.desdeTexto(req.tipo());
        boolean esCuentaPropia = u.getCorreo().equalsIgnoreCase(correoSolicitante);
        if (esCuentaPropia && nuevoRol != u.getRol()) {
            throw new ReglaNegocioException("No puedes cambiar el tipo de tu propia cuenta.");
        }

        aplicarDatos(u, req);
        u.setCorreo(correo);
        u.setRol(nuevoRol);
        if (req.password() != null && !req.password().isEmpty()) {
            if (!ValidadorUsuario.passwordEsValida(req.password())) {
                throw new ReglaNegocioException("La contraseña debe tener entre 4 y 10 caracteres.");
            }
            u.setPassword(passwordEncoder.encode(req.password()));
        }
        return UsuarioResponse.desde(usuarioRepository.save(u));
    }

    @Transactional
    public void eliminar(String run, String correoSolicitante) {
        Usuario u = buscarPorRun(run);
        if (u.getCorreo().equalsIgnoreCase(correoSolicitante)) {
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta.");
        }
        if (boletaRepository.existsByUsuarioId(u.getId())) {
            throw new ReglaNegocioException("No se puede eliminar: el usuario tiene compras registradas.");
        }
        usuarioRepository.delete(u);
    }

    private Usuario crearInterno(UsuarioRequest req, Rol rol) {
        String run = ValidadorUsuario.limpiarRun(req.run());
        String correo = req.correo().trim();
        if (!ValidadorUsuario.runEsValido(run)) {
            throw new ReglaNegocioException("RUN inválido. Ingresa sin puntos ni guion, ej: 190110222.");
        }
        if (!ValidadorUsuario.correoEsValido(correo)) {
            throw new ReglaNegocioException("Correo inválido: solo @duoc.cl, @profesor.duoc.cl o @gmail.com.");
        }
        if (!ValidadorUsuario.passwordEsValida(req.password())) {
            throw new ReglaNegocioException("La contraseña debe tener entre 4 y 10 caracteres.");
        }
        if (usuarioRepository.existsByRun(run)) {
            throw new ReglaNegocioException("Este RUN ya está registrado.", true);
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ReglaNegocioException("Este correo ya está registrado.", true);
        }
        Usuario u = new Usuario();
        u.setRun(run);
        u.setCorreo(correo);
        u.setRol(rol);
        u.setPassword(passwordEncoder.encode(req.password()));
        aplicarDatos(u, req);
        return usuarioRepository.save(u);
    }

    private void aplicarDatos(Usuario u, UsuarioRequest req) {
        u.setNombre(req.nombre().trim());
        u.setApellidos(req.apellidos().trim());
        u.setTelefono(vacioANull(req.telefono()));
        u.setFechaNacimiento(parsearFecha(req.fechaNacimiento()));
        u.setRegion(vacioANull(req.region()));
        u.setComuna(vacioANull(req.comuna()));
        u.setDireccion(req.direccion().trim());
    }

    private Usuario buscarPorRun(String run) {
        return usuarioRepository.findByRun(ValidadorUsuario.limpiarRun(run))
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + run));
    }

    private static LocalDate parsearFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) return null;
        try {
            return LocalDate.parse(fecha);
        } catch (DateTimeParseException e) {
            throw new ReglaNegocioException("Fecha de nacimiento inválida (formato AAAA-MM-DD).");
        }
    }

    private static String vacioANull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
