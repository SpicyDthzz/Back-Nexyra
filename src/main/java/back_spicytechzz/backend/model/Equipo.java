package back_spicytechzz.backend.model;

import back_spicytechzz.backend.model.enums.TipoEquipo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "equipos")
public class Equipo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoEquipo tipo;

    private String marca;
    private String modelo;
    private String serie;

    @Column(columnDefinition = "TEXT")
    private String especificaciones; // i5, 16GB RAM, etc.

    @Column(columnDefinition = "TEXT")
    private String observaciones; // Ej: "Rayón en tapa superior", "Falta tornillo"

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