package back_spicytechzz.backend.repository;

import back_spicytechzz.backend.model.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {

    // Para mostrar todas las reseñas de un producto de la más nueva a la más vieja
    List<Resena> findByProductoIdOrderByFechaCreacionDesc(Long productoId);

    // Para verificar si un usuario ya dejó una reseña en un producto específico
    Optional<Resena> findByUsuarioIdAndProductoId(Long usuarioId, Long productoId);
}