package back_spicytechzz.backend.service;

import back_spicytechzz.backend.dto.PagoRequest;
import back_spicytechzz.backend.dto.PagoResponse;
import back_spicytechzz.backend.model.CarritoItem;
import back_spicytechzz.backend.model.Pago;
import back_spicytechzz.backend.model.Pedido;
import back_spicytechzz.backend.model.PedidoItem;
import back_spicytechzz.backend.model.Producto;
import back_spicytechzz.backend.model.Usuario;
import back_spicytechzz.backend.repository.CarritoItemRepository;
import back_spicytechzz.backend.repository.PagoRepository;
import back_spicytechzz.backend.repository.PedidoRepository;
import back_spicytechzz.backend.repository.ProductoRepository;
import back_spicytechzz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture; // Importado para el envío asíncrono

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final PedidoRepository pedidoRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    // Inyectamos nuestro nuevo servicio de correos
    private final EmailService emailService;

    private static final String TARJETA_RECHAZADA = "4000000000000002";

    @Transactional
    public PagoResponse procesarPago(String email, PagoRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<CarritoItem> items = carritoItemRepository.findByUsuario(usuario);
        if (items.isEmpty()) {
            throw new RuntimeException("El carrito está vacío");
        }

        // ─── Limpiar número de tarjeta ───
        String numeroLimpio = request.getNumeroTarjeta().replaceAll("\\s+", "");
        String ultimosDigitos = numeroLimpio.substring(Math.max(0, numeroLimpio.length() - 4));

        // ─── Verificar stock ───
        for (CarritoItem item : items) {
            Producto prod = item.getProducto();
            if (item.getCantidad() > prod.getStock()) {
                throw new RuntimeException("Stock insuficiente para: " + prod.getNombre());
            }
        }

        // ─── Calcular total ───
        BigDecimal total = items.stream()
                .map(i -> i.getProducto().getPrecio()
                        .multiply(BigDecimal.valueOf(i.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // ─── Crear pedido ───
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setTotal(total);

        List<PedidoItem> pedidoItems = new ArrayList<>();
        for (CarritoItem carritoItem : items) {
            Producto prod = carritoItem.getProducto();
            int cantidad = carritoItem.getCantidad();

            prod.setStock(prod.getStock() - cantidad);
            productoRepository.save(prod);

            PedidoItem pedidoItem = new PedidoItem();
            pedidoItem.setPedido(pedido);
            pedidoItem.setProducto(prod);
            pedidoItem.setCantidad(cantidad);
            pedidoItem.setPrecioUnitario(prod.getPrecio());
            pedidoItem.setSubtotal(prod.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            pedidoItems.add(pedidoItem);
        }

        pedido.setItems(pedidoItems);

        // ─── Crear objeto pago ───
        Pago pago = new Pago();
        pago.setPedido(pedido);
        pago.setMonto(total);
        pago.setUltimosDigitos(ultimosDigitos);

        // ─── Simular resultado ───
        if (numeroLimpio.equals(TARJETA_RECHAZADA)) {
            // Revertir stock
            for (CarritoItem carritoItem : items) {
                Producto prod = carritoItem.getProducto();
                prod.setStock(prod.getStock() + carritoItem.getCantidad());
                productoRepository.save(prod);
            }
            pago.setEstado(Pago.EstadoPago.RECHAZADO);
            pedido.setEstado(Pedido.EstadoPedido.CANCELADO);
            pedidoRepository.save(pedido);
            pagoRepository.save(pago);
            return PagoResponse.fromPago(pago, "Pago rechazado. Verifica los datos de tu tarjeta.");
        }

        // ─── Pago aprobado ───
        pago.setEstado(Pago.EstadoPago.APROBADO);
        String codigoAuth = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        pago.setCodigoAutorizacion(codigoAuth);
        pedido.setEstado(Pedido.EstadoPedido.CONFIRMADO);

        Pedido pedidoGuardado = pedidoRepository.save(pedido);
        pagoRepository.save(pago);
        carritoItemRepository.deleteByUsuario(usuario);

        // ─── ENVIAR CORREO ASÍNCRONAMENTE ───
        // Lo disparamos en otro hilo para que el return sea inmediato y el cliente no
        // espere
        CompletableFuture.runAsync(() -> {
            emailService.enviarCorreoConfirmacion(
                    pedidoGuardado,
                    usuario.getEmail(),
                    usuario.getNombre(),
                    codigoAuth);
        });

        return PagoResponse.fromPago(pago, "¡Pago aprobado! Tu pedido está confirmado.");
    }
}