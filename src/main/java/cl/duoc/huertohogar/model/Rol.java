package cl.duoc.huertohogar.model;

/**
 * Roles del sistema.
 * ADMINISTRADOR: acceso total. VENDEDOR: ve productos y órdenes. CLIENTE: solo la tienda.
 * La etiqueta es el texto que usa el frontend ("Administrador", "Vendedor", "Cliente").
 */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor"),
    CLIENTE("Cliente");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Acepta "Administrador", "ADMINISTRADOR", "administrador", etc. */
    public static Rol desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El tipo de usuario es obligatorio");
        }
        for (Rol r : values()) {
            if (r.name().equalsIgnoreCase(texto.trim()) || r.etiqueta.equalsIgnoreCase(texto.trim())) {
                return r;
            }
        }
        throw new IllegalArgumentException("Tipo de usuario no válido: " + texto);
    }
}
