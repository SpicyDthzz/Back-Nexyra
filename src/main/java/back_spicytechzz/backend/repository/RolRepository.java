package back_spicytechzz.backend.repository;

import back_spicytechzz.backend.model.Rol;
import back_spicytechzz.backend.model.Rol.NombreRol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(NombreRol nombre);
}
