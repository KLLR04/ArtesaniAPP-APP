package com.example.ms_pedidos.dto;

import java.math.BigDecimal;
import java.util.List;

public record CarritoResponse(
        Integer idCarrito,
        List<DetalleCarritoResponse> productos,
        Integer unidades,
        BigDecimal total
) {
}
