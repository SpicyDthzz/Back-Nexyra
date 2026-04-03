package back_spicytechzz.backend.repository;

import back_spicytechzz.backend.model.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    List<Equipo> findByUsuarioId(Long usuarioId);

    // Pro: Buscar equipo por número de serie
    Optional<Equipo> findBySerie(String serie);

    // Pro: Listar equipos de un usuario buscando por su email (útil para el Admin)
    List<Equipo> findByUsuarioEmail(String email);
}