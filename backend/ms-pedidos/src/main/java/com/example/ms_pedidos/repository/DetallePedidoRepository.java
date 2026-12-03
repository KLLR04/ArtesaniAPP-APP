package com.example.ms_pedidos.repository;

import com.example.ms_pedidos.model.DetallePedido;
import com.example.ms_pedidos.model.DetallePedidoId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetallePedidoRepository
        extends JpaRepository<DetallePedido, DetallePedidoId> {

    List<DetallePedido> findByPedido_IdPedido(Integer idPedido);
}
