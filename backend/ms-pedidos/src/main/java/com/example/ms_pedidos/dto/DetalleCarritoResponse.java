package com.example.ms_pedidos.dto;

import java.math.BigDecimal;

// Linea del carrito con los datos que muestra la app
public record DetalleCarritoResponse(
        Integer productoId,
        String nombre,
        String imagenUrl,
        BigDecimal precio,
        Integer cantidad,
        BigDecimal subtotal
) {
}
