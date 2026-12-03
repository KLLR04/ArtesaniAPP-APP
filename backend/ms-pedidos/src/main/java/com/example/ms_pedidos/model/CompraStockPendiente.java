package com.example.ms_pedidos.model;

import jakarta.persistence.*;
import java.time.Instant;

// Permite recuperar un descuento de stock si el proceso se interrumpe durante la compra.
@Entity
@Table(name = "COMPRA_STOCK_PENDIENTE")
public class CompraStockPendiente {
    @Id
    @Column(length = 36)
    private String operacionId;
    @Column(nullable = false)
    private Integer pedidoId;
    @Column(nullable = false)
    private Instant creadaEn;

    public CompraStockPendiente() { }
    public CompraStockPendiente(String operacionId, Integer pedidoId) {
        this.operacionId = operacionId;
        this.pedidoId = pedidoId;
        this.creadaEn = Instant.now();
    }
    public String getOperacionId() { return operacionId; }
    public Integer getPedidoId() { return pedidoId; }
    public Instant getCreadaEn() { return creadaEn; }
}
