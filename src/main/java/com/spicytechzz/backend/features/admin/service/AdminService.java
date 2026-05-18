package com.spicytechzz.backend.features.admin.service;

import com.spicytechzz.backend.features.admin.dto.AdminResumenResponse;
import com.spicytechzz.backend.features.admin.dto.UpdateUsuarioRequest;
import com.spicytechzz.backend.features.auth.model.Rol;
import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.RolRepository;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.features.order.model.Pedido;
import com.spicytechzz.backend.features.order.repository.PedidoRepository;
import com.spicytechzz.backend.features.product.repository.ProductoRepository;
import com.spicytechzz.backend.features.profile.dto.UsuarioResponse;
import com.spicytechzz.backend.shared.enums.EstadoPedido;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminResumenResponse getResumen() {
        long totalUsuarios = usuarioRepository.count();
        long totalProductos = productoRepository.countByActivoTrue();
        List<Pedido> todos = pedidoRepository.findAll();
        long totalPedidos = todos.size();
        long pedidosPendientes = todos.stream()
                .filter(p -> p.getEstado() == EstadoPedido.PENDIENTE || p.getEstado() == EstadoPedido.CONFIRMADO)
                .count();
        BigDecimal totalVentas = todos.stream()
                .filter(p -> p.getEstado() != EstadoPedido.CANCELADO)
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AdminResumenResponse(totalUsuarios, totalProductos, totalPedidos, pedidosPendientes, totalVentas);
    }

    public List<UsuarioResponse> getUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::fromUsuario)
                .toList();
    }

    public List<UsuarioResponse> buscarUsuarios(String nombre) {
        return usuarioRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(UsuarioResponse::fromUsuario)
                .toList();
    }

    @Transactional
    public UsuarioResponse toggleActivo(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));
        usuario.setActivo(!usuario.isActivo());
        return UsuarioResponse.fromUsuario(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizarUsuario(Long id, UpdateUsuarioRequest req) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));
        if (req.getNombre() != null && !req.getNombre().isBlank()) {
            usuario.setNombre(req.getNombre());
        }
        usuario.setTelefono(req.getTelefono());
        return UsuarioResponse.fromUsuario(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminarUsuario(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND);
        }
        usuarioRepository.deleteById(id);
    }

    @Transactional
    public UsuarioResponse cambiarRol(Long id, String passwordAdmin, String adminEmail) {
        Usuario admin = usuarioRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ApiException("Admin no encontrado", HttpStatus.NOT_FOUND));

        if (!passwordEncoder.matches(passwordAdmin, admin.getPassword())) {
            throw new ApiException("Contraseña incorrecta", HttpStatus.UNAUTHORIZED);
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        Rol rolAdmin = rolRepository.findByNombre(Rol.NombreRol.ROLE_ADMIN)
                .orElseThrow(() -> new ApiException("Rol ADMIN no encontrado", HttpStatus.INTERNAL_SERVER_ERROR));

        boolean tieneAdmin = usuario.getRoles().stream()
                .anyMatch(r -> r.getNombre() == Rol.NombreRol.ROLE_ADMIN);

        if (tieneAdmin) {
            usuario.getRoles().removeIf(r -> r.getNombre() == Rol.NombreRol.ROLE_ADMIN);
        } else {
            usuario.getRoles().add(rolAdmin);
        }

        return UsuarioResponse.fromUsuario(usuarioRepository.save(usuario));
    }
}
