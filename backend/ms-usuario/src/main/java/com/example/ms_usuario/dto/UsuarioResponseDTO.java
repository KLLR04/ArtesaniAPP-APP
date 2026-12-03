package com.example.ms_usuario.dto;

public record UsuarioResponseDTO(
        Integer numRut,
        String dvRut,
        String nombre,
        String apellido,
        String email,
        Integer idTipoUsuario,
        String rol,
        boolean administrador,
        boolean bloqueado,
        Integer idDireccion
) {
}
