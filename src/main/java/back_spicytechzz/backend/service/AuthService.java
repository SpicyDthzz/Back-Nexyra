package back_spicytechzz.backend.service;

import back_spicytechzz.backend.dto.AuthResponse;
import back_spicytechzz.backend.dto.LoginRequest;
import back_spicytechzz.backend.dto.RegisterRequest;
import back_spicytechzz.backend.model.Rol;
import back_spicytechzz.backend.model.Rol.NombreRol;
import back_spicytechzz.backend.model.Usuario;
import back_spicytechzz.backend.repository.RolRepository;
import back_spicytechzz.backend.repository.UsuarioRepository;
import back_spicytechzz.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.UUID;

import java.util.HashSet;
import java.util.Set;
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

        public AuthResponse register(RegisterRequest request) {
                if (usuarioRepository.existsByEmail(request.getEmail())) {
                        throw new RuntimeException("El email ya está registrado");
                }

                Rol rolUser = rolRepository.findByNombre(NombreRol.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Rol USER no encontrado"));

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

                return new AuthResponse(token, usuario.getId(), usuario.getNombre(), usuario.getEmail(), rolesNombres);
        }

        public AuthResponse login(LoginRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

                Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

                UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
                String token = jwtUtil.generateToken(userDetails);

                Set<String> roles = usuario.getRoles().stream()
                                .map(r -> r.getNombre().name())
                                .collect(Collectors.toSet());

                return new AuthResponse(token, usuario.getId(), usuario.getNombre(), usuario.getEmail(), roles);
        }

        public void recuperarPassword(String email) {
                // 1. Buscamos al usuario
                Usuario usuario = usuarioRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException(
                                                "No existe un usuario registrado con este correo."));

                // 2. Generamos una clave temporal (8 caracteres aleatorios)
                String nuevaPassword = UUID.randomUUID().toString().substring(0, 8);

                // 3. La encriptamos y la guardamos en la DB
                usuario.setPassword(passwordEncoder.encode(nuevaPassword));
                usuarioRepository.save(usuario);

                // 4. Enviamos el correo
                emailService.enviarCorreoRecuperacion(email, nuevaPassword);
        }
}
