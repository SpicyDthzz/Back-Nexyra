package com.spicytechzz.backend.features.equipment.dto;

import com.spicytechzz.backend.features.equipment.model.Intervencion;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class IntervencionResponse {
    private Long id;
    private LocalDateTime fecha;
    private String problemaReportado;
    private String diagnostico;
    private String solucionAplicada;
    private BigDecimal precio;
    private LocalDateTime garantiaHasta;
    private String tecnicoResponsable;

    public static IntervencionResponse from(Intervencion i) {
        IntervencionResponse dto = new IntervencionResponse();
        dto.setId(i.getId());
        dto.setFecha(i.getFecha());
        dto.setProblemaReportado(i.getProblemaReportado());
        dto.setDiagnostico(i.getDiagnostico());
        dto.setSolucionAplicada(i.getSolucionAplicada());
        dto.setPrecio(i.getPrecio());
        dto.setGarantiaHasta(i.getGarantiaHasta());
        dto.setTecnicoResponsable(i.getTecnicoResponsable());
        return dto;
    }
}
