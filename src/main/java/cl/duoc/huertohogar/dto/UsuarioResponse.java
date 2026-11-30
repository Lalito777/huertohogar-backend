package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.model.Usuario;

/** Usuario sin la contraseña. "tipo" es la etiqueta del rol que usa el frontend. */
public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        String telefono,
        String fechaNacimiento,
        String tipo,
        String region,
        String comuna,
        String direccion) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getTelefono(), u.getFechaNacimiento() != null ? u.getFechaNacimiento().toString() : "",
                u.getRol().getEtiqueta(), u.getRegion(), u.getComuna(), u.getDireccion());
    }
}
