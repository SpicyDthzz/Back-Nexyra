package com.spicytechzz.backend.features.restock.repository;

import com.spicytechzz.backend.features.product.model.Producto;
import com.spicytechzz.backend.features.restock.model.RestockNotificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestockNotificacionRepository extends JpaRepository<RestockNotificacion, Long> {
    List<RestockNotificacion> findByProducto(Producto producto);
    boolean existsByProductoAndEmail(Producto producto, String email);
    void deleteByProducto(Producto producto);
}
