package com.spicytechzz.backend.features.equipment.repository;

import com.spicytechzz.backend.features.equipment.model.Intervencion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IntervencionRepository extends JpaRepository<Intervencion, Long> {
    List<Intervencion> findByEquipoIdOrderByFechaDesc(Long equipoId);
}
