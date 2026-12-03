package com.example.ms_pedidos.controller;

import com.example.ms_pedidos.config.UsuarioAutenticado;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
public class PruebaAuthController {

    @GetMapping("/prueba-auth")
    public ResponseEntity<Map<String, Object>> probarAutenticacion(
            @AuthenticationPrincipal UsuarioAutenticado usuario) {

        return ResponseEntity.ok(
                Map.of(
                        "mensaje", "Autenticacion correcta",
                        "email", usuario.email(),
                        "numRut", usuario.numRut()
                )
        );
    }
}
