package cl.duoc.huertohogar.dto;

import jakarta.validation.constraints.NotBlank;

public record EstadoBoletaRequest(@NotBlank(message = "El estado es obligatorio") String estado) {
}
