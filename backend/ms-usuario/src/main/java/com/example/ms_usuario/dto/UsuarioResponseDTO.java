
package com.example.ms_usuario.dto;

public record UsuarioResponseDTO(
        Integer numRut,
        String dvRut,
        String nombre,
        String apellido,
        String email,
        Integer idTipoUsuario,
        Integer idDireccion
) {
}
