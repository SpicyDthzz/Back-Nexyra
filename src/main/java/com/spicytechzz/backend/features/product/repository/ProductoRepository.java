package com.spicytechzz.backend.features.product.repository;

import com.spicytechzz.backend.features.product.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByActivoTrue();
    long countByActivoTrue();
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
