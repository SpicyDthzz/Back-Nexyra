package com.spicytechzz.backend.features.profile.service;

import com.spicytechzz.backend.features.auth.dto.CambiarPasswordRequest;
import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.features.cart.repository.CarritoItemRepository;
import com.spicytechzz.backend.features.profile.dto.PerfilRequest;
import com.spicytechzz.backend.features.profile.dto.UsuarioResponse;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioResponse getPerfil(String email) {
        return UsuarioResponse.fromUsuario(getUsuario(email));
    }

    public UsuarioResponse updatePerfil(String email, PerfilRequest request) {
        Usuario usuario = getUsuario(email);
        if (request.getNombre() != null) usuario.setNombre(request.getNombre());
        if (request.getTelefono() != null) usuario.setTelefono(request.getTelefono());
        if (request.getDireccion() != null) usuario.setDireccion(request.getDireccion());
        usuarioRepository.save(usuario);
        return UsuarioResponse.fromUsuario(usuario);
    }

    public void cambiarPassword(String email, CambiarPasswordRequest request) {
        Usuario usuario = getUsuario(email);
        if (!passwordEncoder.matches(request.getPasswordActual(), usuario.getPassword())) {
            throw new ApiException("La contraseña actual es incorrecta");
        }
        usuario.setPassword(passwordEncoder.encode(request.getPasswordNueva()));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void eliminarCuenta(String email) {
        Usuario usuario = getUsuario(email);
        carritoItemRepository.deleteByUsuario(usuario);
        usuarioRepository.delete(usuario);
    }

    private Usuario getUsuario(String email) {
        return usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));
    }
}
