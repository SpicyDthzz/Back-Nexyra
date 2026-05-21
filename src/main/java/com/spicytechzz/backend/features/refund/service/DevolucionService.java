package com.spicytechzz.backend.features.refund.service;

import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.features.order.repository.PedidoRepository;
import com.spicytechzz.backend.features.refund.model.Devolucion;
import com.spicytechzz.backend.features.refund.repository.DevolucionRepository;
import com.spicytechzz.backend.shared.enums.EstadoDevolucion;
import com.spicytechzz.backend.shared.enums.EstadoPedido;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DevolucionService {

    private final DevolucionRepository devolucionRepository;
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Devolucion solicitar(Long pedidoId, String motivo, String emailUsuario) {
        var pedido = pedidoRepository.findById(pedidoId)
            .orElseThrow(() -> new ApiException("Pedido no encontrado", HttpStatus.NOT_FOUND));

        if (pedido.getUsuario() == null || !pedido.getUsuario().getEmail().equals(emailUsuario)) {
            throw new ApiException("No autorizado", HttpStatus.FORBIDDEN);
        }

        if (pedido.getEstado() != EstadoPedido.ENTREGADO) {
            throw new ApiException("Solo se pueden solicitar devoluciones de pedidos entregados", HttpStatus.BAD_REQUEST);
        }

        devolucionRepository.findByPedidoId(pedidoId).ifPresent(d -> {
            throw new ApiException("Ya existe una solicitud de devolución para este pedido", HttpStatus.CONFLICT);
        });

        Devolucion dev = new Devolucion();
        dev.setPedido(pedido);
        dev.setMotivo(motivo);
        return devolucionRepository.save(dev);
    }

    public List<Devolucion> getMisDevoluciones(String email) {
        return devolucionRepository.findByPedidoUsuarioEmailOrderByFechaSolicitudDesc(email);
    }

    public List<Devolucion> getTodas() {
        return devolucionRepository.findAllByOrderByFechaSolicitudDesc();
    }

    @Transactional
    public Devolucion actualizarEstado(Long id, String estado, String adminNota) {
        Devolucion dev = devolucionRepository.findById(id)
            .orElseThrow(() -> new ApiException("Devolución no encontrada", HttpStatus.NOT_FOUND));
        dev.setEstado(EstadoDevolucion.valueOf(estado.toUpperCase()));
        if (adminNota != null && !adminNota.isBlank()) dev.setAdminNota(adminNota);
        return devolucionRepository.save(dev);
    }
}
