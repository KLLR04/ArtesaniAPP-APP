package com.example.ms_pedidos.repository;

import com.example.ms_pedidos.model.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Carrito> findByUsuarioNumRut(Integer usuarioNumRut);
}
