package com.example.ms_usuario.service;

import com.example.ms_usuario.dto.UsuarioActualizarDTO;
import com.example.ms_usuario.dto.UsuarioRegistroDTO;
import com.example.ms_usuario.model.Direccion;
import com.example.ms_usuario.model.TipoUsuario;
import com.example.ms_usuario.model.Usuario;
import com.example.ms_usuario.repository.DireccionRepository;
import com.example.ms_usuario.repository.TipoUsuarioRepository;
import com.example.ms_usuario.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class UsuarioService {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");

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

    // ==========================================
    // LISTAR / BUSCAR USUARIOS (ADMINISTRADOR)
    // ==========================================
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listar();
        }
        return usuarioRepository.buscar(texto.trim());
    }

    public Usuario buscarPorRut(Integer rut) {
        return usuarioRepository.findById(rut)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(normalizarEmail(email))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    // ==========================================
    // REGISTRO DE CLIENTES
    // (la app solo crea clientes; el rol no se elige)
    // ==========================================
    @Transactional
    public Usuario registrar(UsuarioRegistroDTO datos) {
        if (datos == null || datos.numRut() == null
                || datos.dvRut() == null || datos.dvRut().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar el RUT"
            );
        }
        validarRut(datos.numRut(), datos.dvRut());
        String nombre = validarNombre(datos.nombre());
        String email = validarEmail(datos.email());
        validarPassword(datos.password());

        if (usuarioRepository.existsById(datos.numRut())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El RUT ya está registrado"
            );
        }

        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo"
            );
        }

        TipoUsuario tipoCliente = tipoUsuarioRepository
                .findFirstByDescripcionIgnoreCase("Cliente")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No existe el tipo de usuario Cliente"
                ));

        Usuario usuario = new Usuario();
        usuario.setNumRut(datos.numRut());
        usuario.setDvRut(datos.dvRut().trim().toUpperCase(Locale.ROOT));
        usuario.setNombre(nombre);
        usuario.setApellido(validarApellido(datos.apellido()));
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        usuario.setTipoUsuario(tipoCliente);
        usuario.setDireccion(obtenerDireccion(datos.idDireccion()));
        usuario.setBloqueado(false);

        return usuarioRepository.save(usuario);
    }

    // ==========================================
    // ACTUALIZAR DATOS DE UNA CUENTA
    // ==========================================
    @Transactional
    public Usuario actualizar(Integer rut, UsuarioActualizarDTO datos) {
        Usuario usuario = buscarPorRut(rut);
        if (datos == null) {
            return usuario;
        }
        if (datos.nombre() != null) {
            usuario.setNombre(validarNombre(datos.nombre()));
        }
        if (datos.apellido() != null) {
            usuario.setApellido(validarApellido(datos.apellido()));
        }
        if (datos.email() != null) {
            String email = validarEmail(datos.email());
            if (!email.equals(usuario.getEmail())
                    && usuarioRepository.existsByEmail(email)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ya existe una cuenta con ese correo"
                );
            }
            usuario.setEmail(email);
        }
        if (datos.password() != null && !datos.password().isEmpty()) {
            validarPassword(datos.password());
            usuario.setPassword(passwordEncoder.encode(datos.password()));
        }
        if (datos.idDireccion() != null) {
            usuario.setDireccion(obtenerDireccion(datos.idDireccion()));
        }
        return usuarioRepository.save(usuario);
    }

    // ==========================================
    // BLOQUEAR / HABILITAR (mismas reglas que la app)
    // ==========================================
    @Transactional
    public Usuario cambiarBloqueo(Integer rut, Boolean bloquear) {
        if (bloquear == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar si el usuario queda bloqueado (true/false)"
            );
        }
        Usuario usuario = buscarPorRut(rut);
        if (usuario.esAdministrador()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes bloquear una cuenta administradora"
            );
        }
        usuario.setBloqueado(bloquear);
        return usuarioRepository.save(usuario);
    }

    // ==========================================
    // ELIMINAR USUARIO (ADMINISTRADOR)
    // ==========================================
    @Transactional
    public void eliminar(Integer rut) {
        Usuario usuario = buscarPorRut(rut);
        if (usuario.esAdministrador()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes eliminar una cuenta administradora"
            );
        }
        usuarioRepository.delete(usuario);
    }

    // ==========================================
    // VALIDACIONES
    // ==========================================
    public static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private String validarNombre(String nombre) {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.length() < 2 || limpio.length() > 80) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa un nombre de 2 a 80 caracteres"
            );
        }
        return limpio;
    }

    private String validarApellido(String apellido) {
        String limpio = apellido == null ? "" : apellido.trim();
        if (limpio.length() > 30) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El apellido admite hasta 30 caracteres"
            );
        }
        return limpio;
    }

    private String validarEmail(String email) {
        String limpio = normalizarEmail(email);
        if (limpio.length() > 100 || !EMAIL.matcher(limpio).matches()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingresa un correo válido"
            );
        }
        return limpio;
    }

    private void validarPassword(String password) {
        if (password == null || password.length() < 6 || password.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener entre 6 y 100 caracteres"
            );
        }
    }

    // Digito verificador chileno (modulo 11)
    static void validarRut(Integer numRut, String dv) {
        if (numRut == null || numRut < 1_000_000 || numRut > 99_999_999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El RUT no es válido");
        }
        int suma = 0;
        int factor = 2;
        for (int resto = numRut; resto > 0; resto /= 10) {
            suma += (resto % 10) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int calculado = 11 - (suma % 11);
        String esperado = calculado == 11 ? "0" : calculado == 10 ? "K" : String.valueOf(calculado);
        if (!esperado.equalsIgnoreCase(dv.trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El dígito verificador del RUT no es válido");
        }
    }

    private Direccion obtenerDireccion(Integer idDireccion) {
        if (idDireccion == null) {
            return null;
        }
        return direccionRepository.findById(idDireccion)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La dirección indicada no existe"
                ));
    }
}
