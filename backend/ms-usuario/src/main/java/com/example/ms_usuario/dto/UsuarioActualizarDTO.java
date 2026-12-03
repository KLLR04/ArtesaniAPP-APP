package com.example.ms_usuario.dto;

// Datos editables de una cuenta. Los campos nulos se conservan.
// password solo se cambia si viene informada.
public record UsuarioActualizarDTO(
        String nombre,
        String apellido,
        String email,
        String password,
        Integer idDireccion
) {
}
