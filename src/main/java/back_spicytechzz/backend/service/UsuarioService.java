package back_spicytechzz.backend.service;

import back_spicytechzz.backend.dto.UsuarioResponse;
import back_spicytechzz.backend.model.Usuario;
import back_spicytechzz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public List<UsuarioResponse> getAllUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioResponse::fromUsuario)
                .collect(Collectors.toList());
    }

    public UsuarioResponse getUsuarioById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        return UsuarioResponse.fromUsuario(usuario);
    }

    public UsuarioResponse updateUsuario(Long id, String nombre, String telefono) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));

        if (nombre != null && !nombre.isBlank()) usuario.setNombre(nombre);
        if (telefono != null && !telefono.isBlank()) usuario.setTelefono(telefono);

        usuarioRepository.save(usuario);
        return UsuarioResponse.fromUsuario(usuario);
    }

    public void toggleActivo(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        usuario.setActivo(!usuario.isActivo());
        usuarioRepository.save(usuario);
    }

    public void deleteUsuario(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado con id: " + id);
        }
        usuarioRepository.deleteById(id);
    }
}
