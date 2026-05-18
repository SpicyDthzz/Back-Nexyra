package com.spicytechzz.backend.features.address.repository;

import com.spicytechzz.backend.features.address.model.Direccion;
import com.spicytechzz.backend.features.auth.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DireccionRepository extends JpaRepository<Direccion, Long> {
    List<Direccion> findByUsuarioOrderByEsPrincipalDescFechaCreacionAsc(Usuario usuario);
    Optional<Direccion> findByUsuarioAndEsPrincipalTrue(Usuario usuario);
    boolean existsByUsuarioAndId(Usuario usuario, Long id);
}
