package back_spicytechzz.backend.service;

import back_spicytechzz.backend.dto.CarritoItemResponse;
import back_spicytechzz.backend.dto.CarritoResponse;
import back_spicytechzz.backend.model.CarritoItem;
import back_spicytechzz.backend.model.Producto;
import back_spicytechzz.backend.model.Usuario;
import back_spicytechzz.backend.repository.CarritoItemRepository;
import back_spicytechzz.backend.repository.ProductoRepository;
import back_spicytechzz.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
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

    // ─── Ver carrito ───
    public CarritoResponse getCarrito(String email) {
        Usuario usuario = getUsuario(email);
        List<CarritoItemResponse> items = carritoItemRepository.findByUsuario(usuario)
                .stream()
                .map(CarritoItemResponse::fromCarritoItem)
                .collect(Collectors.toList());
        return new CarritoResponse(items);
    }

    // ─── Agregar producto al carrito ───
    @Transactional
    public CarritoResponse agregarItem(String email, Long productoId, Integer cantidad) {
        Usuario usuario = getUsuario(email);
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        if (!producto.isActivo()) {
            throw new RuntimeException("El producto no está disponible");
        }

        // ─── Verificar stock ───
        Optional<CarritoItem> itemExistente = carritoItemRepository
                .findByUsuarioAndProducto(usuario, producto);

        int cantidadActual = itemExistente.map(CarritoItem::getCantidad).orElse(0);
        int cantidadTotal = cantidadActual + cantidad;

        if (cantidadTotal > producto.getStock()) {
            throw new RuntimeException(
                    "Stock insuficiente. Disponible: " + producto.getStock());
        }

        // ─── Si ya existe, sumar cantidad ───
        if (itemExistente.isPresent()) {
            CarritoItem item = itemExistente.get();
            item.setCantidad(cantidadTotal);
            carritoItemRepository.save(item);
        } else {
            // ─── Si no existe, crear nuevo item ───
            CarritoItem nuevoItem = new CarritoItem();
            nuevoItem.setUsuario(usuario);
            nuevoItem.setProducto(producto);
            nuevoItem.setCantidad(cantidad);
            carritoItemRepository.save(nuevoItem);
        }

        return getCarrito(email);
    }

    // ─── Actualizar cantidad ───
    @Transactional
    public CarritoResponse actualizarCantidad(String email, Long itemId, Integer cantidad) {
        Usuario usuario = getUsuario(email);
        CarritoItem item = carritoItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item no encontrado"));

        // ─── Verificar que el item pertenece al usuario ───
        if (!item.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No autorizado");
        }

        if (cantidad <= 0) {
            carritoItemRepository.delete(item);
        } else {
            if (cantidad > item.getProducto().getStock()) {
                throw new RuntimeException(
                        "Stock insuficiente. Disponible: " + item.getProducto().getStock());
            }
            item.setCantidad(cantidad);
            carritoItemRepository.save(item);
        }

        return getCarrito(email);
    }

    // ─── Eliminar item ───
    @Transactional
    public CarritoResponse eliminarItem(String email, Long itemId) {
        Usuario usuario = getUsuario(email);
        CarritoItem item = carritoItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item no encontrado"));

        if (!item.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No autorizado");
        }

        carritoItemRepository.delete(item);
        return getCarrito(email);
    }

    // ─── Vaciar carrito ───
    @Transactional
    public void vaciarCarrito(String email) {
        Usuario usuario = getUsuario(email);
        carritoItemRepository.deleteByUsuario(usuario);
    }

    // ─── Helper ───
    private Usuario getUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}
