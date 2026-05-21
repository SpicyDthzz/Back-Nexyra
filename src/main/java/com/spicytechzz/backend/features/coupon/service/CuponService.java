package com.spicytechzz.backend.features.coupon.service;

import com.spicytechzz.backend.features.coupon.model.Cupon;
import com.spicytechzz.backend.features.coupon.repository.CuponRepository;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CuponService {

    private final CuponRepository cuponRepository;

    public Cupon validar(String codigo) {
        Cupon c = cuponRepository.findByCodigo(codigo.toUpperCase().trim())
            .orElseThrow(() -> new ApiException("Cupón no válido", HttpStatus.BAD_REQUEST));
        if (!c.isActivo())
            throw new ApiException("Este cupón no está activo", HttpStatus.BAD_REQUEST);
        if (c.getFechaExpiracion() != null && c.getFechaExpiracion().isBefore(LocalDate.now()))
            throw new ApiException("Este cupón ha expirado", HttpStatus.BAD_REQUEST);
        return c;
    }

    public Optional<Cupon> buscarValido(String codigo) {
        if (codigo == null || codigo.isBlank()) return Optional.empty();
        try {
            return Optional.of(validar(codigo));
        } catch (ApiException e) {
            return Optional.empty();
        }
    }

    public List<Cupon> listar() {
        return cuponRepository.findAll();
    }

    public Cupon crear(Cupon cupon) {
        cupon.setCodigo(cupon.getCodigo().toUpperCase().trim());
        return cuponRepository.save(cupon);
    }

    public void eliminar(Long id) {
        cuponRepository.deleteById(id);
    }
}
