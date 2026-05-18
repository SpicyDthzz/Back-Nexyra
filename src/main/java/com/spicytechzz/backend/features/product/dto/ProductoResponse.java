package com.spicytechzz.backend.features.product.dto;

import com.spicytechzz.backend.features.product.model.Producto;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductoResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private String categoria;
    private String imagen;
    private List<String> galeria;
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
        dto.setGaleria(p.getGaleria());
        dto.setActivo(p.isActivo());
        dto.setFechaCreacion(p.getFechaCreacion());
        return dto;
    }
}
