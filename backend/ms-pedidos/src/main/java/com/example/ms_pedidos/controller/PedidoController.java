package com.example.ms_pedidos.controller;

import com.example.ms_pedidos.config.UsuarioAutenticado;
import com.example.ms_pedidos.dto.CambiarEstadoPedidoRequest;
import com.example.ms_pedidos.dto.PedidoResponse;
import com.example.ms_pedidos.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Compra desde el carrito, historial y administracion de pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // ==========================================
    // CREAR PEDIDO DESDE EL CARRITO (CLIENTE)
    // ==========================================
    @PostMapping
    @Operation(summary = "Confirmar compra: crea el pedido con el carrito, descuenta stock y vacia el carrito (CLIENTE)")
    public ResponseEntity<PedidoResponse> crearPedido(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        PedidoResponse pedido =
                pedidoService.crearPedido(usuario.numRut());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pedido);
    }

    // ==========================================
    // HISTORIAL DE MIS PEDIDOS
    // ==========================================
    @GetMapping
    @Operation(summary = "Mis compras, de la mas reciente a la mas antigua")
    public ResponseEntity<List<PedidoResponse>> obtenerMisPedidos(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(
                pedidoService.obtenerMisPedidos(usuario.numRut())
        );
    }

    @GetMapping("/{idPedido}")
    @Operation(summary = "Ver uno de mis pedidos")
    public ResponseEntity<PedidoResponse> obtenerPedidoPorId(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer idPedido) {
        return ResponseEntity.ok(
                pedidoService.obtenerPedidoPorId(usuario.numRut(), idPedido)
        );
    }

    // ==========================================
    // ADMINISTRACION (ADMINISTRADOR)
    // ==========================================
    @GetMapping("/admin")
    @Operation(summary = "Listar todos los pedidos (ADMINISTRADOR)")
    public ResponseEntity<List<PedidoResponse>> listarTodos(
            @Parameter(description = "Filtrar por estado: P, E o R (opcional)")
            @RequestParam(name = "estado", required = false) String estado) {
        return ResponseEntity.ok(pedidoService.listarTodos(estado));
    }

    @GetMapping("/admin/{idPedido}")
    @Operation(summary = "Ver cualquier pedido (ADMINISTRADOR)")
    public ResponseEntity<PedidoResponse> obtenerPedidoAdmin(
            @PathVariable Integer idPedido) {
        return ResponseEntity.ok(pedidoService.obtenerPedidoAdmin(idPedido));
    }

    @PatchMapping("/{idPedido}/estado")
    @Operation(summary = "Cambiar estado del pedido (ADMINISTRADOR)",
            description = "Body: {\"estado\":\"E\"}. P = Pendiente, E = Enviado, R = Recibido")
    public ResponseEntity<PedidoResponse> cambiarEstado(
            @PathVariable Integer idPedido,
            @RequestBody CambiarEstadoPedidoRequest datos) {
        return ResponseEntity.ok(
                pedidoService.cambiarEstado(idPedido, datos == null ? null : datos.estado())
        );
    }
}
