package com.uade.TPO.Hamburgueseria.controllers;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.uade.TPO.Hamburgueseria.service.*;
import com.uade.TPO.Hamburgueseria.dto.MenuCardDTO;
import com.uade.TPO.Hamburgueseria.dto.ProductDetailResponse;


@RestController // Marca la clase como controlador REST
@RequestMapping("/api") // Prefijo de las rutas (todas empiezan con /api)

public class CatalogController {
    private final CatalogService catalog; // Inyección del service

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    // GET /api/menu
    @GetMapping("/menu")
    public List<MenuCardDTO> listMenu() {
        // Pide al service los menús (burgas agrupadas)
        return catalog.listMenuCards().stream()
                .map(c -> new MenuCardDTO(
                        c.slug(),
                        c.name(),
                        c.description(),
                        c.imageUrl(),
                        c.fromPriceCents()))
                .toList();
    }

    // GET /api/menu/{nombre}
    @GetMapping("/menu/{nombre}")
    public ProductDetailResponse detail(@PathVariable String nombre) {
        // Pide al service el detalle de una burga específica
        var d = catalog.detailByNombre(nombre);

        // Transforma a DTO (para no devolver la entity directa)
        var variants = d.variants().stream()
                .map(p -> new ProductDetailResponse.VariantDTO(p.getId(), p.getPrecioCents()))
                .toList();
        var drinks = d.drinks().stream()
                .map(p -> new ProductDetailResponse.DrinkDTO(p.getId(), p.getNombre(), p.getPrecioCents()))
                .toList();

        return new ProductDetailResponse(d.name(), d.description(), d.imageUrl(), variants, drinks);
    }
}
