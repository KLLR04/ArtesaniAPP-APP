package com.example.ms_usuario.dto;

public record LoginResponseDTO(
        String token,
        String tipo,
        Integer numRut,
        String nombre,
        String apellido,
        String email,
        String rol,
        // La app abre el panel de administracion cuando es true
        boolean administrador
) {
}
