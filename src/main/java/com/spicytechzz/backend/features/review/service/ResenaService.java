package com.spicytechzz.backend.features.review.service;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.features.order.model.Pedido;
import com.spicytechzz.backend.features.order.repository.PedidoRepository;
import com.spicytechzz.backend.features.product.model.Producto;
import com.spicytechzz.backend.features.product.repository.ProductoRepository;
import com.spicytechzz.backend.features.review.dto.ResenaRequest;
import com.spicytechzz.backend.features.review.dto.ResenaResponse;
import com.spicytechzz.backend.features.review.model.Resena;
import com.spicytechzz.backend.features.review.repository.ResenaRepository;
import com.spicytechzz.backend.shared.enums.EstadoPedido;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;

    public List<ResenaResponse> getResenasPorProducto(Long productoId) {
        return resenaRepository.findByProductoIdAndVisibleTrueOrderByFechaCreacionDesc(productoId)
            .stream()
            .map(ResenaResponse::fromResena)
            .collect(Collectors.toList());
    }

    public ResenaResponse crearResena(ResenaRequest request, String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
            .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        Producto producto = productoRepository.findById(request.getProductoId())
            .orElseThrow(() -> new ApiException("Producto no encontrado", HttpStatus.NOT_FOUND));

        // Validar que el usuario haya comprado y recibido el producto
        boolean haComprado = pedidoRepository.findByUsuarioOrderByFechaPedidoDesc(usuario).stream()
            .filter(p -> p.getEstado() == EstadoPedido.ENTREGADO)
            .flatMap(p -> p.getItems().stream())
            .anyMatch(item -> item.getProducto().getId().equals(request.getProductoId()));

        if (!haComprado) {
            throw new ApiException("Solo puedes reseñar productos que hayas comprado y recibido");
        }

        if (resenaRepository.existsByUsuarioAndProducto(usuario, producto)) {
            throw new ApiException("Ya dejaste una reseña para este producto");
        }

        Resena resena = new Resena();
        resena.setUsuario(usuario);
        resena.setProducto(producto);
        resena.setCalificacion(request.getCalificacion());
        resena.setComentario(request.getComentario());

        return ResenaResponse.fromResena(resenaRepository.save(resena));
    }

    public void toggleVisibilidad(Long resenaId) {
        Resena resena = resenaRepository.findById(resenaId)
            .orElseThrow(() -> new ApiException("Reseña no encontrada", HttpStatus.NOT_FOUND));
        resena.setVisible(!resena.isVisible());
        resenaRepository.save(resena);
    }
}
