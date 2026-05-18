package com.spicytechzz.backend.config;

import com.spicytechzz.backend.features.auth.model.Rol;
import com.spicytechzz.backend.features.auth.model.Rol.NombreRol;
import com.spicytechzz.backend.features.auth.repository.RolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;

    @Override
    public void run(String... args) {
        if (rolRepository.findByNombre(NombreRol.ROLE_USER).isEmpty()) {
            rolRepository.save(new Rol(null, NombreRol.ROLE_USER));
        }
        if (rolRepository.findByNombre(NombreRol.ROLE_ADMIN).isEmpty()) {
            rolRepository.save(new Rol(null, NombreRol.ROLE_ADMIN));
        }
    }
}
