package com.uade.TPO.Hamburgueseria.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.uade.TPO.Hamburgueseria.entity.CategoriaProducto;
import com.uade.TPO.Hamburgueseria.entity.Producto;
import com.uade.TPO.Hamburgueseria.repository.ProductoRepository;

/**
 * Arma el catálogo:
 * - /menu: cards agrupadas por menuSlug (BURGA)
 * - /menu/{slug}: variantes + bebidas
 */
@Service
public class CatalogService { // Cards y detalles de productos
    private final ProductoRepository productoRepo;

    public CatalogService(ProductoRepository repo) {
        this.productoRepo = repo;
    }

    public List<MenuCard> listMenuCards() {
    // 1) Traer sólo hamburguesas (no bebidas)
    List<Producto> burgers = productoRepo.findByCategoria(CategoriaProducto.HAMBURGUESA);

    // 2) Agrupar por "nombre base" (lo que va antes de " - ...")
    Map<String, List<Producto>> byBaseName = burgers.stream()
        .collect(Collectors.groupingBy(
            p -> baseName(p.getNombre()),
            LinkedHashMap::new,
            Collectors.toList()
        ));

    // 3) Armar las cards
    List<MenuCard> cards = new ArrayList<>();

    for (Map.Entry<String, List<Producto>> e : byBaseName.entrySet()) {
        List<Producto> group = e.getValue();

        // Representante: el primero con foto; si ninguno tiene, el primero
        Producto rep = group.stream()
            .filter(p -> p.getFotoUrl() != null && !p.getFotoUrl().isBlank())
            .findFirst()
            .orElse(group.get(0));

        // Precio "desde": mínimo precio del grupo
        long fromPrice = group.stream()
            .map(Producto::getPrecioCents)
            .filter(Objects::nonNull)
            .mapToLong(Number::longValue)
            .min()
            .orElse(0L);

        String base = baseName(rep.getNombre());   // "Burga 1"
        String slug = slugify(base);               // "burga-1" (para URLs/front)

        cards.add(new MenuCard(
            slug,                     // si tu MenuCard/DTO sigue esperando un slug
            base,                     // name (podés aplicar un normalize/capitalize si querés)
            rep.getDescripcion(),
            rep.getFotoUrl(),
            fromPrice
        ));
    }

    // Orden opcional por nombre
    // cards.sort(Comparator.comparing(MenuCard::name)); // según tu getter / record

    return cards;
}

/** Devuelve el nombre base: corta en " - " si existe. */
private String baseName(String nombre) {
    if (nombre == null) return "";
    int idx = nombre.indexOf(" - ");
    return (idx >= 0 ? nombre.substring(0, idx) : nombre).trim();
}

/** Genera un slug simple (lowercase, sin tildes, guiones). */
private String slugify(String s) {
    if (s == null) return "";
    String n = Normalizer.normalize(s, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "");                // saca acentos
    n = n.toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "-")           // no alfanumérico → guion
        .replaceAll("(^-|-$)", "");              // saca guiones extremos
    return n;
}
    

    public ProductDetail detailByNombre(String nombre) {
        List<Producto> variants = productoRepo.findByNombreAndCategoria(nombre,
                CategoriaProducto.HAMBURGUESA);
        if (variants.isEmpty())
            throw new NoSuchElementException("No existe menú: " + nombre);

        List<Producto> drinks = productoRepo
                .findByCategoria(CategoriaProducto.BEBIDA);

        Producto rep = variants.get(0);
        return new ProductDetail(
                normalizeTitle(rep.getNombre()),
                rep.getDescripcion(),
                rep.getFotoUrl(),
                variants,
                drinks);
    }

    private String normalizeTitle(String name) {
        int i = name.indexOf(" - ");
        return i > 0 ? name.substring(0, i) : name;
    }

    // DTOs internos de servicio
    public record MenuCard(String slug, String name, String description, String imageUrl, long fromPriceCents) {
    }

    public record ProductDetail(String name, String description, String imageUrl, List<Producto> variants,
            List<Producto> drinks) {

    }
}
