package com.spicytechzz.backend.features.equipment.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "intervenciones")
public class Intervencion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    private LocalDateTime fecha;

    @Column(columnDefinition = "TEXT")
    private String problemaReportado;

    @Column(columnDefinition = "TEXT")
    private String diagnostico;

    @Column(columnDefinition = "TEXT")
    private String solucionAplicada;

    private BigDecimal precio;
    private LocalDateTime garantiaHasta;
    private String tecnicoResponsable;

    @PrePersist
    protected void onCreate() {
        if (this.fecha == null) this.fecha = LocalDateTime.now();
        if (this.garantiaHasta == null) this.garantiaHasta = this.fecha.plusMonths(6);
    }
}
