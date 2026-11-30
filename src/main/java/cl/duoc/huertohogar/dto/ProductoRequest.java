package cl.duoc.huertohogar.dto;

import jakarta.validation.constraints.*;

/** Datos que envía el frontend para crear/editar un producto. */
public record ProductoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(min = 3, max = 10, message = "El código debe tener entre 3 y 10 caracteres")
        String id,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String nombre,
        @NotBlank(message = "La categoría es obligatoria")
        String categoria,
        @NotNull(message = "El precio es obligatorio")
        @Min(value = 0, message = "El precio no puede ser negativo")
        Integer precio,
        @Size(max = 50) String unidad,
        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,
        @Min(value = 0, message = "El stock crítico no puede ser negativo")
        Integer stockCritico,
        @Size(max = 500, message = "Máximo 500 caracteres")
        String descripcion,
        @Size(max = 255) String imagen) {
}
