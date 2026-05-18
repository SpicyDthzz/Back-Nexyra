package com.spicytechzz.backend.features.profile.dto;

import com.spicytechzz.backend.features.auth.model.Usuario;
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

    public static UsuarioResponse fromUsuario(Usuario u) {
        UsuarioResponse dto = new UsuarioResponse();
        dto.setId(u.getId());
        dto.setNombre(u.getNombre());
        dto.setEmail(u.getEmail());
        dto.setTelefono(u.getTelefono());
        dto.setDireccion(u.getDireccion());
        dto.setActivo(u.isActivo());
        dto.setFechaRegistro(u.getFechaRegistro());
        dto.setRoles(u.getRoles().stream().map(r -> r.getNombre().name()).collect(Collectors.toSet()));
        return dto;
    }
}
