package com.spicytechzz.backend.features.payment.model;

import com.spicytechzz.backend.features.order.model.Pedido;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPago estado;

    @Column(name = "ultimos_digitos")
    private String ultimosDigitos;

    @Column(name = "codigo_autorizacion")
    private String codigoAutorizacion;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Column(name = "metodo_pago")
    private String metodoPago = "TARJETA_SIMULADA";

    public enum EstadoPago {
        APROBADO, RECHAZADO, PENDIENTE
    }

    @PrePersist
    protected void onCreate() {
        this.fechaPago = LocalDateTime.now();
    }
}
