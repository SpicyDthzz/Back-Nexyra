package com.spicytechzz.backend.features.address.controller;

import com.spicytechzz.backend.features.address.dto.DireccionRequest;
import com.spicytechzz.backend.features.address.dto.DireccionResponse;
import com.spicytechzz.backend.features.address.service.DireccionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/direcciones")
@RequiredArgsConstructor
public class DireccionController {

    private final DireccionService direccionService;

    @GetMapping
    public ResponseEntity<List<DireccionResponse>> listar(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(direccionService.listar(user.getUsername()));
    }

    @PostMapping
    public ResponseEntity<DireccionResponse> crear(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody DireccionRequest req) {
        return ResponseEntity.ok(direccionService.crear(user.getUsername(), req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DireccionResponse> actualizar(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @RequestBody DireccionRequest req) {
        return ResponseEntity.ok(direccionService.actualizar(user.getUsername(), id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        direccionService.eliminar(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/principal")
    public ResponseEntity<List<DireccionResponse>> setPrincipal(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        return ResponseEntity.ok(direccionService.setPrincipal(user.getUsername(), id));
    }
}
