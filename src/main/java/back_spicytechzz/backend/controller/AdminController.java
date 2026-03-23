package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.UsuarioResponse;
import back_spicytechzz.backend.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UsuarioService usuarioService;

    // ─── GET todos los usuarios ───
    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponse>> getAllUsuarios() {
        return ResponseEntity.ok(usuarioService.getAllUsuarios());
    }

    // ─── GET usuario por ID ───
    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> getUsuario(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.getUsuarioById(id));
    }

    // ─── PUT actualizar usuario ───
    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponse> updateUsuario(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(
                usuarioService.updateUsuario(id, body.get("nombre"), body.get("telefono"))
        );
    }

    // ─── PATCH activar/desactivar usuario ───
    @PatchMapping("/usuarios/{id}/toggle")
    public ResponseEntity<String> toggleActivo(@PathVariable Long id) {
        usuarioService.toggleActivo(id);
        return ResponseEntity.ok("Estado del usuario actualizado");
    }

    // ─── DELETE eliminar usuario ───
    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<String> deleteUsuario(@PathVariable Long id) {
        usuarioService.deleteUsuario(id);
        return ResponseEntity.ok("Usuario eliminado correctamente");
    }
}
