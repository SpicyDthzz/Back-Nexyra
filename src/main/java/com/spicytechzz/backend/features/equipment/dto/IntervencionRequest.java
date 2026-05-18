package com.spicytechzz.backend.features.equipment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class IntervencionRequest {
    private String problemaReportado;
    private String diagnostico;
    private String solucionAplicada;
    private BigDecimal precio;
    private LocalDateTime garantiaHasta;
    private String tecnicoResponsable;
}
