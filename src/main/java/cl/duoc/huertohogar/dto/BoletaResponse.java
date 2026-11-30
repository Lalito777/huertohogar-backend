package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.model.Boleta;
import cl.duoc.huertohogar.model.DetalleBoleta;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        LocalDateTime fecha,
        Integer total,
        String estado,
        String cliente,
        String correoCliente,
        List<Detalle> detalles) {

    public record Detalle(String idProducto, String nombreProducto, Integer cantidad, Integer precioUnitario,
                          Integer subtotal) {
        static Detalle desde(DetalleBoleta d) {
            return new Detalle(d.getProducto().getId(), d.getProducto().getNombre(), d.getCantidad(),
                    d.getPrecioUnitario(), d.getSubtotal());
        }
    }

    public static BoletaResponse desde(Boleta b) {
        return new BoletaResponse(b.getId(), b.getFecha(), b.getTotal(), b.getEstado(),
                b.getUsuario().getNombre() + " " + b.getUsuario().getApellidos(), b.getUsuario().getCorreo(),
                b.getDetalles().stream().map(Detalle::desde).toList());
    }
}
