package com.spicytechzz.backend.features.auth.repository;

import com.spicytechzz.backend.features.auth.model.Rol;
import com.spicytechzz.backend.features.auth.model.Rol.NombreRol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(NombreRol nombre);
}
