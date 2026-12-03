package com.example.ms_pedidos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Estados: P = Pendiente, E = Enviado, R = Recibido
public record PedidoResponse(
        Integer idPedido,
        Integer usuarioNumRut,
        LocalDate fechaPedido,
        String estado,
        BigDecimal totalAPagar,
        Integer unidades,
        // Ej: "Figura de madera x2, Vasija de greda x1" (como el historial de la app)
        String resumen,
        List<DetallePedidoResponse> productos
) {
}
