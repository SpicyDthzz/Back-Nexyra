package com.spicytechzz.backend.features.restock.service;

import com.spicytechzz.backend.features.auth.service.EmailService;
import com.spicytechzz.backend.features.product.model.Producto;
import com.spicytechzz.backend.features.product.repository.ProductoRepository;
import com.spicytechzz.backend.features.restock.model.RestockNotificacion;
import com.spicytechzz.backend.features.restock.repository.RestockNotificacionRepository;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RestockService {

    private final RestockNotificacionRepository restockRepo;
    private final ProductoRepository productoRepository;
    private final EmailService emailService;

    public void registrar(Long productoId, String email) {
        Producto producto = productoRepository.findById(productoId)
            .orElseThrow(() -> new ApiException("Producto no encontrado", HttpStatus.NOT_FOUND));

        if (producto.getStock() > 0) {
            throw new ApiException("El producto ya tiene stock disponible", HttpStatus.BAD_REQUEST);
        }

        if (restockRepo.existsByProductoAndEmail(producto, email.trim().toLowerCase())) {
            throw new ApiException("Ya estás registrado para recibir la notificación de este producto", HttpStatus.CONFLICT);
        }

        RestockNotificacion notif = new RestockNotificacion();
        notif.setProducto(producto);
        notif.setEmail(email.trim().toLowerCase());
        restockRepo.save(notif);
    }

    @Transactional
    public void notificarYLimpiar(Producto producto) {
        List<RestockNotificacion> notifs = restockRepo.findByProducto(producto);
        if (notifs.isEmpty()) return;

        for (RestockNotificacion notif : notifs) {
            emailService.enviarRestockDisponible(notif.getEmail(), producto.getNombre(), producto.getPrecio());
        }

        restockRepo.deleteByProducto(producto);
    }
}
