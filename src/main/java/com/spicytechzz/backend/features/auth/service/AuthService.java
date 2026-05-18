package com.spicytechzz.backend.features.auth.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.spicytechzz.backend.features.auth.dto.*;
import com.spicytechzz.backend.features.auth.model.Rol;
import com.spicytechzz.backend.features.auth.model.Rol.NombreRol;
import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.RolRepository;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.security.jwt.JwtUtil;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final EmailService emailService;

    @Value("${google.client-id}")
    private String googleClientId;

    public AuthResponse googleLogin(String credential) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(credential);
            if (idToken == null) {
                throw new ApiException("Token de Google inválido", HttpStatus.UNAUTHORIZED);
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String nombre = (String) payload.get("name");

            boolean esNuevo = !usuarioRepository.existsByEmail(email);

            Usuario usuario = usuarioRepository.findByEmail(email).orElseGet(() -> {
                Rol rolUser = rolRepository.findByNombre(NombreRol.ROLE_USER)
                        .orElseThrow(() -> new ApiException("Rol USER no encontrado"));
                Usuario nuevo = new Usuario();
                nuevo.setNombre(nombre != null ? nombre : email.split("@")[0]);
                nuevo.setEmail(email);
                nuevo.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                nuevo.setRoles(new HashSet<>(Set.of(rolUser)));
                return usuarioRepository.save(nuevo);
            });

            if (esNuevo) {
                emailService.enviarBienvenida(usuario.getEmail(), usuario.getNombre());
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
            String token = jwtUtil.generateToken(userDetails);

            Set<String> roles = usuario.getRoles().stream()
                    .map(r -> r.getNombre().name())
                    .collect(Collectors.toSet());

            return new AuthResponse(token, usuario.getId(), usuario.getNombre(), usuario.getEmail(), roles);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Error al verificar token de Google: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new ApiException("El email ya está registrado", HttpStatus.CONFLICT);
        }

        Rol rolUser = rolRepository.findByNombre(NombreRol.ROLE_USER)
            .orElseThrow(() -> new ApiException("Rol USER no encontrado"));

        Set<Rol> roles = new HashSet<>();
        roles.add(rolUser);

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setTelefono(request.getTelefono());
        usuario.setRoles(roles);
        usuarioRepository.save(usuario);

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        Set<String> rolesNombres = roles.stream()
            .map(r -> r.getNombre().name())
            .collect(Collectors.toSet());

        emailService.enviarBienvenida(usuario.getEmail(), usuario.getNombre());

        return new AuthResponse(token, usuario.getId(), usuario.getNombre(), usuario.getEmail(), rolesNombres);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        Set<String> roles = usuario.getRoles().stream()
            .map(r -> r.getNombre().name())
            .collect(Collectors.toSet());

        return new AuthResponse(token, usuario.getId(), usuario.getNombre(), usuario.getEmail(), roles);
    }

    public String recuperarPassword(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new ApiException("No existe un usuario con ese email", HttpStatus.NOT_FOUND));

        String nuevaContrasena = generarContrasenaAleatoria(10);
        usuario.setPassword(passwordEncoder.encode(nuevaContrasena));
        usuarioRepository.save(usuario);

        emailService.enviarPasswordTemporal(usuario.getEmail(), usuario.getNombre(), nuevaContrasena);
        return "Se ha enviado una nueva contraseña a tu correo electrónico.";
    }

    private String generarContrasenaAleatoria(int longitud) {
        final String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(longitud);
        for (int i = 0; i < longitud; i++) {
            sb.append(caracteres.charAt(random.nextInt(caracteres.length())));
        }
        return sb.toString();
    }
}
