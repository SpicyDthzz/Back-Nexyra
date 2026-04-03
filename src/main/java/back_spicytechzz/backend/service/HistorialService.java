package back_spicytechzz.backend.service;

import back_spicytechzz.backend.model.Equipo;
import back_spicytechzz.backend.model.Intervencion;
import back_spicytechzz.backend.repository.EquipoRepository;
import back_spicytechzz.backend.repository.IntervencionRepository;
import back_spicytechzz.backend.repository.UsuarioRepository; // Necesitamos esto
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HistorialService {

    @Autowired
    private EquipoRepository equipoRepo;

    @Autowired
    private IntervencionRepository intervencionRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Transactional
    public Equipo registrarEquipo(Equipo equipo, String emailUsuario) {
        // Buscamos al usuario por email para asignarlo al equipo
        return usuarioRepo.findByEmail(emailUsuario).map(usuario -> {
            equipo.setUsuario(usuario);
            equipo.setFechaRegistro(LocalDateTime.now());
            return equipoRepo.save(equipo);
        }).orElseThrow(() -> new RuntimeException("Usuario no encontrado con email: " + emailUsuario));
    }

    @Transactional
    public Intervencion agregarIntervencion(Long equipoId, Intervencion intervencion) {
        return equipoRepo.findById(equipoId).map(equipo -> {
            intervencion.setEquipo(equipo);

            // Si no viene fecha, usamos la actual
            if (intervencion.getFecha() == null) {
                intervencion.setFecha(LocalDateTime.now());
            }

            // Lógica Pro: Garantía legal de 6 meses (Chile)
            intervencion.setGarantiaHasta(intervencion.getFecha().plusMonths(6));

            return intervencionRepo.save(intervencion);
        }).orElseThrow(() -> new RuntimeException("Equipo no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Equipo> obtenerEquiposPorUsuario(Long usuarioId) {
        return equipoRepo.findByUsuarioId(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Intervencion> obtenerHistorialEquipo(Long equipoId) {
        return intervencionRepo.findByEquipoIdOrderByFechaDesc(equipoId);
    }
}