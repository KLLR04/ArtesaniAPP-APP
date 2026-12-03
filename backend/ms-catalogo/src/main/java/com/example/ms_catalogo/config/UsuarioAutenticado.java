package com.example.ms_catalogo.config;

// Datos del usuario que vienen en el token JWT emitido por ms-usuario
public record UsuarioAutenticado(
        String email,
        Integer numRut
) {
}
