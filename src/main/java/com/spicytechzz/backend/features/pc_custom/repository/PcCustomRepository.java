package com.spicytechzz.backend.features.pc_custom.repository;

import com.spicytechzz.backend.features.pc_custom.model.PcCustomSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PcCustomRepository extends JpaRepository<PcCustomSolicitud, Long> {
    List<PcCustomSolicitud> findAllByOrderByFechaSolicitudDesc();
    List<PcCustomSolicitud> findByGestionadaFalse();
}
