package com.spicytechzz.backend.features.contacto.controller;

import com.spicytechzz.backend.features.contacto.dto.ContactoRequest;
import com.spicytechzz.backend.features.contacto.dto.ContactoResponse;
import com.spicytechzz.backend.features.contacto.dto.ResponderContactoRequest;
import com.spicytechzz.backend.features.contacto.dto.SeguimientoResponse;
import com.spicytechzz.backend.features.contacto.service.ContactoService;
import com.spicytechzz.backend.shared.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/contacto")
@RequiredArgsConstructor
public class ContactoController {

    private final ContactoService contactoService;

    @PostMapping
    public ResponseEntity<ApiResponse<ContactoResponse>> enviar(@RequestBody ContactoRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(contactoService.crear(req)));
    }

    @GetMapping("/seguimiento")
    public ResponseEntity<ApiResponse<SeguimientoResponse>> seguimiento(
            @RequestParam String ticket,
            @RequestParam String email) {
        return ResponseEntity.ok(ApiResponse.ok(contactoService.buscarSeguimiento(ticket, email)));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ContactoResponse>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(contactoService.listarTodos()));
    }

    @GetMapping("/admin/nuevos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Long>> nuevos() {
        return ResponseEntity.ok(ApiResponse.ok(contactoService.contarNuevos()));
    }

    @PatchMapping("/admin/{id}/visto")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ContactoResponse>> marcarVisto(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(contactoService.marcarVisto(id)));
    }

    @PostMapping("/admin/{id}/responder")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ContactoResponse>> responder(
            @PathVariable Long id,
            @RequestBody ResponderContactoRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(contactoService.responder(id, req.getRespuesta())));
    }

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        contactoService.eliminar(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
