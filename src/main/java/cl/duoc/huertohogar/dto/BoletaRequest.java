package cl.duoc.huertohogar.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Carrito que el cliente confirma. El total y los precios los calcula el backend. */
public record BoletaRequest(
        @NotEmpty(message = "El carrito está vacío")
        @Valid
        List<Item> items) {

    public record Item(
            @NotBlank(message = "Falta el código del producto")
            String idProducto,
            @NotNull(message = "Falta la cantidad")
            @Min(value = 1, message = "La cantidad mínima es 1")
            Integer cantidad) {
    }
}
