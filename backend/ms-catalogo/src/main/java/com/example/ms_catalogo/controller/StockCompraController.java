package com.example.ms_catalogo.controller;

import com.example.ms_catalogo.dto.DescuentoStockRequest;
import com.example.ms_catalogo.service.StockCompraService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/productos/stock")
public class StockCompraController {

    private final StockCompraService stock;

    public StockCompraController(StockCompraService stock) { this.stock = stock; }

    @PostMapping("/{operacionId}/descontar")
    public ResponseEntity<Void> descontar(@PathVariable String operacionId,
            @RequestBody List<DescuentoStockRequest> productos) {
        stock.descontar(operacionId, productos);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{operacionId}/anular")
    public ResponseEntity<Void> anular(@PathVariable String operacionId) {
        stock.anular(operacionId);
        return ResponseEntity.noContent().build();
    }
}
