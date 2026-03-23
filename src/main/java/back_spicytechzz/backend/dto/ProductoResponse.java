package back_spicytechzz.backend.dto;

import back_spicytechzz.backend.model.Producto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductoResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private String categoria;
    private String imagen;
    private boolean activo;
    private LocalDateTime fechaCreacion;

    public static ProductoResponse fromProducto(Producto p) {
        ProductoResponse dto = new ProductoResponse();
        dto.setId(p.getId());
        dto.setNombre(p.getNombre());
        dto.setDescripcion(p.getDescripcion());
        dto.setPrecio(p.getPrecio());
        dto.setStock(p.getStock());
        dto.setCategoria(p.getCategoria());
        dto.setImagen(p.getImagen());
        dto.setActivo(p.isActivo());
        dto.setFechaCreacion(p.getFechaCreacion());
        return dto;
    }
}
