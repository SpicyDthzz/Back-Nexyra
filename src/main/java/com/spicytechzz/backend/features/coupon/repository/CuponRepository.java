package com.spicytechzz.backend.features.coupon.repository;

import com.spicytechzz.backend.features.coupon.model.Cupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CuponRepository extends JpaRepository<Cupon, Long> {
    Optional<Cupon> findByCodigo(String codigo);
}
