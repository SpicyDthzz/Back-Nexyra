package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.AuthResponse;
import back_spicytechzz.backend.dto.LoginRequest;
import back_spicytechzz.backend.dto.RegisterRequest;
import back_spicytechzz.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
    // Dentro de la clase AuthController...

    @PostMapping("/recuperar-password")
    public ResponseEntity<?> recuperarPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (email == null || email.isEmpty()) {
            return ResponseEntity.badRequest().body("El email es obligatorio");
        }
        authService.recuperarPassword(email);
        return ResponseEntity.ok("Si el correo existe, se ha enviado una nueva clave.");
    }
}
