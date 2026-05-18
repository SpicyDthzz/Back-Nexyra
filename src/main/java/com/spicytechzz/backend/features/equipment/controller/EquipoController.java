package com.spicytechzz.backend.features.equipment.controller;

import com.spicytechzz.backend.features.equipment.dto.EquipoRequest;
import com.spicytechzz.backend.features.equipment.dto.EquipoResponse;
import com.spicytechzz.backend.features.equipment.dto.IntervencionRequest;
import com.spicytechzz.backend.features.equipment.dto.IntervencionResponse;
import com.spicytechzz.backend.features.equipment.service.EquipoService;
import com.spicytechzz.backend.shared.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipos")
@RequiredArgsConstructor
public class EquipoController {

    private final EquipoService equipoService;

    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<ApiResponse<EquipoResponse>> getByCodigoUnico(@PathVariable String codigo) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.getByCodigoUnico(codigo)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<EquipoResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.getAll()));
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<EquipoResponse>>> getByUsuarioId(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.getByUsuarioId(usuarioId)));
    }

    @GetMapping("/mis-equipos")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<EquipoResponse>>> getMisEquipos(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.getByUsuarioEmail(userDetails.getUsername())));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<EquipoResponse>> create(@RequestBody EquipoRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<EquipoResponse>> update(
            @PathVariable Long id,
            @RequestBody EquipoRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.update(id, request)));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<EquipoResponse>> updateEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.updateEstado(id, body.get("estado"))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        equipoService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Equipo eliminado", null));
    }

    @GetMapping("/{equipoId}/intervenciones")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<IntervencionResponse>>> getIntervenciones(@PathVariable Long equipoId) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.getIntervenciones(equipoId)));
    }

    @PostMapping("/{equipoId}/intervenciones")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<IntervencionResponse>> addIntervencion(
            @PathVariable Long equipoId,
            @RequestBody IntervencionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.addIntervencion(equipoId, request)));
    }

    @PutMapping("/intervenciones/{intervencionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<IntervencionResponse>> updateIntervencion(
            @PathVariable Long intervencionId,
            @RequestBody IntervencionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(equipoService.updateIntervencion(intervencionId, request)));
    }

    @DeleteMapping("/intervenciones/{intervencionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteIntervencion(@PathVariable Long intervencionId) {
        equipoService.deleteIntervencion(intervencionId);
        return ResponseEntity.ok(ApiResponse.ok("Intervención eliminada", null));
    }
}
