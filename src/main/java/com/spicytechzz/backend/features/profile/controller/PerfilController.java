package com.spicytechzz.backend.features.profile.controller;

import com.spicytechzz.backend.features.auth.dto.CambiarPasswordRequest;
import com.spicytechzz.backend.features.profile.dto.PerfilRequest;
import com.spicytechzz.backend.features.profile.dto.UsuarioResponse;
import com.spicytechzz.backend.features.profile.service.PerfilService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final PerfilService perfilService;

    @GetMapping
    public ResponseEntity<UsuarioResponse> getPerfil(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(perfilService.getPerfil(userDetails.getUsername()));
    }

    @PutMapping
    public ResponseEntity<UsuarioResponse> updatePerfil(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody PerfilRequest request) {
        return ResponseEntity.ok(perfilService.updatePerfil(userDetails.getUsername(), request));
    }

    @PatchMapping("/cambiar-password")
    public ResponseEntity<String> cambiarPassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CambiarPasswordRequest request) {
        perfilService.cambiarPassword(userDetails.getUsername(), request);
        return ResponseEntity.ok("Contraseña actualizada");
    }

    @DeleteMapping
    public ResponseEntity<String> eliminarCuenta(@AuthenticationPrincipal UserDetails userDetails) {
        perfilService.eliminarCuenta(userDetails.getUsername());
        return ResponseEntity.ok("Cuenta eliminada");
    }
}
