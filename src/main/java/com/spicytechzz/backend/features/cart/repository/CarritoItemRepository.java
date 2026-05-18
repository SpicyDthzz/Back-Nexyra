package com.spicytechzz.backend.features.cart.repository;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.cart.model.CarritoItem;
import com.spicytechzz.backend.features.product.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarritoItemRepository extends JpaRepository<CarritoItem, Long> {
    List<CarritoItem> findByUsuario(Usuario usuario);
    Optional<CarritoItem> findByUsuarioAndProducto(Usuario usuario, Producto producto);
    void deleteByUsuario(Usuario usuario);
}
