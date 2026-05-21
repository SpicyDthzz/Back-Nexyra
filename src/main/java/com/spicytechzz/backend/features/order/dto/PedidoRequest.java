package com.spicytechzz.backend.features.order.dto;

import lombok.Data;
import java.util.List;

@Data
public class PedidoRequest {

    private List<ItemCompra> items;

    // Datos de invitado
    private String nombre;
    private String apellido;
    private String rut;
    private String correo;
    private String telefono;
    private String direccion;
    private String numeroCalle;
    private String deptoOficina;
    private String infoAdicional;

    private String codigoCupon;

    @Data
    public static class ItemCompra {
        private Long productoId;
        private Integer cantidad;
    }
}
