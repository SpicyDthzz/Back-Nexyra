package com.spicytechzz.backend.features.order.model;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.shared.enums.EstadoPedido;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = true)
    private Usuario usuario;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(20)")
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    @Column(name = "fecha_pedido", updatable = false)
    private LocalDateTime fechaPedido;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<PedidoItem> items = new ArrayList<>();

    // Campos para invitados
    private String nombreInvitado;
    private String apellidoInvitado;
    private String rutInvitado;
    private String correoInvitado;
    private String telefonoInvitado;
    private String direccionInvitado;
    private String numeroCalle;
    private String deptoOficinaCasa;
    private String infoAdicional;

    @Column(name = "numero_pedido")
    private Long numeroPedido;

    @Column(name = "codigo_cupon")
    private String codigoCupon;

    @PrePersist
    protected void onCreate() {
        this.fechaPedido = LocalDateTime.now();
    }
}
