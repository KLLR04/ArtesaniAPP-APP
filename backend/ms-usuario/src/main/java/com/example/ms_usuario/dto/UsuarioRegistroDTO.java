package com.example.ms_usuario.dto;

public record UsuarioRegistroDTO(
        Integer numRut,
        String dvRut,
        String nombre,
        String apellido,
        String email,
        String password,
        Integer idDireccion
) {
}
