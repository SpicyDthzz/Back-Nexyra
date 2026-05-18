package com.spicytechzz.backend.features.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminResumenResponse {
    private long totalUsuarios;
    private long totalProductos;
    private long totalPedidos;
    private long pedidosPendientes;
    private BigDecimal totalVentas;
}
