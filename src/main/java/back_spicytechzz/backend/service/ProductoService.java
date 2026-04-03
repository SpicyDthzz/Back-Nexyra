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

    // 1. Modifica el método CREATE
    public ProductoResponse createProducto(ProductoRequest request, String urlImagen) {
        Producto producto = new Producto();
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setCategoria(request.getCategoria());
        producto.setImagen(urlImagen); // <--- Guardamos la URL de Cloudinary
        producto.setActivo(true);

        return convertToResponse(productoRepository.save(producto));
    }

    // 2. Modifica el método UPDATE
    public ProductoResponse updateProducto(Long id, ProductoRequest request, String urlImagen) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setCategoria(request.getCategoria());

        // Solo actualizamos la imagen si Cloudinary nos devolvió una nueva URL
        if (urlImagen != null) {
            producto.setImagen(urlImagen);
        }

        return convertToResponse(productoRepository.save(producto));
    }

    // 3. Agrega este método al final (EL MAPPER que faltaba)
    private ProductoResponse convertToResponse(Producto producto) {
        ProductoResponse response = new ProductoResponse();
        response.setId(producto.getId());
        response.setNombre(producto.getNombre());
        response.setDescripcion(producto.getDescripcion());
        response.setPrecio(producto.getPrecio());
        response.setStock(producto.getStock());
        response.setCategoria(producto.getCategoria());
        response.setImagen(producto.getImagen());
        response.setActivo(producto.isActivo());
        return response;
    }
}
