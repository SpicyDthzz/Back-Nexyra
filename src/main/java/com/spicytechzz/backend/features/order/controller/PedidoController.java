package com.spicytechzz.backend.features.order.controller;

import com.spicytechzz.backend.features.order.dto.PedidoRequest;
import com.spicytechzz.backend.features.order.dto.PedidoResponse;
import com.spicytechzz.backend.features.order.service.PedidoService;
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

    @PostMapping("/confirmar")
    public ResponseEntity<PedidoResponse> confirmar(
            @RequestBody PedidoRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        String email = (userDetails != null) ? userDetails.getUsername() : null;
        return ResponseEntity.ok(pedidoService.confirmarPedido(request, email));
    }

    @GetMapping("/mis-pedidos")
    public ResponseEntity<List<PedidoResponse>> misPedidos(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(pedidoService.getMisPedidos(userDetails.getUsername()));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelar(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(pedidoService.cancelarPorUsuario(id, userDetails.getUsername()));
    }

    @GetMapping("/publico/{id}")
    public ResponseEntity<PedidoResponse> getPedidoPublico(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.getPedidoPublico(id));
    }

    @GetMapping("/invitado/{id}")
    public ResponseEntity<PedidoResponse> getPedidoInvitado(
            @PathVariable Long id,
            @RequestParam String correo) {
        return ResponseEntity.ok(pedidoService.getPedidoInvitado(id, correo));
    }

    @GetMapping("/admin/todos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PedidoResponse>> todos() {
        return ResponseEntity.ok(pedidoService.getTodosPedidos());
    }

    @PatchMapping("/admin/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PedidoResponse> updateEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(pedidoService.updateEstado(id, body.get("estado")));
    }
}
