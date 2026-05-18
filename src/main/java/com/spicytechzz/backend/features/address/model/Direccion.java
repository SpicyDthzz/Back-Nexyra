package com.spicytechzz.backend.features.address.model;

import com.spicytechzz.backend.features.auth.model.Usuario;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "direcciones")
@Data
@NoArgsConstructor
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private String alias;

    @Column(nullable = false)
    private String calle;

    @Column(nullable = false)
    private String ciudad;

    private String region;

    @Column(name = "codigo_postal")
    private String codigoPostal;

    @Column(name = "es_principal")
    private boolean esPrincipal = false;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
    }
}
