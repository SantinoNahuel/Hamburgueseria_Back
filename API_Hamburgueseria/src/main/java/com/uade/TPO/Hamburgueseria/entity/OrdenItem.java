package com.uade.TPO.Hamburgueseria.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;

@Entity
@Table(name = "orden_items")
@Getter
@Setter
public class OrdenItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY) private Orden orden;
    @ManyToOne(fetch = FetchType.LAZY) private Producto producto;

    private Integer cantidad;
    private long unitPrecioCents;
    private long lineTotalCents;

    // Getters and Setters
}
