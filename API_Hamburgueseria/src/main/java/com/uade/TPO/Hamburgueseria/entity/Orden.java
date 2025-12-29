package com.uade.TPO.Hamburgueseria.entity;

import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.time.LocalDateTime;
import java.util.ArrayList;

import jakarta.persistence.*;

@Entity
@Table(name = "ordenes")
@Getter
@Setter
public class Orden {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) private Usuario usuario;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.DRAFT;

    private String shippingtype;
    private Long subtotalCents = 0L;
    private Integer discountPercent;       // nullable
    private Long discountCents = 0L;
    private Long shippingCents = 0L;
    private Long totalCents = 0L;
    private String discountCode;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime confirmedAt;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrdenItem> items = new ArrayList<>();
    @Column(name = "idempotency_key", unique = true, length = 64)
    private String idempotencyKey;
}
