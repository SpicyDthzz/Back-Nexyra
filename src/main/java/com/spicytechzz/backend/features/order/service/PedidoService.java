package com.spicytechzz.backend.features.order.service;

import com.spicytechzz.backend.features.auth.model.Usuario;
import com.spicytechzz.backend.features.auth.repository.UsuarioRepository;
import com.spicytechzz.backend.features.auth.service.EmailService;
import com.spicytechzz.backend.features.cart.model.CarritoItem;
import com.spicytechzz.backend.features.cart.repository.CarritoItemRepository;
import com.spicytechzz.backend.features.coupon.service.CuponService;
import com.spicytechzz.backend.features.order.dto.PedidoRequest;
import com.spicytechzz.backend.features.order.dto.PedidoResponse;
import com.spicytechzz.backend.features.order.model.Pedido;
import com.spicytechzz.backend.features.order.model.PedidoItem;
import com.spicytechzz.backend.features.order.repository.PedidoRepository;
import com.spicytechzz.backend.features.product.model.Producto;
import com.spicytechzz.backend.features.product.repository.ProductoRepository;
import com.spicytechzz.backend.shared.enums.EstadoPedido;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.DayOfWeek;
import java.time.LocalDate;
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
    private final EmailService emailService;
    private final CuponService cuponService;

    @Transactional
    public PedidoResponse confirmarPedido(PedidoRequest request, String emailUsuario) {
        Pedido pedido = new Pedido();
        pedido.setEstado(EstadoPedido.PENDIENTE);
        List<PedidoItem> pedidoItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        String emailDestino;

        if (emailUsuario != null && !emailUsuario.isBlank()) {
            Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));
            pedido.setUsuario(usuario);
            pedido.setNumeroPedido(pedidoRepository.countByUsuario(usuario) + 1);
            emailDestino = usuario.getEmail();

            List<CarritoItem> items = carritoItemRepository.findByUsuario(usuario);
            if (items.isEmpty()) throw new ApiException("El carrito está vacío");

            for (CarritoItem item : items) {
                PedidoItem pi = crearLineaPedido(item.getProducto(), item.getCantidad(), pedido);
                pedidoItems.add(pi);
                total = total.add(pi.getSubtotal());
            }
            carritoItemRepository.deleteByUsuario(usuario);
        } else {
            pedido.setNombreInvitado(request.getNombre());
            pedido.setApellidoInvitado(request.getApellido());
            pedido.setRutInvitado(request.getRut());
            pedido.setCorreoInvitado(request.getCorreo());
            pedido.setTelefonoInvitado(request.getTelefono());
            pedido.setDireccionInvitado(request.getDireccion());
            pedido.setNumeroCalle(request.getNumeroCalle());
            pedido.setDeptoOficinaCasa(request.getDeptoOficina());
            pedido.setInfoAdicional(request.getInfoAdicional());
            emailDestino = request.getCorreo();

            for (PedidoRequest.ItemCompra itemDto : request.getItems()) {
                Producto producto = productoRepository.findById(itemDto.getProductoId())
                    .orElseThrow(() -> new ApiException("Producto no encontrado", HttpStatus.NOT_FOUND));
                PedidoItem pi = crearLineaPedido(producto, itemDto.getCantidad(), pedido);
                pedidoItems.add(pi);
                total = total.add(pi.getSubtotal());
            }
        }

        // Aplicar cupón si viene en el request
        BigDecimal totalFinal = total;
        if (request != null && request.getCodigoCupon() != null && !request.getCodigoCupon().isBlank()) {
            var cuponOpt = cuponService.buscarValido(request.getCodigoCupon());
            if (cuponOpt.isPresent()) {
                var cupon = cuponOpt.get();
                BigDecimal descuento = totalFinal
                    .multiply(new BigDecimal(cupon.getDescuentoPorcentaje()))
                    .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
                totalFinal = totalFinal.subtract(descuento);
                pedido.setCodigoCupon(cupon.getCodigo());
            }
        }

        pedido.setTotal(totalFinal);
        pedido.setItems(pedidoItems);
        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        enviarEmailConfirmacion(pedidoGuardado, emailDestino);

        return PedidoResponse.fromPedido(pedidoGuardado);
    }

    public List<PedidoResponse> getMisPedidos(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new ApiException("Usuario no encontrado", HttpStatus.NOT_FOUND));
        return pedidoRepository.findByUsuarioOrderByFechaPedidoDesc(usuario).stream()
            .map(PedidoResponse::fromPedido)
            .collect(Collectors.toList());
    }

    public List<PedidoResponse> getTodosPedidos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc().stream()
            .map(PedidoResponse::fromPedido)
            .collect(Collectors.toList());
    }

    @Transactional
    public PedidoResponse updateEstado(Long pedidoId, String estado) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
            .orElseThrow(() -> new ApiException("Pedido no encontrado", HttpStatus.NOT_FOUND));
        EstadoPedido nuevoEstado = EstadoPedido.valueOf(estado.toUpperCase());
        pedido.setEstado(nuevoEstado);
        pedidoRepository.save(pedido);

        String emailCliente = pedido.getUsuario() != null
            ? pedido.getUsuario().getEmail()
            : pedido.getCorreoInvitado();
        String nombreCliente = pedido.getUsuario() != null
            ? pedido.getUsuario().getNombre()
            : pedido.getNombreInvitado();
        if (emailCliente != null) {
            Long numDisplay = pedido.getNumeroPedido() != null ? pedido.getNumeroPedido() : pedido.getId();
            if (nuevoEstado == EstadoPedido.CANCELADO) {
                emailService.enviarCancelacionPedido(emailCliente, nombreCliente, numDisplay);
            } else if (nuevoEstado == EstadoPedido.CONFIRMADO || nuevoEstado == EstadoPedido.EN_PROCESO
                    || nuevoEstado == EstadoPedido.ENVIADO || nuevoEstado == EstadoPedido.ENTREGADO) {
                emailService.enviarCambioEstadoPedido(emailCliente, nombreCliente, numDisplay, nuevoEstado.name());
            }
        }

        return PedidoResponse.fromPedido(pedido);
    }

    @Transactional
    public PedidoResponse cancelarPorUsuario(Long pedidoId, String email) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
            .orElseThrow(() -> new ApiException("Pedido no encontrado", HttpStatus.NOT_FOUND));

        if (pedido.getUsuario() == null || !pedido.getUsuario().getEmail().equals(email)) {
            throw new ApiException("No autorizado", HttpStatus.FORBIDDEN);
        }

        if (pedido.getEstado() == EstadoPedido.ENTREGADO || pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new ApiException("Este pedido no puede cancelarse");
        }

        long diasHabiles = calcularDiasHabiles(pedido.getFechaPedido().toLocalDate(), LocalDate.now());
        if (diasHabiles > 10) {
            throw new ApiException("El plazo de cancelación (10 días hábiles) ha expirado");
        }

        pedido.setEstado(EstadoPedido.CANCELADO);
        pedidoRepository.save(pedido);
        return PedidoResponse.fromPedido(pedido);
    }

    public PedidoResponse getPedidoPublico(Long id) {
        return pedidoRepository.findById(id)
            .map(PedidoResponse::fromPedido)
            .orElseThrow(() -> new ApiException("Pedido no encontrado", HttpStatus.NOT_FOUND));
    }

    public PedidoResponse getPedidoInvitado(Long id, String correo) {
        return pedidoRepository.findByIdAndCorreoInvitado(id, correo)
            .map(PedidoResponse::fromPedido)
            .orElseThrow(() -> new ApiException("Pedido no encontrado con los datos proporcionados", HttpStatus.NOT_FOUND));
    }

    private PedidoItem crearLineaPedido(Producto producto, int cantidad, Pedido pedido) {
        if (cantidad > producto.getStock()) {
            throw new ApiException("Stock insuficiente para: " + producto.getNombre());
        }
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);

        PedidoItem pi = new PedidoItem();
        pi.setPedido(pedido);
        pi.setProducto(producto);
        pi.setCantidad(cantidad);
        pi.setPrecioUnitario(producto.getPrecio());
        pi.setSubtotal(producto.getPrecio().multiply(new BigDecimal(cantidad)));
        return pi;
    }

    private void enviarEmailConfirmacion(Pedido pedido, String para) {
        String nombreCliente = pedido.getUsuario() != null
            ? pedido.getUsuario().getNombre()
            : pedido.getNombreInvitado();

        DecimalFormatSymbols sym = new DecimalFormatSymbols();
        sym.setGroupingSeparator('.');
        DecimalFormat clp = new DecimalFormat("$#,###", sym);

        List<String[]> items = pedido.getItems().stream()
            .map(item -> new String[]{
                item.getProducto().getNombre() + " (x" + item.getCantidad() + ")",
                clp.format(item.getSubtotal())
            })
            .collect(Collectors.toList());

        try {
            Long numDisplay = pedido.getNumeroPedido() != null ? pedido.getNumeroPedido() : pedido.getId();
            emailService.enviarConfirmacionPedido(para, nombreCliente, numDisplay, items, pedido.getTotal());
        } catch (Exception e) {
            System.err.println("Error enviando email de confirmación: " + e.getMessage());
        }
    }

    private long calcularDiasHabiles(LocalDate inicio, LocalDate fin) {
        long dias = 0;
        LocalDate actual = inicio;
        while (!actual.isAfter(fin)) {
            DayOfWeek dia = actual.getDayOfWeek();
            if (dia != DayOfWeek.SATURDAY && dia != DayOfWeek.SUNDAY) dias++;
            actual = actual.plusDays(1);
        }
        return dias;
    }
}
