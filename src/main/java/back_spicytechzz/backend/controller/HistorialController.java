package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.model.Equipo;
import back_spicytechzz.backend.model.Intervencion;
import back_spicytechzz.backend.service.HistorialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize; // Para seguridad
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/historial")
@CrossOrigin(origins = "*")
public class HistorialController {

    @Autowired
    private HistorialService historialService;

    // Solo ADMIN puede registrar equipos para un usuario
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/registrar-equipo")
    public Equipo registrarEquipo(@RequestBody Equipo equipo, @RequestParam String email) {
        return historialService.registrarEquipo(equipo, email);
    }

    // Solo ADMIN agrega intervenciones
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/equipo/{equipoId}/intervencion")
    public Intervencion agregarIntervencion(@PathVariable Long equipoId, @RequestBody Intervencion intervencion) {
        return historialService.agregarIntervencion(equipoId, intervencion);
    }

    // El usuario ve sus propios equipos
    @GetMapping("/mis-equipos/{usuarioId}")
    public List<Equipo> getMisEquipos(@PathVariable Long usuarioId) {
        return historialService.obtenerEquiposPorUsuario(usuarioId);
    }

    // Ver el historial detallado de un equipo específico
    @GetMapping("/equipo/{equipoId}/detalles")
    public List<Intervencion> getDetallesEquipo(@PathVariable Long equipoId) {
        return historialService.obtenerHistorialEquipo(equipoId);
    }
}