package com.example.ms_pedidos.service;

import com.example.ms_pedidos.model.CompraStockPendiente;
import com.example.ms_pedidos.repository.CompraStockPendienteRepository;
import com.example.ms_pedidos.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.UUID;

@Service
public class CompraStockService {
    private final CompraStockPendienteRepository pendientes;
    private final PedidoRepository pedidos;
    private final CatalogoClient catalogo;

    public CompraStockService(CompraStockPendienteRepository pendientes, PedidoRepository pedidos, CatalogoClient catalogo) {
        this.pendientes = pendientes;
        this.pedidos = pedidos;
        this.catalogo = catalogo;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String registrar(Integer pedidoId) {
        String id = UUID.randomUUID().toString();
        pendientes.saveAndFlush(new CompraStockPendiente(id, pedidoId));
        return id;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void bloquear(String id) {
        pendientes.bloquear(id).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.CONFLICT, "La compra fue interrumpida. Vuelve a intentarlo."));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void completar(String id) {
        pendientes.deleteById(id);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void compensar(String id) {
        var pendiente = pendientes.bloquear(id).orElse(null);
        if (pendiente == null) return;
        // Una compra confirmada no debe devolver stock, aunque se reintente la recuperación.
        if (!pedidos.existsById(pendiente.getPedidoId())) catalogo.anularStock(id);
        pendientes.delete(pendiente);
    }
}
