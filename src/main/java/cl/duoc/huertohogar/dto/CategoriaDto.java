package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.model.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaDto(
        Long id,
        @NotBlank(message = "El nombre de la categoría es obligatorio")
        @Size(max = 80, message = "Máximo 80 caracteres")
        String nombre) {

    public static CategoriaDto desde(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNombre());
    }
}
