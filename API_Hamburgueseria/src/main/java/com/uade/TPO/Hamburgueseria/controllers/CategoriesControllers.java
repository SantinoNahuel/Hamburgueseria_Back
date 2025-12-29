package com.uade.TPO.Hamburgueseria.controllers;

import java.util.ArrayList;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class CategoriesControllers {

    @GetMapping
    public ArrayList<String> getCategories() { // Quiero obtener las categorias de la hamburgueseria
        // En un caso real, esto vendría de una base de datos o servicio externo
        ArrayList<String> categories = new ArrayList<>();
        categories.add("Hamburguesas");
        categories.add("Pizzas");
        categories.add("Bebidas");
        return categories;
    }

}
