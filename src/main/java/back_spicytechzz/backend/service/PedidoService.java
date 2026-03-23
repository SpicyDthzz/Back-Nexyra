package back_spicytechzz.backend.service;

import back_spicytechzz.backend.dto.PedidoResponse;
import back_spicytechzz.backend.model.*;
import back_spicytechzz.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    // ─── Confirmar compra ───
    @Transactional
    public PedidoResponse confirmarPedido(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<CarritoItem> items = carritoItemRepository.findByUsuario(usuario);

        if (items.isEmpty()) {
            throw new RuntimeException("El carrito está vacío");
        }

        // ─── Verificar stock de todos los items antes de confirmar ───
        for (CarritoItem item : items) {
            Producto producto = item.getProducto();
            if (item.getCantidad() > producto.getStock()) {
                throw new RuntimeException(
                        "Stock insuficiente para: " + producto.getNombre()
                                + ". Disponible: " + producto.getStock());
            }
        }

        // ─── Crear pedido ───
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setEstado(Pedido.EstadoPedido.CONFIRMADO);

        List<PedidoItem> pedidoItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CarritoItem carritoItem : items) {
            Producto producto = carritoItem.getProducto();
            int cantidad = carritoItem.getCantidad();

            // ─── Descontar stock ───
            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            // ─── Crear item del pedido ───
            PedidoItem pedidoItem = new PedidoItem();
            pedidoItem.setPedido(pedido);
            pedidoItem.setProducto(producto);
            pedidoItem.setCantidad(cantidad);
            pedidoItem.setPrecioUnitario(producto.getPrecio());
            pedidoItem.setSubtotal(producto.getPrecio()
                    .multiply(BigDecimal.valueOf(cantidad)));

            pedidoItems.add(pedidoItem);
            total = total.add(pedidoItem.getSubtotal());
        }

        pedido.setTotal(total);
        pedido.setItems(pedidoItems);
        pedidoRepository.save(pedido);

        // ─── Vaciar carrito ───
        carritoItemRepository.deleteByUsuario(usuario);

        return PedidoResponse.fromPedido(pedido);
    }

    // ─── Historial del usuario ───
    public List<PedidoResponse> getMisPedidos(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return pedidoRepository.findByUsuarioOrderByFechaPedidoDesc(usuario)
                .stream()
                .map(PedidoResponse::fromPedido)
                .collect(Collectors.toList());
    }

    // ─── Todos los pedidos (admin) ───
    public List<PedidoResponse> getTodosPedidos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc()
                .stream()
                .map(PedidoResponse::fromPedido)
                .collect(Collectors.toList());
    }

    // ─── Actualizar estado (admin) ───
    @Transactional
    public PedidoResponse updateEstado(Long pedidoId, String estado) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        pedido.setEstado(Pedido.EstadoPedido.valueOf(estado));
        pedidoRepository.save(pedido);
        return PedidoResponse.fromPedido(pedido);
    }
}
