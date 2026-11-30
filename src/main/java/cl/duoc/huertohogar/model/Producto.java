package cl.duoc.huertohogar.model;

import jakarta.persistence.*;

@Entity
@Table(name = "PRODUCTO")
public class Producto {

    /** Código del producto, ej: FR001 (2 letras de categoría + correlativo). */
    @Id
    @Column(name = "ID_PRODUCTO", length = 10)
    private String id;

    @Column(name = "NOMBRE", nullable = false, length = 100)
    private String nombre;

    @Column(name = "DESCRIPCION", length = 500)
    private String descripcion;

    /** Precio en pesos chilenos. Puede ser null si aún no está definido (no se puede vender). */
    @Column(name = "PRECIO")
    private Integer precio;

    @Column(name = "UNIDAD", length = 50)
    private String unidad;

    @Column(name = "STOCK")
    private Integer stock;

    @Column(name = "STOCK_CRITICO")
    private Integer stockCritico;

    @Column(name = "IMAGEN", length = 255)
    private String imagen;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_CATEGORIA", nullable = false)
    private Categoria categoria;

    public Producto() {
    }

    /** Regla de negocio: el stock está en nivel crítico si es menor o igual al stock crítico. */
    public boolean isEnStockCritico() {
        return stock != null && stockCritico != null && stock <= stockCritico;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getPrecio() { return precio; }
    public void setPrecio(Integer precio) { this.precio = precio; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getStockCritico() { return stockCritico; }
    public void setStockCritico(Integer stockCritico) { this.stockCritico = stockCritico; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
