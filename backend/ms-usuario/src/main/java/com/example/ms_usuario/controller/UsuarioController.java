package com.example.ms_usuario.controller;

import com.example.ms_usuario.dto.UsuarioRegistroDTO;
import com.example.ms_usuario.dto.UsuarioResponseDTO;
import com.example.ms_usuario.model.Usuario;
import com.example.ms_usuario.service.UsuarioService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.listar()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @GetMapping("/{rut}")
    public UsuarioResponseDTO buscarPorRut(
            @PathVariable Integer rut) {

        return convertirDTO(usuarioService.buscarPorRut(rut));
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponseDTO registrar(
            @RequestBody UsuarioRegistroDTO datos) {

        Usuario usuario = usuarioService.registrar(datos);

        return convertirDTO(usuario);
    }

    private UsuarioResponseDTO convertirDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getNumRut(),
                usuario.getDvRut(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getTipoUsuario().getIdTipoUsuario(),
                usuario.getDireccion().getIdDireccion()
        );
    }
}
