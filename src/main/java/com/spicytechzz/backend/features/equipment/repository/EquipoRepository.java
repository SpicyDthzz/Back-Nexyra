package com.spicytechzz.backend.features.equipment.repository;

import com.spicytechzz.backend.features.equipment.model.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    List<Equipo> findByUsuarioId(Long usuarioId);
    List<Equipo> findByUsuarioEmail(String email);
    Optional<Equipo> findByCodigoUnico(String codigoUnico);
    Optional<Equipo> findBySerie(String serie);
}
