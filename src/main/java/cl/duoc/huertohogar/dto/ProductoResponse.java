package cl.duoc.huertohogar.dto;

import cl.duoc.huertohogar.model.Producto;

/** Producto tal como lo consume el frontend (categoría como texto). */
public record ProductoResponse(
        String id,
        String nombre,
        String categoria,
        Integer precio,
        String unidad,
        Integer stock,
        Integer stockCritico,
        boolean enStockCritico,
        String descripcion,
        String imagen) {

    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getCategoria().getNombre(), p.getPrecio(),
                p.getUnidad(), p.getStock(), p.getStockCritico(), p.isEnStockCritico(), p.getDescripcion(),
                p.getImagen());
    }
}
