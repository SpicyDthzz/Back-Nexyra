package back_spicytechzz.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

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
    private String diagnostico; // Diagnóstico real técnico

    @Column(columnDefinition = "TEXT")
    private String solucionAplicada;

    private BigDecimal precio; // Usamos BigDecimal para mayor precisión en dinero
    private LocalDateTime garantiaHasta;

    private String tecnicoResponsable; // Tu nombre o el de tu socio

    @PrePersist
    protected void onCreate() {
        if (this.fecha == null)
            this.fecha = LocalDateTime.now();
        // Lógica Pro: Cálculo automático de 6 meses de garantía (Ley Chilena)
        if (this.garantiaHasta == null) {
            this.garantiaHasta = this.fecha.plusMonths(6);
        }
    }
}