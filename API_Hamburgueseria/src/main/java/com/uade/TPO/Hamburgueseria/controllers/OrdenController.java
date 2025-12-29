package com.uade.TPO.Hamburgueseria.controllers;

import org.springframework.web.bind.annotation.*;
import com.uade.TPO.Hamburgueseria.service.OrdenService;
import com.uade.TPO.Hamburgueseria.dto.CreateOrderRequest;
import com.uade.TPO.Hamburgueseria.dto.OrderDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize; // Importante
import java.util.List;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService ordenService;

    @PostMapping("/confirm")
    public ResponseEntity<OrderDTO> confirmarOrden(
            @RequestBody CreateOrderRequest req,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempKey,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user) {
        return ResponseEntity.ok(ordenService.confirmarOrden(user.getUsername(), req, idempKey));
    }

    @GetMapping("/{id}")
    public OrderDTO ver(@PathVariable Long id) {
        return ordenService.getOrden(id);
    }

    @GetMapping("/mine")
    public List<OrderDTO> misOrdenes(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails user) {
        return ordenService.getOrderDTOsForUser(user.getUsername());
    }

    // --- NUEVO ENDPOINT ADMIN ---
    @GetMapping
    public ResponseEntity<List<OrderDTO>> listarTodas() {
        return ResponseEntity.ok(ordenService.listarUltimas());
    }
}
