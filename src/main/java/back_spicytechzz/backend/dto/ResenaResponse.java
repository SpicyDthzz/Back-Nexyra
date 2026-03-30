package back_spicytechzz.backend.dto;

import back_spicytechzz.backend.model.Resena;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ResenaResponse {
    private Long id;
    private Long productoId;
    private String usuarioNombre;
    private Integer calificacion;
    private String comentario;
    private LocalDateTime fechaCreacion;

    public static ResenaResponse fromResena(Resena resena) {
        ResenaResponse response = new ResenaResponse();
        response.setId(resena.getId());
        response.setProductoId(resena.getProducto().getId());
        // Solo enviamos el primer nombre para privacidad
        response.setUsuarioNombre(resena.getUsuario().getNombre().split(" ")[0]);
        response.setCalificacion(resena.getCalificacion());
        response.setComentario(resena.getComentario());
        response.setFechaCreacion(resena.getFechaCreacion());
        return response;
    }
}