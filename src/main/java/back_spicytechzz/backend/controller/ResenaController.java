package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.ResenaRequest;
import back_spicytechzz.backend.dto.ResenaResponse;
import back_spicytechzz.backend.security.JwtUtil;
import back_spicytechzz.backend.service.ResenaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resenas")
@RequiredArgsConstructor
public class ResenaController {

    private final ResenaService resenaService;
    private final JwtUtil jwtUtil;

    // Endpoint PÚBLICO: Cualquier persona puede ver las reseñas
    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<ResenaResponse>> obtenerResenas(@PathVariable Long productoId) {
        return ResponseEntity.ok(resenaService.obtenerResenasPorProducto(productoId));
    }

    // Endpoint PRIVADO: Solo usuarios logueados pueden crear reseñas
    @PostMapping
    public ResponseEntity<ResenaResponse> crearResena(
            @RequestHeader("Authorization") String token,
            @RequestBody ResenaRequest request) {

        // Limpiamos el "Bearer " del token para extraer el email
        String email = jwtUtil.extractEmail(token.substring(7));
        return ResponseEntity.ok(resenaService.crearResena(email, request));
    }
}