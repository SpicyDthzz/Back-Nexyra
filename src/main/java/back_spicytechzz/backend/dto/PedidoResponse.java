package back_spicytechzz.backend.dto;

import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.PedidoItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class PedidoResponse {

    private Long id;
    private BigDecimal total;
    private String estado;
    private LocalDateTime fechaPedido;
    private String usuarioNombre;
    private String usuarioEmail;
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
        dto.setTotal(pedido.getTotal());
        dto.setEstado(pedido.getEstado().name());
        dto.setFechaPedido(pedido.getFechaPedido());
        dto.setUsuarioNombre(pedido.getUsuario().getNombre());
        dto.setUsuarioEmail(pedido.getUsuario().getEmail());
        dto.setItems(
                pedido.getItems().stream()
                        .map(PedidoItemResponse::from)
                        .collect(Collectors.toList()));
        return dto;
    }
}