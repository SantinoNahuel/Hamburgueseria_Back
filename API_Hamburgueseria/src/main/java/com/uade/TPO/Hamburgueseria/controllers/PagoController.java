package com.uade.TPO.Hamburgueseria.controllers;
import com.uade.TPO.Hamburgueseria.service.PagoService;
import com.uade.TPO.Hamburgueseria.entity.Pago;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/pagos")
public class PagoController {
    private final PagoService pagoService;
    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }
    @PostMapping
    public String Pagar(@RequestBody Pago pago) {
        boolean exito = pagoService.realizarPago(pago);
        if (exito) {
            return "Pago realizado con exito";
        } else {
            return "Error al procesar el pago";
        }
    }

}
