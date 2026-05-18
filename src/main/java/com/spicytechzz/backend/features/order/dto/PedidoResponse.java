package com.spicytechzz.backend.features.order.dto;

import com.spicytechzz.backend.features.order.model.Pedido;
import com.spicytechzz.backend.features.order.model.PedidoItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class PedidoResponse {

    private Long id;
    private Long numeroPedido;
    private BigDecimal total;
    private String estado;
    private LocalDateTime fechaPedido;
    private String clienteNombre;
    private String clienteEmail;
    private boolean esInvitado;
    private List<PedidoItemResponse> items;

    @Data
    public static class PedidoItemResponse {
        private Long productoId;
        private String productoNombre;
        private Integer cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal subtotal;

        public static PedidoItemResponse from(PedidoItem item) {
            PedidoItemResponse dto = new PedidoItemResponse();
            dto.setProductoId(item.getProducto().getId());
            dto.setProductoNombre(item.getProducto().getNombre());
            dto.setCantidad(item.getCantidad());
            dto.setPrecioUnitario(item.getPrecioUnitario());
            dto.setSubtotal(item.getSubtotal());
            return dto;
        }
    }

    public static PedidoResponse fromPedido(Pedido pedido) {
        PedidoResponse dto = new PedidoResponse();
        dto.setId(pedido.getId());
        dto.setNumeroPedido(pedido.getNumeroPedido() != null ? pedido.getNumeroPedido() : pedido.getId());
        dto.setTotal(pedido.getTotal());
        dto.setEstado(pedido.getEstado().name());
        dto.setFechaPedido(pedido.getFechaPedido());

        if (pedido.getUsuario() != null) {
            dto.setClienteNombre(pedido.getUsuario().getNombre());
            dto.setClienteEmail(pedido.getUsuario().getEmail());
            dto.setEsInvitado(false);
        } else {
            dto.setClienteNombre(pedido.getNombreInvitado() + " " + pedido.getApellidoInvitado());
            dto.setClienteEmail(pedido.getCorreoInvitado());
            dto.setEsInvitado(true);
        }

        dto.setItems(pedido.getItems().stream()
            .map(PedidoItemResponse::from)
            .collect(Collectors.toList()));
        return dto;
    }
}
