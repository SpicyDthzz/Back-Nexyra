package com.spicytechzz.backend.features.restock.controller;

import com.spicytechzz.backend.features.restock.dto.RestockRequest;
import com.spicytechzz.backend.features.restock.service.RestockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restock")
@RequiredArgsConstructor
public class RestockController {

    private final RestockService restockService;

    @PostMapping("/registrar")
    public ResponseEntity<String> registrar(@RequestBody RestockRequest request) {
        restockService.registrar(request.getProductoId(), request.getEmail());
        return ResponseEntity.ok("Te notificaremos cuando el producto vuelva al stock.");
    }
}
