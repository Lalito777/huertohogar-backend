package cl.duoc.huertohogar.dto;

import jakarta.validation.constraints.*;

/**
 * Datos para crear/editar usuarios desde el panel (Administrador) o para el registro público.
 * La contraseña es opcional al editar: si viene vacía, no se cambia.
 */
public record UsuarioRequest(
        @NotBlank(message = "El RUN es obligatorio")
        String run,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "Máximo 50 caracteres")
        String nombre,
        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String apellidos,
        @NotBlank(message = "El correo es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String correo,
        String password,
        @Size(max = 20) String telefono,
        String fechaNacimiento,
        String tipo,
        String region,
        String comuna,
        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 300, message = "Máximo 300 caracteres")
        String direccion) {
}
