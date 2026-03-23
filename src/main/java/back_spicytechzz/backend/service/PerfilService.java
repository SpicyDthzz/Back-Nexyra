package back_spicytechzz.backend.service;

import back_spicytechzz.backend.dto.CambiarPasswordRequest;
import back_spicytechzz.backend.dto.PerfilRequest;
import back_spicytechzz.backend.dto.UsuarioResponse;
import back_spicytechzz.backend.model.Usuario;
import back_spicytechzz.backend.repository.CarritoItemRepository;
import back_spicytechzz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final PasswordEncoder passwordEncoder;

    // ─── Ver perfil ───
    public UsuarioResponse getPerfil(String email) {
        Usuario usuario = getUsuario(email);
        return UsuarioResponse.fromUsuario(usuario);
    }

    // ─── Actualizar nombre, teléfono y dirección ───
    public UsuarioResponse updatePerfil(String email, PerfilRequest request) {
        Usuario usuario = getUsuario(email);
        usuario.setNombre(request.getNombre());
        if (request.getTelefono() != null) usuario.setTelefono(request.getTelefono());
        if (request.getDireccion() != null) usuario.setDireccion(request.getDireccion());
        usuarioRepository.save(usuario);
        return UsuarioResponse.fromUsuario(usuario);
    }

    // ─── Cambiar contraseña ───
    public void cambiarPassword(String email, CambiarPasswordRequest request) {
        Usuario usuario = getUsuario(email);

        if (!passwordEncoder.matches(request.getPasswordActual(), usuario.getPassword())) {
            throw new RuntimeException("La contraseña actual es incorrecta");
        }

        usuario.setPassword(passwordEncoder.encode(request.getPasswordNueva()));
        usuarioRepository.save(usuario);
    }

    // ─── Eliminar cuenta ───
    @Transactional
    public void eliminarCuenta(String email) {
        Usuario usuario = getUsuario(email);
        carritoItemRepository.deleteByUsuario(usuario);
        usuarioRepository.delete(usuario);
    }

    // ─── Helper ───
    private Usuario getUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}
