package com.spicytechzz.backend.features.pc_custom.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "pc_custom_solicitudes")
public class PcCustomSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Componentes seleccionados (IDs o nombres)
    private String ram;
    private String gpu;
    private String placaMadre;
    private String procesador;
    private String almacenamiento;
    private String gabinete;
    private String fuentePoder;

    // Datos de contacto
    private String nombre;
    private String email;
    private String telefono;

    @Column(columnDefinition = "TEXT")
    private String notasAdicionales;

    @Column(nullable = false)
    private boolean gestionada = false;

    private LocalDateTime fechaSolicitud;

    @PrePersist
    protected void onCreate() {
        this.fechaSolicitud = LocalDateTime.now();
    }
}
