package com.uade.TPO.Hamburgueseria.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.uade.TPO.Hamburgueseria.dto.ProductoDTO;
import com.uade.TPO.Hamburgueseria.service.ProductoService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/productos")
@Slf4j
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // ==== Públicos/USER (lectura) ====

    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listarProductos() {
        List<ProductoDTO> out = productoService.listarProductos();
        log.info("GET /api/productos -> {} items", out.size());
        return ResponseEntity.ok(out);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> obtenerProducto(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.getProductoById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> crearProducto(@RequestBody ProductoDTO productoDTO) {
        log.info("POST /api/productos payload: {}", productoDTO);
        Long idCreado = productoService.agregarProducto(productoDTO); // que devuelva el id
        return ResponseEntity.created(URI.create("/api/productos/" + idCreado)).build();
    }

    @PutMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoDTO> cargarStock(
            @PathVariable Long id,
            @RequestParam int cantidad // o en body si preferís
    ) {
        log.info("PUT /api/productos/{}/stock?cantidad={}", id, cantidad);
        var actualizado = productoService.agregarStock(id, cantidad); // devuelve DTO actualizado
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }
}
