package com.spicytechzz.backend.features.review.repository;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.product.model.Producto;
import com.spicytechzz.backend.features.review.model.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByProductoIdAndVisibleTrueOrderByFechaCreacionDesc(Long productoId);
    boolean existsByUsuarioAndProducto(Usuario usuario, Producto producto);
}
