package com.spicytechzz.backend.features.equipment.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class EquipoRequest {
    private String tipo;
    private String nombreEquipo;
    private String descripcionServicio;
    private BigDecimal precioFinal;
    private String marca;
    private String modelo;
    private String serie;
    private String especificaciones;
    private String observaciones;
    private Long usuarioId;
    private String clienteNombreManual;
    private String clienteEmailManual;
    private String clienteTelefonoManual;
}
