package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.PedidoResponse;
import back_spicytechzz.backend.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    // ─── Confirmar compra ───
    @PostMapping("/confirmar")
    public ResponseEntity<PedidoResponse> confirmar(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                pedidoService.confirmarPedido(userDetails.getUsername())
        );
    }

    // ─── Historial del usuario ───
    @GetMapping("/mis-pedidos")
    public ResponseEntity<List<PedidoResponse>> misPedidos(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                pedidoService.getMisPedidos(userDetails.getUsername())
        );
    }

    // ─── Todos los pedidos (admin) ───
    @GetMapping("/admin/todos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PedidoResponse>> todos() {
        return ResponseEntity.ok(pedidoService.getTodosPedidos());
    }

    // ─── Actualizar estado (admin) ───
    @PatchMapping("/admin/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PedidoResponse> updateEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(
                pedidoService.updateEstado(id, body.get("estado"))
        );
    }
}
