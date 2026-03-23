package back_spicytechzz.backend.dto;

import back_spicytechzz.backend.model.Usuario;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Data
public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String email;
    private String telefono;
    private String direccion;
    private boolean activo;
    private LocalDateTime fechaRegistro;
    private Set<String> roles;

    public static UsuarioResponse fromUsuario(Usuario usuario) {
        UsuarioResponse dto = new UsuarioResponse();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setEmail(usuario.getEmail());
        dto.setTelefono(usuario.getTelefono());
        dto.setDireccion(usuario.getDireccion());
        dto.setActivo(usuario.isActivo());
        dto.setFechaRegistro(usuario.getFechaRegistro());
        dto.setRoles(
                usuario.getRoles().stream()
                        .map(rol -> rol.getNombre().name())
                        .collect(Collectors.toSet()));
        return dto;
    }
}