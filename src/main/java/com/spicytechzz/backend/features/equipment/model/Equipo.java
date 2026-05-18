package com.spicytechzz.backend.features.equipment.model;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.shared.enums.EstadoEquipoTaller;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "equipos")
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String codigoUnico;

    private String nombreEquipo;

    @Column(columnDefinition = "TEXT")
    private String descripcionServicio;

    private BigDecimal precioFinal;

    @Enumerated(EnumType.STRING)
    private EstadoEquipoTaller estado = EstadoEquipoTaller.RECIBIDO;

    private String tipo;
    private String marca;
    private String modelo;
    private String serie;

    @Column(columnDefinition = "TEXT")
    private String especificaciones;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    private String clienteNombreManual;
    private String clienteEmailManual;
    private String clienteTelefonoManual;

    private LocalDateTime fechaRegistro;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @JsonIgnore
    @OneToMany(mappedBy = "equipo", cascade = CascadeType.ALL)
    private List<Intervencion> historial;

    @PrePersist
    protected void onCreate() {
        this.fechaRegistro = LocalDateTime.now();
    }
}
