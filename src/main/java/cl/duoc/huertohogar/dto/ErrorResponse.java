package cl.duoc.huertohogar.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(int estado, String mensaje, Map<String, String> errores, LocalDateTime fecha) {
    public ErrorResponse(int estado, String mensaje, Map<String, String> errores) {
        this(estado, mensaje, errores, LocalDateTime.now());
    }
}
