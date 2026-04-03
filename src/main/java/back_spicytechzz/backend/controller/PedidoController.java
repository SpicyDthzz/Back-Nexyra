package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.PedidoResponse;
import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.repository.PedidoRepository;
import back_spicytechzz.backend.service.PedidoService;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private PedidoRepository pedidoRepository; // Esto le dice a Spring que traiga el repositorio
    private final PedidoService pedidoService;

    // ─── Confirmar compra ───
    @PostMapping("/confirmar")
    public ResponseEntity<PedidoResponse> confirmar(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                pedidoService.confirmarPedido(userDetails.getUsername()));
    }

    // ─── Historial del usuario ───
    @GetMapping("/mis-pedidos")
    public ResponseEntity<List<PedidoResponse>> misPedidos(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                pedidoService.getMisPedidos(userDetails.getUsername()));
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
                pedidoService.updateEstado(id, body.get("estado")));
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String nuevoEstadoStr = body.get("estado");

        try {
            Pedido.EstadoPedido estadoEnum = Pedido.EstadoPedido.valueOf(nuevoEstadoStr.toUpperCase());
            return pedidoRepository.findById(id)
                    .map(p -> {
                        // 2. Ahora sí, pasamos el Enum al setter
                        p.setEstado(estadoEnum);
                        pedidoRepository.save(p);
                        return ResponseEntity.ok(Map.of("message", "Estado actualizado a " + estadoEnum));
                    })
                    .orElse(ResponseEntity.notFound().build());

        } catch (IllegalArgumentException e) {
            // Si el estado que mandas no existe en el Enum, devolvemos un error 400
            return ResponseEntity.badRequest().body(Map.of("error", "El estado '" + nuevoEstadoStr + "' no es válido"));
        }
    }
}
