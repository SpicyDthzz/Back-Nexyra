package back_spicytechzz.backend.repository;

import back_spicytechzz.backend.model.Intervencion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IntervencionRepository extends JpaRepository<Intervencion, Long> {
    List<Intervencion> findByEquipoIdOrderByFechaDesc(Long equipoId);
}