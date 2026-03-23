package back_spicytechzz.backend.repository;

import back_spicytechzz.backend.model.CarritoItem;
import back_spicytechzz.backend.model.Usuario;
import back_spicytechzz.backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarritoItemRepository extends JpaRepository<CarritoItem, Long> {

    List<CarritoItem> findByUsuario(Usuario usuario);

    Optional<CarritoItem> findByUsuarioAndProducto(Usuario usuario, Producto producto);

    void deleteByUsuario(Usuario usuario);
}
