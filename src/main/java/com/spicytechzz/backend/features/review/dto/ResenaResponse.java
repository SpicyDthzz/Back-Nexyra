package com.spicytechzz.backend.features.review.dto;

import com.spicytechzz.backend.features.review.model.Resena;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResenaResponse {

    private Long id;
    private String usuarioNombre;
    private int calificacion;
    private String comentario;
    private LocalDateTime fechaCreacion;

    public static ResenaResponse fromResena(Resena r) {
        ResenaResponse dto = new ResenaResponse();
        dto.setId(r.getId());
        dto.setUsuarioNombre(r.getUsuario().getNombre());
        dto.setCalificacion(r.getCalificacion());
        dto.setComentario(r.getComentario());
        dto.setFechaCreacion(r.getFechaCreacion());
        return dto;
    }
}
