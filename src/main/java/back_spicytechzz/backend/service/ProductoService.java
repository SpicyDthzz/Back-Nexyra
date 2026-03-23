package back_spicytechzz.backend.service;

import back_spicytechzz.backend.dto.ProductoRequest;
import back_spicytechzz.backend.dto.ProductoResponse;
import back_spicytechzz.backend.model.Producto;
import back_spicytechzz.backend.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    // ─── Listar todos los activos ───
    public List<ProductoResponse> getProductosActivos() {
        return productoRepository.findByActivoTrue()
                .stream()
                .map(ProductoResponse::fromProducto)
                .collect(Collectors.toList());
    }

    // ─── Listar todos (admin) ───
    public List<ProductoResponse> getTodosLosProductos() {
        return productoRepository.findAll()
                .stream()
                .map(ProductoResponse::fromProducto)
                .collect(Collectors.toList());
    }

    // ─── Obtener por ID ───
    public ProductoResponse getProductoById(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        return ProductoResponse.fromProducto(producto);
    }

    // ─── Crear (admin) ───
    public ProductoResponse createProducto(ProductoRequest request) {
        Producto producto = new Producto();
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setCategoria(request.getCategoria());
        producto.setImagen(request.getImagen());
        productoRepository.save(producto);
        return ProductoResponse.fromProducto(producto);
    }

    // ─── Actualizar (admin) ───
    public ProductoResponse updateProducto(Long id, ProductoRequest request) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));

        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setCategoria(request.getCategoria());
        producto.setImagen(request.getImagen());

        productoRepository.save(producto);
        return ProductoResponse.fromProducto(producto);
    }

    // ─── Toggle activo (admin) ───
    public void toggleActivo(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        producto.setActivo(!producto.isActivo());
        productoRepository.save(producto);
    }

    // ─── Buscar por nombre ───
    public List<ProductoResponse> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre)
                .stream()
                .map(ProductoResponse::fromProducto)
                .collect(Collectors.toList());
    }
}
