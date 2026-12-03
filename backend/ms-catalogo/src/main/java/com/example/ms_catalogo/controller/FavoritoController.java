package com.example.ms_catalogo.controller;

import com.example.ms_catalogo.config.UsuarioAutenticado;
import com.example.ms_catalogo.model.Producto;
import com.example.ms_catalogo.service.FavoritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favoritos")
@Tag(name = "Favoritos", description = "Productos favoritos del usuario autenticado")
public class FavoritoController {

    private final FavoritoService favoritoService;

    public FavoritoController(FavoritoService favoritoService) {
        this.favoritoService = favoritoService;
    }

    @GetMapping
    @Operation(summary = "Listar mis productos favoritos")
    public ResponseEntity<List<Producto>> listarMisFavoritos(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(
                favoritoService.listarFavoritos(usuario.numRut())
        );
    }

    @PostMapping("/{idProducto}")
    @Operation(summary = "Agregar un producto a mis favoritos")
    public ResponseEntity<List<Producto>> agregarFavorito(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer idProducto) {
        return ResponseEntity.ok(
                favoritoService.agregarFavorito(usuario.numRut(), idProducto)
        );
    }

    @DeleteMapping("/{idProducto}")
    @Operation(summary = "Quitar un producto de mis favoritos")
    public ResponseEntity<List<Producto>> quitarFavorito(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable Integer idProducto) {
        return ResponseEntity.ok(
                favoritoService.quitarFavorito(usuario.numRut(), idProducto)
        );
    }
}
