
package com.example.ms_pedidos.controller;

import com.example.ms_pedidos.config.UsuarioAutenticado;
import com.example.ms_pedidos.dto.AgregarProductoCarritoRequest;
import com.example.ms_pedidos.dto.ActualizarCantidadCarritoRequest;
import com.example.ms_pedidos.dto.CarritoResponse;
import com.example.ms_pedidos.service.CarritoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/carritos")
@Tag(name = "Carrito", description = "Carrito del cliente autenticado (rol CLIENTE)")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    // ==========================================
    // CONSULTAR MI CARRITO
    // ==========================================

    @GetMapping
    @Operation(summary = "Ver mi carrito con nombre, precio, imagen, subtotales y total")
    public ResponseEntity<CarritoResponse> obtenerMiCarrito(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {

        CarritoResponse carrito =
                carritoService.obtenerOCrearCarrito(
                        usuario.numRut()
                );

        return ResponseEntity.ok(carrito);
    }

    // ==========================================
    // AGREGAR PRODUCTOS AL CARRITO
    // ==========================================

    @PostMapping("/productos")
    @Operation(summary = "Agregar un producto al carrito")
    public ResponseEntity<CarritoResponse> agregarProducto(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestBody AgregarProductoCarritoRequest datos) {

        CarritoResponse carrito =
                carritoService.agregarProducto(
                        usuario.numRut(),
                        datos.productoId(),
                        datos.cantidad()
                );

        return ResponseEntity.ok(carrito);
    }

    // ==========================================
    // ACTUALIZAR CANTIDAD DE UN PRODUCTO
    // ==========================================

    @PutMapping("/productos/{productoId}")
    @Operation(summary = "Cambiar la cantidad de un producto")
    public ResponseEntity<CarritoResponse> actualizarCantidad(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer productoId,
            @RequestBody ActualizarCantidadCarritoRequest datos) {

        CarritoResponse carrito =
                carritoService.actualizarCantidad(
                        usuario.numRut(),
                        productoId,
                        datos.cantidad()
                );

        return ResponseEntity.ok(carrito);
    }

    // ==========================================
    // VACIAR MI CARRITO
    // ==========================================

    @DeleteMapping
    @Operation(summary = "Vaciar mi carrito")
    public ResponseEntity<CarritoResponse> vaciarCarrito(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {

        return ResponseEntity.ok(
                carritoService.vaciarCarrito(usuario.numRut())
        );
    }

    // ==========================================
    // ELIMINAR PRODUCTO DEL CARRITO
    // ==========================================

    @DeleteMapping("/productos/{productoId}")
    @Operation(summary = "Quitar un producto del carrito")
    public ResponseEntity<CarritoResponse> eliminarProducto(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer productoId) {

        CarritoResponse carrito =
                carritoService.eliminarProducto(
                        usuario.numRut(),
                        productoId
                );

        return ResponseEntity.ok(carrito);
    }
}
