package com.example.ms_pedidos.repository;

import com.example.ms_pedidos.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByUsuarioNumRut(Integer usuarioNumRut);

    List<Pedido> findByEstado(String estado);
}
