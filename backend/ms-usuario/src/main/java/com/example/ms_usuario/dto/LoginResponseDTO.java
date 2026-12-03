package com.example.ms_usuario.dto;

public record LoginResponseDTO(
        String token,
        String tipo,
        Integer numRut,
        String nombre,
        String apellido,
        String email,
        String rol
) {
}
