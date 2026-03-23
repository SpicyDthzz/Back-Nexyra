package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.CarritoResponse;
import back_spicytechzz.backend.service.CarritoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    // ─── Ver carrito ───
    @GetMapping
    public ResponseEntity<CarritoResponse> getCarrito(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(carritoService.getCarrito(userDetails.getUsername()));
    }

    // ─── Agregar producto ───
    @PostMapping("/agregar")
    public ResponseEntity<CarritoResponse> agregar(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Integer> body) {
        Long productoId = body.get("productoId").longValue();
        Integer cantidad = body.getOrDefault("cantidad", 1);
        return ResponseEntity.ok(
                carritoService.agregarItem(userDetails.getUsername(), productoId, cantidad)
        );
    }

    // ─── Actualizar cantidad ───
    @PutMapping("/{itemId}")
    public ResponseEntity<CarritoResponse> actualizar(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId,
            @RequestBody Map<String, Integer> body) {
        Integer cantidad = body.get("cantidad");
        return ResponseEntity.ok(
                carritoService.actualizarCantidad(userDetails.getUsername(), itemId, cantidad)
        );
    }

    // ─── Eliminar item ───
    @DeleteMapping("/{itemId}")
    public ResponseEntity<CarritoResponse> eliminar(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(
                carritoService.eliminarItem(userDetails.getUsername(), itemId)
        );
    }

    // ─── Vaciar carrito ───
    @DeleteMapping("/vaciar")
    public ResponseEntity<String> vaciar(
            @AuthenticationPrincipal UserDetails userDetails) {
        carritoService.vaciarCarrito(userDetails.getUsername());
        return ResponseEntity.ok("Carrito vaciado");
    }
}
