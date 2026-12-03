package com.example.ms_catalogo.repository;

import com.example.ms_catalogo.model.OperacionStock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OperacionStockRepository extends JpaRepository<OperacionStock, String> {

    // Dos peticiones de la misma operación comparten la misma fila y el mismo bloqueo.
    @Modifying
    @Query(value = "INSERT IGNORE INTO OPERACION_STOCK (operacion_id, estado) VALUES (:id, 'P')", nativeQuery = true)
    void crearSiNoExiste(@Param("id") String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OperacionStock o WHERE o.operacionId = :id")
    Optional<OperacionStock> buscarConBloqueo(@Param("id") String id);
}
