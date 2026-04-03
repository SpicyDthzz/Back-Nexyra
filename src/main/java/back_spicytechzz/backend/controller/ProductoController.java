package back_spicytechzz.backend.controller;

import back_spicytechzz.backend.dto.ProductoRequest;
import back_spicytechzz.backend.dto.ProductoResponse;
import back_spicytechzz.backend.service.CloudinaryService;
import back_spicytechzz.backend.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;
    private final CloudinaryService cloudinaryService;

    // ─── Públicos ───
    @GetMapping
    public ResponseEntity<List<ProductoResponse>> getProductos() {
        return ResponseEntity.ok(productoService.getProductosActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> getProducto(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.getProductoById(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProductoResponse>> buscar(@RequestParam String nombre) {
        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }

    // ─── Admin ───
    @GetMapping("/admin/todos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProductoResponse>> getTodos() {
        return ResponseEntity.ok(productoService.getTodosLosProductos());
    }

    /**
     * Crear producto con imagen en Cloudinary
     */
    @PostMapping(value = "/admin", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponse> crear(
            @RequestPart("producto") @Valid ProductoRequest request,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen) throws IOException {

        // 1. Subir a Cloudinary (si hay imagen)
        String urlImagen = cloudinaryService.uploadImage(imagen);

        // 2. Crear producto pasando la URL obtenida
        return ResponseEntity.ok(productoService.createProducto(request, urlImagen));
    }

    /**
     * Actualizar producto e imagen
     */
    @PutMapping(value = "/admin/{id}", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponse> actualizar(
            @PathVariable Long id,
            @RequestPart("producto") @Valid ProductoRequest request,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen) throws IOException {

        String urlImagen = null;
        // Solo subimos si el usuario mandó una foto nueva
        if (imagen != null && !imagen.isEmpty()) {
            urlImagen = cloudinaryService.uploadImage(imagen);
        }

        return ResponseEntity.ok(productoService.updateProducto(id, request, urlImagen));
    }

    @PatchMapping("/admin/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> toggle(@PathVariable Long id) {
        productoService.toggleActivo(id);
        return ResponseEntity.ok("Estado del producto actualizado");
    }
}