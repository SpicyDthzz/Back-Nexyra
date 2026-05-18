package com.spicytechzz.backend.features.cart.dto;

import com.spicytechzz.backend.features.cart.model.CarritoItem;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CarritoItemResponse {

    private Long id;
    private Long productoId;
    private String productoNombre;
    private String productoImagen;
    private BigDecimal precioUnitario;
    private Integer cantidad;
    private BigDecimal subtotal;
    private Integer stockDisponible;

    public static CarritoItemResponse fromCarritoItem(CarritoItem item) {
        CarritoItemResponse dto = new CarritoItemResponse();
        dto.setId(item.getId());
        dto.setProductoId(item.getProducto().getId());
        dto.setProductoNombre(item.getProducto().getNombre());
        dto.setProductoImagen(item.getProducto().getImagen());
        dto.setPrecioUnitario(item.getProducto().getPrecio());
        dto.setCantidad(item.getCantidad());
        dto.setSubtotal(item.getProducto().getPrecio().multiply(new BigDecimal(item.getCantidad())));
        dto.setStockDisponible(item.getProducto().getStock());
        return dto;
    }
}
