package com.example.ms_pedidos.repository;

import com.example.ms_pedidos.model.CompraStockPendiente;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CompraStockPendienteRepository extends JpaRepository<CompraStockPendiente, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from CompraStockPendiente p where p.operacionId = :id")
    Optional<CompraStockPendiente> bloquear(@Param("id") String id);

    @Query("select p.operacionId from CompraStockPendiente p where p.creadaEn < :corte")
    List<String> pendientesAnteriores(@Param("corte") Instant corte);
}
