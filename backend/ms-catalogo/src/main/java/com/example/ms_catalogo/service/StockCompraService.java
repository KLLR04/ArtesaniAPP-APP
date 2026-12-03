package com.example.ms_catalogo.service;

import com.example.ms_catalogo.dto.DescuentoStockRequest;
import com.example.ms_catalogo.model.OperacionStock;
import com.example.ms_catalogo.repository.OperacionStockRepository;
import com.example.ms_catalogo.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class StockCompraService {

    private final OperacionStockRepository operaciones;
    private final ProductoRepository productos;

    public StockCompraService(OperacionStockRepository operaciones, ProductoRepository productos) {
        this.operaciones = operaciones;
        this.productos = productos;
    }

    @Transactional
    public void descontar(String operacionId, List<DescuentoStockRequest> solicitud) {
        validarId(operacionId);
        Map<Integer, Integer> cantidades = validarCantidades(solicitud);
        OperacionStock operacion = bloquearOperacion(operacionId);

        if ("C".equals(operacion.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La operación de stock está anulada");
        }
        if ("A".equals(operacion.getEstado())) {
            if (!operacion.getCantidades().equals(cantidades)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "La operación ya se utilizó con otros productos o cantidades");
            }
            return;
        }

        // Se descuentan en un orden estable para reducir bloqueos cruzados entre compras.
        for (Map.Entry<Integer, Integer> entrada : cantidades.entrySet()) {
            if (productos.descontarStock(entrada.getKey(), entrada.getValue()) != 1) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock insuficiente o producto no disponible: " + entrada.getKey());
            }
        }
        operacion.getCantidades().putAll(cantidades);
        operacion.setEstado("A");
    }

    @Transactional
    public void anular(String operacionId) {
        validarId(operacionId);
        OperacionStock operacion = bloquearOperacion(operacionId);
        if ("C".equals(operacion.getEstado())) return;

        if ("A".equals(operacion.getEstado())) {
            for (Map.Entry<Integer, Integer> entrada : new TreeMap<>(operacion.getCantidades()).entrySet()) {
                // Si el administrador borró el producto, no se crea nuevamente.
                productos.reponerStock(entrada.getKey(), entrada.getValue());
            }
        }
        // También se guarda si la anulación llegó antes que el descuento original.
        operacion.setEstado("C");
    }

    private OperacionStock bloquearOperacion(String id) {
        operaciones.crearSiNoExiste(id);
        return operaciones.buscarConBloqueo(id).orElseThrow();
    }

    private void validarId(String id) {
        try {
            if (id == null || !UUID.fromString(id).toString().equals(id)) throw new IllegalArgumentException();
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El identificador de operación debe ser un UUID válido");
        }
    }

    private Map<Integer, Integer> validarCantidades(List<DescuentoStockRequest> solicitud) {
        if (solicitud == null || solicitud.isEmpty() || solicitud.size() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La compra debe contener entre 1 y 100 líneas");
        }
        Map<Integer, Integer> cantidades = new TreeMap<>();
        for (DescuentoStockRequest item : solicitud) {
            if (item == null || item.productoId() == null || item.productoId() <= 0
                    || item.cantidad() == null || item.cantidad() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto o cantidad inválidos");
            }
            long cantidad = (long) cantidades.getOrDefault(item.productoId(), 0) + item.cantidad();
            if (cantidad > Integer.MAX_VALUE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad supera el límite permitido");
            }
            cantidades.put(item.productoId(), (int) cantidad);
        }
        return cantidades;
    }
}
