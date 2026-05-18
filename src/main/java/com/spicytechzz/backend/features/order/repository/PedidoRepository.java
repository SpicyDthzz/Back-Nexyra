package com.spicytechzz.backend.features.order.repository;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.order.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioOrderByFechaPedidoDesc(Usuario usuario);
    List<Pedido> findAllByOrderByFechaPedidoDesc();
    Optional<Pedido> findByIdAndCorreoInvitado(Long id, String correoInvitado);
    long countByUsuario(Usuario usuario);
}
