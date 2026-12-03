
package com.example.ms_usuario.service;

import com.example.ms_usuario.dto.UsuarioRegistroDTO;
import com.example.ms_usuario.model.Usuario;
import com.example.ms_usuario.model.TipoUsuario;
import com.example.ms_usuario.model.Direccion;
import com.example.ms_usuario.repository.UsuarioRepository;
import com.example.ms_usuario.repository.TipoUsuarioRepository;
import com.example.ms_usuario.repository.DireccionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final TipoUsuarioRepository tipoUsuarioRepository;
    private final DireccionRepository direccionRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            TipoUsuarioRepository tipoUsuarioRepository,
            DireccionRepository direccionRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.tipoUsuarioRepository = tipoUsuarioRepository;
        this.direccionRepository = direccionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorRut(Integer rut) {
        return usuarioRepository.findById(rut)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    public Usuario registrar(UsuarioRegistroDTO datos) {

        if (datos.numRut() == null
                || datos.dvRut() == null || datos.dvRut().isBlank()
                || datos.nombre() == null || datos.nombre().isBlank()
                || datos.apellido() == null || datos.apellido().isBlank()
                || datos.email() == null || datos.email().isBlank()
                || datos.password() == null || datos.password().isBlank()
                || datos.idDireccion() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe completar todos los campos"
            );
        }

        if (usuarioRepository.existsById(datos.numRut())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El RUT ya está registrado"
            );
        }

        if (usuarioRepository.existsByEmail(datos.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado"
            );
        }

        TipoUsuario tipoCliente = tipoUsuarioRepository.findById(2)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No existe el tipo de usuario Cliente"
                ));

        Direccion direccion = direccionRepository.findById(
                datos.idDireccion()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La dirección indicada no existe"
        ));

        Usuario usuario = new Usuario();

        usuario.setNumRut(datos.numRut());
        usuario.setDvRut(datos.dvRut());
        usuario.setNombre(datos.nombre());
        usuario.setApellido(datos.apellido());
        usuario.setEmail(datos.email());
        usuario.setPassword(
                passwordEncoder.encode(datos.password())
        );
        usuario.setTipoUsuario(tipoCliente);
        usuario.setDireccion(direccion);

        return usuarioRepository.save(usuario);
    }

    public void eliminar(Integer rut) {
        Usuario usuario = buscarPorRut(rut);
        usuarioRepository.delete(usuario);
    }
}
