package com.spicytechzz.backend.features.refund.repository;

import com.spicytechzz.backend.features.refund.model.Devolucion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DevolucionRepository extends JpaRepository<Devolucion, Long> {
    List<Devolucion> findByPedidoUsuarioEmailOrderByFechaSolicitudDesc(String email);
    List<Devolucion> findAllByOrderByFechaSolicitudDesc();
    Optional<Devolucion> findByPedidoId(Long pedidoId);
}
