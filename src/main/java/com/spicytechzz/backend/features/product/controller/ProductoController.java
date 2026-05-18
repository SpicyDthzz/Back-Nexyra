package com.spicytechzz.backend.features.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spicytechzz.backend.features.product.dto.ProductoRequest;
import com.spicytechzz.backend.features.product.dto.ProductoResponse;
import com.spicytechzz.backend.features.product.service.ProductoService;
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
    private final ObjectMapper objectMapper;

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

    @GetMapping("/admin/todos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProductoResponse>> getTodos() {
        return ResponseEntity.ok(productoService.getTodosLosProductos());
    }

    @PostMapping(value = "/admin", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponse> crear(
            @RequestPart("producto") String productoJson,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen,
            @RequestPart(value = "galeria", required = false) List<MultipartFile> galeria) throws IOException {
        ProductoRequest request = objectMapper.readValue(productoJson, ProductoRequest.class);
        return ResponseEntity.ok(productoService.createProducto(request, imagen, galeria));
    }

    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponse> crearJson(@Valid @RequestBody ProductoRequest request) throws IOException {
        return ResponseEntity.ok(productoService.createProducto(request, null, null));
    }

    @PutMapping(value = "/admin/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponse> actualizar(
            @PathVariable Long id,
            @RequestPart("producto") String productoJson,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen,
            @RequestPart(value = "galeria", required = false) List<MultipartFile> galeria) throws IOException {
        ProductoRequest request = objectMapper.readValue(productoJson, ProductoRequest.class);
        return ResponseEntity.ok(productoService.updateProducto(id, request, imagen, galeria));
    }

    @PutMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponse> actualizarJson(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request) throws IOException {
        return ResponseEntity.ok(productoService.updateProducto(id, request, null, null));
    }

    @PatchMapping("/admin/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> toggle(@PathVariable Long id) {
        productoService.toggleActivo(id);
        return ResponseEntity.ok("Estado del producto actualizado");
    }
}
