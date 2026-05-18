package com.spicytechzz.backend.features.pc_custom.controller;

import com.spicytechzz.backend.features.pc_custom.dto.PcCustomRequest;
import com.spicytechzz.backend.features.pc_custom.dto.PcCustomResponse;
import com.spicytechzz.backend.features.pc_custom.service.PcCustomService;
import com.spicytechzz.backend.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pc-custom")
@RequiredArgsConstructor
public class PcCustomController {

    private final PcCustomService pcCustomService;

    @PostMapping
    public ResponseEntity<ApiResponse<PcCustomResponse>> crear(@Valid @RequestBody PcCustomRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Solicitud enviada correctamente", pcCustomService.crear(request)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PcCustomResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(pcCustomService.getAll()));
    }

    @GetMapping("/pendientes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<PcCustomResponse>>> getPendientes() {
        return ResponseEntity.ok(ApiResponse.ok(pcCustomService.getPendientes()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PcCustomResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(pcCustomService.getById(id)));
    }

    @PatchMapping("/{id}/gestionar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PcCustomResponse>> marcarGestionada(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Solicitud marcada como gestionada", pcCustomService.marcarGestionada(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Long id) {
        pcCustomService.eliminar(id);
        return ResponseEntity.ok(ApiResponse.ok("Solicitud eliminada", null));
    }
}
