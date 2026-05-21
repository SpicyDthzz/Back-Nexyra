package com.spicytechzz.backend.features.coupon.controller;

import com.spicytechzz.backend.features.coupon.model.Cupon;
import com.spicytechzz.backend.features.coupon.service.CuponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class CuponController {

    private final CuponService cuponService;

    @PostMapping("/api/cupones/validar")
    public ResponseEntity<?> validar(@RequestBody Map<String, String> body) {
        Cupon c = cuponService.validar(body.get("codigo"));
        return ResponseEntity.ok(Map.of(
            "codigo", c.getCodigo(),
            "descuentoPorcentaje", c.getDescuentoPorcentaje()
        ));
    }

    @GetMapping("/api/admin/cupones")
    public ResponseEntity<?> listar() {
        return ResponseEntity.ok(cuponService.listar());
    }

    @PostMapping("/api/admin/cupones")
    public ResponseEntity<?> crear(@RequestBody Cupon cupon) {
        return ResponseEntity.ok(cuponService.crear(cupon));
    }

    @DeleteMapping("/api/admin/cupones/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        cuponService.eliminar(id);
        return ResponseEntity.ok(Map.of("mensaje", "Cupón eliminado"));
    }
}
