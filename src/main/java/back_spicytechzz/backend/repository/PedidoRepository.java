package back_spicytechzz.backend.repository;

import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioOrderByFechaPedidoDesc(Usuario usuario);

    List<Pedido> findAllByOrderByFechaPedidoDesc();
}
