package com.spicytechzz.backend.features.cart.service;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.features.cart.dto.CarritoItemResponse;
import com.spicytechzz.backend.features.cart.dto.CarritoResponse;
import com.spicytechzz.backend.features.cart.model.CarritoItem;
import com.spicytechzz.backend.features.cart.repository.CarritoItemRepository;
import com.spicytechzz.backend.features.product.model.Producto;
import com.spicytechzz.backend.features.product.repository.ProductoRepository;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoItemRepository carritoItemRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public CarritoResponse getCarrito(String email) {
        Usuario usuario = getUsuario(email);
        List<CarritoItemResponse> items = carritoItemRepository.findByUsuario(usuario)
            .stream()
            .map(CarritoItemResponse::fromCarritoItem)
            .collect(Collectors.toList());
        return new CarritoResponse(items);
    }

    @Transactional
    public CarritoResponse agregarItem(String email, Long productoId, Integer cantidad) {
        Usuario usuario = getUsuario(email);
        Producto producto = productoRepository.findById(productoId)
            .orElseThrow(() -> new ApiException("Producto no encontrado", HttpStatus.NOT_FOUND));

        if (!producto.isActivo()) throw new ApiException("El producto no está disponible");

        Optional<CarritoItem> itemExistente = carritoItemRepository.findByUsuarioAndProducto(usuario, producto);
        int cantidadActual = itemExistente.map(CarritoItem::getCantidad).orElse(0);
        int cantidadTotal = cantidadActual + cantidad;

        if (cantidadTotal > producto.getStock()) {
            throw new ApiException("Stock insuficiente. Disponible: " + producto.getStock());
        }

        if (itemExistente.isPresent()) {
            CarritoItem item = itemExistente.get();
            item.setCantidad(cantidadTotal);
            carritoItemRepository.save(item);
        } else {
            CarritoItem nuevoItem = new CarritoItem();
            nuevoItem.setUsuario(usuario);
            nuevoItem.setProducto(producto);
            nuevoItem.setCantidad(cantidad);
            carritoItemRepository.save(nuevoItem);
        }

        return getCarrito(email);
    }

    @Transactional
    public CarritoResponse actualizarCantidad(String email, Long itemId, Integer cantidad) {
        Usuario usuario = getUsuario(email);
        CarritoItem item = carritoItemRepository.findById(itemId)
            .orElseThrow(() -> new ApiException("Item no encontrado", HttpStatus.NOT_FOUND));

        if (!item.getUsuario().getId().equals(usuario.getId())) {
            throw new ApiException("No autorizado", HttpStatus.FORBIDDEN);
        }

        if (cantidad <= 0) {
            carritoItemRepository.delete(item);
        } else {
            if (cantidad > item.getProducto().getStock()) {
                throw new ApiException("Stock insuficiente. Disponible: " + item.getProducto().getStock());
            }
            item.setCantidad(cantidad);
            carritoItemRepository.save(item);
        }

        return getCarrito(email);
    }

    @Transactional
    public CarritoResponse eliminarItem(String email, Long itemId) {
        Usuario usuario = getUsuario(email);
        CarritoItem item = carritoItemRepository.findById(itemId)
            .orElseThrow(() -> new ApiException("Item no encontrado", HttpStatus.NOT_FOUND));

        if (!item.getUsuario().getId().equals(usuario.getId())) {
            throw new ApiException("No autorizado", HttpStatus.FORBIDDEN);
        }

        carritoItemRepository.delete(item);
        return getCarrito(email);
    }

    @Transactional
    public void vaciarCarrito(String email) {
        carritoItemRepository.deleteByUsuario(getUsuario(email));
    }

    private Usuario getUsuario(String email) {
        return usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));
    }
}
