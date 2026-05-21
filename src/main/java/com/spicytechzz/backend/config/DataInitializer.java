package com.spicytechzz.backend.config;

import com.spicytechzz.backend.features.auth.model.Rol;
import com.spicytechzz.backend.features.auth.model.Rol.NombreRol;
import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.RolRepository;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email:admin@spicytechzz.cl}")
    private String adminEmail;

    @Value("${admin.password:Admin1234!}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        Rol roleUser = rolRepository.findByNombre(NombreRol.ROLE_USER)
                .orElseGet(() -> rolRepository.save(new Rol(null, NombreRol.ROLE_USER)));

        Rol roleAdmin = rolRepository.findByNombre(NombreRol.ROLE_ADMIN)
                .orElseGet(() -> rolRepository.save(new Rol(null, NombreRol.ROLE_ADMIN)));

        if (usuarioRepository.findByEmail(adminEmail).isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setActivo(true);
            admin.setRoles(Set.of(roleAdmin, roleUser));
            usuarioRepository.save(admin);
        }
    }
}
