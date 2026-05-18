package com.spicytechzz.backend.features.product.service;

import com.spicytechzz.backend.features.image.service.CloudinaryService;
import com.spicytechzz.backend.features.product.dto.ProductoRequest;
import com.spicytechzz.backend.features.product.dto.ProductoResponse;
import com.spicytechzz.backend.features.product.model.Producto;
import com.spicytechzz.backend.features.product.repository.ProductoRepository;
import com.spicytechzz.backend.features.restock.service.RestockService;
import com.spicytechzz.backend.shared.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CloudinaryService cloudinaryService;
    @Lazy
    private final RestockService restockService;

    public List<ProductoResponse> getProductosActivos() {
        return productoRepository.findByActivoTrue().stream()
            .map(ProductoResponse::fromProducto)
            .collect(Collectors.toList());
    }

    public List<ProductoResponse> getTodosLosProductos() {
        return productoRepository.findAll().stream()
            .map(ProductoResponse::fromProducto)
            .collect(Collectors.toList());
    }

    public ProductoResponse getProductoById(Long id) {
        return productoRepository.findById(id)
            .map(ProductoResponse::fromProducto)
            .orElseThrow(() -> new ApiException("Producto no encontrado con id: " + id, HttpStatus.NOT_FOUND));
    }

    public List<ProductoResponse> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre).stream()
            .map(ProductoResponse::fromProducto)
            .collect(Collectors.toList());
    }

    public ProductoResponse createProducto(ProductoRequest request,
                                            MultipartFile imagen,
                                            List<MultipartFile> galeriaArchivos) throws IOException {
        Producto producto = new Producto();
        mapRequestToProducto(request, producto);

        if (imagen != null && !imagen.isEmpty()) {
            producto.setImagen(cloudinaryService.uploadImage(imagen));
        } else if (request.getImagen() != null) {
            producto.setImagen(request.getImagen());
        }

        if (galeriaArchivos != null && !galeriaArchivos.isEmpty()) {
            List<String> urls = new ArrayList<>();
            for (MultipartFile file : galeriaArchivos) {
                if (!file.isEmpty()) urls.add(cloudinaryService.uploadImage(file));
            }
            producto.setGaleria(urls);
        } else if (request.getGaleria() != null) {
            producto.setGaleria(request.getGaleria());
        }

        producto.setActivo(true);
        return ProductoResponse.fromProducto(productoRepository.save(producto));
    }

    public ProductoResponse updateProducto(Long id, ProductoRequest request,
                                            MultipartFile imagen,
                                            List<MultipartFile> galeriaArchivos) throws IOException {
        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new ApiException("Producto no encontrado", HttpStatus.NOT_FOUND));

        boolean estabaAgotado = producto.getStock() == 0;
        mapRequestToProducto(request, producto);

        if (imagen != null && !imagen.isEmpty()) {
            producto.setImagen(cloudinaryService.uploadImage(imagen));
        } else if (request.getImagen() != null) {
            producto.setImagen(request.getImagen());
        }

        List<String> finalGaleria = new ArrayList<>(request.getGaleria() != null ? request.getGaleria() : List.of());
        if (galeriaArchivos != null) {
            for (MultipartFile file : galeriaArchivos) {
                if (file != null && !file.isEmpty()) {
                    finalGaleria.add(cloudinaryService.uploadImage(file));
                }
            }
        }
        if (request.getGaleria() != null || (galeriaArchivos != null && !galeriaArchivos.isEmpty())) {
            producto.setGaleria(finalGaleria);
        }

        ProductoResponse response = ProductoResponse.fromProducto(productoRepository.save(producto));

        if (estabaAgotado && producto.getStock() > 0) {
            restockService.notificarYLimpiar(producto);
        }

        return response;
    }

    public void toggleActivo(Long id) {
        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new ApiException("Producto no encontrado", HttpStatus.NOT_FOUND));
        producto.setActivo(!producto.isActivo());
        productoRepository.save(producto);
    }

    private void mapRequestToProducto(ProductoRequest request, Producto producto) {
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock() != null ? request.getStock() : 0);
        producto.setCategoria(request.getCategoria());
    }
}
