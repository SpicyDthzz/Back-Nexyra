package com.spicytechzz.backend.features.refund.controller;

import com.spicytechzz.backend.features.refund.model.Devolucion;
import com.spicytechzz.backend.features.refund.service.DevolucionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class DevolucionController {

    private final DevolucionService devolucionService;

    @PostMapping("/api/devoluciones")
    public ResponseEntity<?> solicitar(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long pedidoId = Long.valueOf(body.get("pedidoId").toString());
        String motivo = body.get("motivo").toString();
        Devolucion dev = devolucionService.solicitar(pedidoId, motivo, userDetails.getUsername());
        return ResponseEntity.ok(toDto(dev));
    }

    @GetMapping("/api/devoluciones/mis-devoluciones")
    public ResponseEntity<?> misDevoluciones(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
            devolucionService.getMisDevoluciones(userDetails.getUsername())
                .stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    @GetMapping("/api/admin/devoluciones")
    public ResponseEntity<?> todas() {
        return ResponseEntity.ok(
            devolucionService.getTodas().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    @PatchMapping("/api/admin/devoluciones/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Devolucion dev = devolucionService.actualizarEstado(id, body.get("estado"), body.get("adminNota"));
        return ResponseEntity.ok(toDto(dev));
    }

    private Map<String, Object> toDto(Devolucion d) {
        return Map.of(
            "id", d.getId(),
            "pedidoId", d.getPedido().getId(),
            "numeroPedido", d.getPedido().getNumeroPedido() != null ? d.getPedido().getNumeroPedido() : d.getPedido().getId(),
            "clienteNombre", d.getPedido().getUsuario() != null ? d.getPedido().getUsuario().getNombre() : "—",
            "clienteEmail", d.getPedido().getUsuario() != null ? d.getPedido().getUsuario().getEmail() : "—",
            "motivo", d.getMotivo(),
            "estado", d.getEstado().name(),
            "fechaSolicitud", d.getFechaSolicitud().toString(),
            "adminNota", d.getAdminNota() != null ? d.getAdminNota() : ""
        );
    }
}
