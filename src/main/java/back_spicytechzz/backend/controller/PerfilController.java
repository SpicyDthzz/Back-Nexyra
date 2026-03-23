package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.CambiarPasswordRequest;
import back_spicytechzz.backend.dto.PerfilRequest;
import back_spicytechzz.backend.dto.UsuarioResponse;
import back_spicytechzz.backend.service.PerfilService;
import jakarta.validation.Valid;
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

    // ─── Ver perfil ───
    @GetMapping
    public ResponseEntity<UsuarioResponse> getPerfil(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                perfilService.getPerfil(userDetails.getUsername())
        );
    }

    // ─── Actualizar perfil ───
    @PutMapping
    public ResponseEntity<UsuarioResponse> updatePerfil(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PerfilRequest request) {
        return ResponseEntity.ok(
                perfilService.updatePerfil(userDetails.getUsername(), request)
        );
    }

    // ─── Cambiar contraseña ───
    @PatchMapping("/password")
    public ResponseEntity<String> cambiarPassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CambiarPasswordRequest request) {
        perfilService.cambiarPassword(userDetails.getUsername(), request);
        return ResponseEntity.ok("Contraseña actualizada correctamente");
    }

    // ─── Eliminar cuenta ───
    @DeleteMapping
    public ResponseEntity<String> eliminarCuenta(
            @AuthenticationPrincipal UserDetails userDetails) {
        perfilService.eliminarCuenta(userDetails.getUsername());
        return ResponseEntity.ok("Cuenta eliminada correctamente");
    }
}
