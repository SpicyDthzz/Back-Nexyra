package com.spicytechzz.backend.features.payment.controller;

import com.spicytechzz.backend.features.payment.dto.PagoRequest;
import com.spicytechzz.backend.features.payment.dto.PagoResponse;
import com.spicytechzz.backend.features.payment.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @PostMapping("/procesar")
    public ResponseEntity<PagoResponse> procesar(
            @RequestBody PagoRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(pagoService.procesarPago(request));
    }
}
