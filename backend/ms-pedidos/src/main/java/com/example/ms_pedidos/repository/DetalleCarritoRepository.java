package com.example.ms_pedidos.repository;

import com.example.ms_pedidos.model.DetalleCarrito;
import com.example.ms_pedidos.model.DetalleCarritoId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleCarritoRepository
        extends JpaRepository<DetalleCarrito, DetalleCarritoId> {

    List<DetalleCarrito> findByCarrito_IdCarrito(Integer idCarrito);
}
