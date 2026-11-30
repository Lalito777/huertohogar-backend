package cl.duoc.huertohogar.security;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

/** Respuestas JSON para 401 (sin token / token inválido) y 403 (rol sin permiso). */
final class RespuestasSeguridad {

    private RespuestasSeguridad() {
    }

    static void escribir(HttpServletResponse response, int estado, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"estado\":" + estado + ",\"mensaje\":\"" + mensaje
                + "\",\"errores\":null,\"fecha\":\"" + LocalDateTime.now() + "\"}");
    }
}
