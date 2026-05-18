package com.spicytechzz.backend.features.admin.controller;

import com.spicytechzz.backend.features.admin.dto.AdminResumenResponse;
import com.spicytechzz.backend.features.admin.dto.CambiarRolRequest;
import com.spicytechzz.backend.features.admin.dto.UpdateUsuarioRequest;
import com.spicytechzz.backend.features.admin.service.AdminService;
import com.spicytechzz.backend.features.profile.dto.UsuarioResponse;
import com.spicytechzz.backend.shared.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/resumen")
    public ResponseEntity<ApiResponse<AdminResumenResponse>> getResumen() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getResumen()));
    }

    @GetMapping("/usuarios")
    public ResponseEntity<ApiResponse<List<UsuarioResponse>>> getUsuarios(
            @RequestParam(required = false) String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            return ResponseEntity.ok(ApiResponse.ok(adminService.buscarUsuarios(nombre)));
        }
        return ResponseEntity.ok(ApiResponse.ok(adminService.getUsuarios()));
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<ApiResponse<UsuarioResponse>> actualizarUsuario(
            @PathVariable Long id,
            @RequestBody UpdateUsuarioRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.actualizarUsuario(id, req)));
    }

    @PatchMapping("/usuarios/{id}/toggle-activo")
    public ResponseEntity<ApiResponse<UsuarioResponse>> toggleActivo(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.toggleActivo(id)));
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarUsuario(@PathVariable Long id) {
        adminService.eliminarUsuario(id);
        return ResponseEntity.ok(ApiResponse.ok("Usuario eliminado", null));
    }

    @PatchMapping("/usuarios/{id}/rol")
    public ResponseEntity<ApiResponse<UsuarioResponse>> cambiarRol(
            @PathVariable Long id,
            @RequestBody CambiarRolRequest req,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.cambiarRol(id, req.getPasswordAdmin(), userDetails.getUsername())));
    }
}
