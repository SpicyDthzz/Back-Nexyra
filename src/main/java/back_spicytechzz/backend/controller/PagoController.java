package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.PagoRequest;
import back_spicytechzz.backend.dto.PagoResponse;
import back_spicytechzz.backend.service.PagoService;
import jakarta.validation.Valid;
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
    public ResponseEntity<PagoResponse> procesarPago(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PagoRequest request) {
        return ResponseEntity.ok(pagoService.procesarPago(userDetails.getUsername(), request));
    }
}