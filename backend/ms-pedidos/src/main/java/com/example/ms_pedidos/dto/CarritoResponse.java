package com.example.ms_pedidos.dto;

import java.util.List;

public record CarritoResponse(
        Integer idCarrito,
        List<DetalleCarritoResponse> productos
) {
}
