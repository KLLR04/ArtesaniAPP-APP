package com.example.ms_pedidos.service;

import com.example.ms_pedidos.repository.CompraStockPendienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Instant;

@Component
public class RecuperacionCompras {
    private static final Logger log = LoggerFactory.getLogger(RecuperacionCompras.class);
    private final CompraStockPendienteRepository pendientes;
    private final CompraStockService stock;

    public RecuperacionCompras(CompraStockPendienteRepository pendientes, CompraStockService stock) {
        this.pendientes = pendientes;
        this.stock = stock;
    }

    @Scheduled(fixedDelayString = "${compras.recuperacion.intervalo-ms:30000}", initialDelayString = "${compras.recuperacion.inicio-ms:30000}")
    public void recuperar() {
        // La compra retiene el bloqueo de su fila mientras sigue ejecutándose.
        for (String id : pendientes.pendientesAnteriores(Instant.now().minusSeconds(60))) {
            try { stock.compensar(id); }
            catch (RuntimeException error) { log.warn("Stock pendiente de recuperar para operacion {}. Se reintentara.", id); }
        }
    }
}
