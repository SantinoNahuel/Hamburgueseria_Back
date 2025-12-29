package com.uade.TPO.Hamburgueseria.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

import com.uade.TPO.Hamburgueseria.dto.CodigoRequest;
import com.uade.TPO.Hamburgueseria.dto.GenerarDescuentoRequest;
import com.uade.TPO.Hamburgueseria.service.CodigoDescuentoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/codigoDescuento")
public class CodigoDescuentoController {

    @Autowired
    private CodigoDescuentoService codigoDescuentoService;

    // Generar codigo nuevo
    @PostMapping("/generar")
    public ResponseEntity<?> generar(@RequestBody GenerarDescuentoRequest req) {
        int valor = req.valor();
        int cantUsos = req.cantUsos();
        return ResponseEntity.ok(codigoDescuentoService.generarCodigoDescuento(valor, cantUsos));
    }

    // Devolver todos los codigos
    @GetMapping
    public List<String> listarCodigos() {
        return codigoDescuentoService.listarCodigos();
    }

    // Consultar cuantos usos
    @PostMapping("/cantidadUsos")
    public String cantidadUsos(@RequestBody @Valid CodigoRequest req) {
        int cant = codigoDescuentoService.cantidadUsos(req.codigo());
        return "Cantidad de usos: " + cant;
    }

    // Consultar si tiene usos
    @PostMapping("/tieneUsos")
    public Boolean tieneUsos(@RequestBody @Valid CodigoRequest req) {
        int cant = codigoDescuentoService.tieneUsos(req.codigo());
        return cant != 0;
    }

    // Obtener el valor de descuento de un código (porcentaje)
    @PostMapping("/obtenerValor")
    public ResponseEntity<?> obtenerValor(@RequestBody @Valid CodigoRequest req) {
        int valor = codigoDescuentoService.codigoValido(req.codigo());
        if (valor == 100) {
            // 100 significa que no existe el código
            return ResponseEntity.badRequest().body("Código no válido");
        }
        // Devolver JSON con el porcentaje
        return ResponseEntity.ok(new DescuentoResponse(valor, req.codigo()));
    }

    // DTO interno para la respuesta
    private record DescuentoResponse(int valor, String codigo) {

    }
}
