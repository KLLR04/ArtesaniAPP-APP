
package com.example.ms_pedidos.controller;

import com.example.ms_pedidos.config.UsuarioAutenticado;
import com.example.ms_pedidos.dto.PedidoResponse;
import com.example.ms_pedidos.service.PedidoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // ==========================================
    // CREAR PEDIDO DESDE EL CARRITO
    // ==========================================

    @PostMapping
    public ResponseEntity<PedidoResponse> crearPedido(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {

        PedidoResponse pedido =
                pedidoService.crearPedido(usuario.numRut());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pedido);
    }

    // ==========================================
    // CONSULTAR HISTORIAL DE MIS PEDIDOS
    // ==========================================

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> obtenerMisPedidos(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {

        List<PedidoResponse> pedidos =
                pedidoService.obtenerMisPedidos(
                        usuario.numRut()
                );

        return ResponseEntity.ok(pedidos);
    }

    // ==========================================
    // CONSULTAR UN PEDIDO POR SU ID
    // ==========================================

    @GetMapping("/{idPedido}")
    public ResponseEntity<PedidoResponse> obtenerPedidoPorId(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer idPedido) {

        PedidoResponse pedido =
                pedidoService.obtenerPedidoPorId(
                        usuario.numRut(),
                        idPedido
                );

        return ResponseEntity.ok(pedido);
    }
}
