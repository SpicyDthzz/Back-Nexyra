package com.spicytechzz.backend.features.contacto.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "contacto_mensajes")
@Data
@NoArgsConstructor
public class ContactoMensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String email;

    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_servicio", nullable = false, columnDefinition = "VARCHAR(20)")
    private TipoServicio tipoServicio;

    @Column(name = "marca_modelo")
    private String marcaModelo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "ticket_numero", nullable = false)
    private Integer ticketNumero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(15)")
    private EstadoContacto estado = EstadoContacto.NUEVO;

    @Column(columnDefinition = "TEXT")
    private String respuesta;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
    }
}
