package com.spicytechzz.backend.features.review.controller;

import com.spicytechzz.backend.features.review.dto.ResenaRequest;
import com.spicytechzz.backend.features.review.dto.ResenaResponse;
import com.spicytechzz.backend.features.review.service.ResenaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resenas")
@RequiredArgsConstructor
public class ResenaController {

    private final ResenaService resenaService;

    @GetMapping("/producto/{productoId}")
    public ResponseEntity<List<ResenaResponse>> getResenas(@PathVariable Long productoId) {
        return ResponseEntity.ok(resenaService.getResenasPorProducto(productoId));
    }

    @PostMapping
    public ResponseEntity<ResenaResponse> crear(
            @Valid @RequestBody ResenaRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(resenaService.crearResena(request, userDetails.getUsername()));
    }

    @PatchMapping("/admin/{id}/toggle-visibilidad")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> toggleVisibilidad(@PathVariable Long id) {
        resenaService.toggleVisibilidad(id);
        return ResponseEntity.ok("Visibilidad actualizada");
    }
}
