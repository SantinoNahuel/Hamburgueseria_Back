package com.uade.TPO.Hamburgueseria.service;

import com.uade.TPO.Hamburgueseria.repository.*;
import com.uade.TPO.Hamburgueseria.entity.*;
import java.util.List;
import com.uade.TPO.Hamburgueseria.dto.*;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

@Service
@Transactional
@Slf4j
public class ProductoService {
    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // ====== Mapping ======
    public ProductoDTO toDTO(Producto producto) {
        ProductoDTO dto = new ProductoDTO();
        dto.setId(producto.getId());
        dto.setNombre(producto.getNombre());
        dto.setDescripcion(producto.getDescripcion());
        dto.setPrecioCents(producto.getPrecioCents());
        dto.setFotoUrl(producto.getFotoUrl());
        dto.setStock(producto.getStock());
        dto.setActivo(producto.getActivo());
        dto.setCategoria(producto.getCategoria());
        return dto;
    }

    private void updateFromDTO(Producto p, ProductoDTO dto) {
        p.setNombre(dto.getNombre());
        p.setFotoUrl(dto.getFotoUrl());
        p.setDescripcion(dto.getDescripcion());
        p.setPrecioCents(dto.getPrecioCents());
        p.setCategoria(dto.getCategoria());
        p.setStock(dto.getStock());
        p.setActivo(dto.getActivo());
    }

    public ProductoRepository getProductoRepository() {
        return productoRepository;
    }

    // ====== Lo que necesita tu Controller ======

    /**
     * Crea un producto y devuelve el ID creado (para el Location del 201 Created).
     */
    public Long agregarProducto(ProductoDTO productoDTO) {
        Producto p = new Producto();
        updateFromDTO(p, productoDTO);
        Producto guardado = productoRepository.save(p);
        return guardado.getId();
    }

    /** Suma stock al producto y devuelve el DTO actualizado. */
    public ProductoDTO agregarStock(Long id, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser > 0");
        }
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + id));

        // Evitar overflow y negativos por las dudas
        long nuevoStock = (long) p.getStock() + cantidad;
        if (nuevoStock > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Cantidad excede el stock máximo permitido");
        }
        p.setStock((int) nuevoStock);

        Producto actualizado = productoRepository.save(p);
        return toDTO(actualizado);
    }

    public void eliminarProducto(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new IllegalArgumentException("Producto no encontrado: " + id);
        }
        productoRepository.deleteById(id);
    }

    public ProductoDTO getProductoById(Long id) {
        return productoRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + id));
    }

    public List<ProductoDTO> findByCategoria(CategoriaProducto categoria) {
        return productoRepository.findByCategoria(categoria).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ProductoDTO> findByNombreAndCategoria(String nombre, CategoriaProducto categoria) {
        return productoRepository.findByNombreAndCategoria(nombre, categoria).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ProductoDTO> findByNombre(String nombre) {
        return productoRepository.findByNombre(nombre).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<ProductoDTO> listarProductos() {
        List<Producto> list = productoRepository.findAll();
        list.forEach(p -> log.info("ROW id={}, categoria={}, fotoUrl={}, stock={}",
                p.getId(), p.getCategoria(), p.getFotoUrl(), p.getStock()));
        return list.stream().map(this::toDTO).toList();
    }
}
