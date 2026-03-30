package back_spicytechzz.backend.dto;

import lombok.Data;

@Data
public class ResenaRequest {
    private Long productoId;
    private Integer calificacion;
    private String comentario;
}