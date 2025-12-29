package com.uade.TPO.Hamburgueseria.service;

import org.springframework.stereotype.Service;
import com.uade.TPO.Hamburgueseria.dto.*;
import com.uade.TPO.Hamburgueseria.repository.*;
import com.uade.TPO.Hamburgueseria.entity.*;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Optional;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrdenService {
    private final OrdenRepository ordenRepo;
    private final ProductoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;

    // 1. AGREGADO: Inyectamos el servicio de descuentos
    private final CodigoDescuentoService descuentoService;

    @Transactional
    public OrderDTO confirmarOrden(String userEmail, CreateOrderRequest req, String idempotencyKey) {
        Usuario u = usuarioRepo.findByMail(userEmail).orElseThrow();

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            idempotencyKey = UUID.randomUUID().toString();
        }

        Optional<Orden> existente = ordenRepo.findByIdempotencyKey(idempotencyKey);
        if (existente.isPresent()) {
            return toDTO(existente.get());
        }

        Orden o = new Orden();
        o.setUsuario(u);
        o.setStatus(OrderStatus.DRAFT);
        o.setDiscountCode(req.discountCode());
        o.setIdempotencyKey(idempotencyKey);
        o.setCreatedAt(LocalDateTime.now());

        o.setItems(new java.util.ArrayList<>());

        long subtotal = 0;

        for (CreateOrderItem it : req.items()) {
            Producto p = productoRepo.findById(it.productoId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

            int qty = Math.max(1, it.qty());
            int ok = productoRepo.tryReserve(p.getId(), qty);
            if (ok == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sin stock: " + p.getNombre());
            }

            Integer unit = p.getPrecioCents();
            long line = (long) unit * qty;

            OrdenItem oi = new OrdenItem();
            oi.setOrden(o);
            oi.setProducto(p);
            oi.setCantidad(qty);
            oi.setUnitPrecioCents(unit);
            oi.setLineTotalCents(line);

            o.getItems().add(oi);

            subtotal += line;
        }

        o.setSubtotalCents(subtotal);
        Integer discountPercent = req.discountPercent();
        int pct = discountPercent == null ? 0 : Math.max(0, Math.min(discountPercent, 100));
        long discount = (subtotal * pct) / 100L;
        o.setDiscountCents(discount);

        long shipping = (req.shippingType() != null && req.shippingType().equalsIgnoreCase("delivery")) ? 500L : 0L;
        o.setShippingCents(shipping);
        o.setShippingtype(req.shippingType());

        long total = subtotal - discount + shipping;
        o.setTotalCents(total);

        o.setStatus(OrderStatus.CONFIRMED);
        o.setConfirmedAt(LocalDateTime.now());

        // --- 2. AGREGADO: RESTAR USO DEL CÓDIGO ---
        if (req.discountCode() != null && !req.discountCode().isBlank()) {
            descuentoService.consumirCodigo(req.discountCode());
        }
        // ------------------------------------------

        try {
            Orden saved = ordenRepo.save(o);
            return toDTO(saved);
        } catch (DataIntegrityViolationException e) {
            return toDTO(ordenRepo.findByIdempotencyKey(idempotencyKey).orElseThrow());
        }
    }

    // ... resto de tus métodos getOrden, getOrderDTOsForUser, listarUltimas ...
    // ... resto de tu método toDTO ...
    // (Manten el resto igual que antes)

    public OrderDTO getOrden(long id) {
        return toDTO(ordenRepo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    public List<OrderDTO> getOrderDTOsForUser(String email) {
        Usuario u = usuarioRepo.findByMail(email).orElseThrow();
        return ordenRepo.findByUsuarioIdOrderByCreatedAtDesc(u.getId()).stream().map(this::toDTO).toList();
    }

    public List<OrderDTO> listarUltimas() {
        return ordenRepo.findTop10ByOrderByCreatedAtDesc().stream().map(this::toDTO).toList();
    }

    private OrderDTO toDTO(Orden o) {
        var items = o.getItems().stream().map(oi -> new OrderItemDTO(
                oi.getProducto().getId(), oi.getProducto().getNombre(), oi.getProducto().getFotoUrl(), oi.getCantidad(),
                oi.getUnitPrecioCents(),
                oi.getLineTotalCents())).toList();

        String userMail = "Desconocido";
        try {
            if (o.getUsuario() != null)
                userMail = o.getUsuario().getMail();
        } catch (Exception e) {
            userMail = "Usuario Eliminado";
        }

        return new OrderDTO(
                o.getId(), o.getStatus().name(), o.getShippingtype(), o.getSubtotalCents(), o.getDiscountPercent(),
                o.getDiscountCents(), o.getShippingCents(), o.getTotalCents(), o.getDiscountCode(),
                o.getCreatedAt() != null ? o.getCreatedAt().toString() : null, items, userMail);
    }
}
