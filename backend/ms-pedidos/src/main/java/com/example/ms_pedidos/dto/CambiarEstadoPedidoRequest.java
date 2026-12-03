package com.example.ms_pedidos.dto;

// P = Pendiente, E = Enviado, R = Recibido
public record CambiarEstadoPedidoRequest(
        String estado
) {
}
