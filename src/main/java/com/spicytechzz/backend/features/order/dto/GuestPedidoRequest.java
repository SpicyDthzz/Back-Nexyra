package com.spicytechzz.backend.features.order.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class GuestPedidoRequest {

    @NotBlank private String nombre;
    @NotBlank private String apellido;
    @NotBlank private String rut;
    @NotBlank @Email private String correo;
    @NotBlank private String telefono;
    @NotBlank private String direccion;
    private String numeroCalle;
    private String deptoOficina;
    private String infoAdicional;

    @NotEmpty
    private List<PedidoRequest.ItemCompra> items;
}
