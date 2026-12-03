package com.example.ms_usuario.config;

import com.example.ms_usuario.model.*;
import com.example.ms_usuario.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// ==========================================
// DATOS INICIALES (solo se crean si faltan)
// - Tipos de usuario: Administrador y Cliente
// - Una region, ciudad, comunas y direccion de ejemplo
// - Las mismas cuentas iniciales que trae la app (ver LEEME.md):
//     admin@artesaniapp.cl / Admin2026!   (RUT 11111111-1)
//     ale@artesaniapp.cl   / 123456       (RUT 22222222-2)
// ==========================================
@Component
@ConditionalOnProperty(name = "app.datos-iniciales", havingValue = "true", matchIfMissing = true)
public class DatosIniciales implements CommandLineRunner {

    private final TipoUsuarioRepository tipos;
    private final RegionRepository regiones;
    private final CiudadRepository ciudades;
    private final ComunaRepository comunas;
    private final DireccionRepository direcciones;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(TipoUsuarioRepository tipos, RegionRepository regiones,
                          CiudadRepository ciudades, ComunaRepository comunas,
                          DireccionRepository direcciones, UsuarioRepository usuarios,
                          PasswordEncoder passwordEncoder) {
        this.tipos = tipos;
        this.regiones = regiones;
        this.ciudades = ciudades;
        this.comunas = comunas;
        this.direcciones = direcciones;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        TipoUsuario administrador = tipo("Administrador");
        TipoUsuario cliente = tipo("Cliente");

        Direccion direccion = null;
        if (regiones.count() == 0) {
            Region region = new Region();
            region.setNombreRegion("Región Metropolitana");
            region = regiones.save(region);

            Ciudad ciudad = new Ciudad();
            ciudad.setNombreCiudad("Santiago");
            ciudad.setRegion(region);
            ciudad = ciudades.save(ciudad);

            Comuna santiago = comuna("Santiago", ciudad);
            comuna("Providencia", ciudad);
            comuna("Ñuñoa", ciudad);

            direccion = new Direccion();
            direccion.setNombreDireccion("Avenida Libertador Bernardo O'Higgins");
            direccion.setEnumeracion("1000");
            direccion.setComuna(santiago);
            direccion = direcciones.save(direccion);
        }

        usuario(11111111, "1", "Administrador", "admin@artesaniapp.cl", "Admin2026!", administrador, direccion);
        usuario(22222222, "2", "Ale", "ale@artesaniapp.cl", "123456", cliente, direccion);
    }

    private TipoUsuario tipo(String descripcion) {
        return tipos.findFirstByDescripcionIgnoreCase(descripcion).orElseGet(() -> {
            TipoUsuario tipo = new TipoUsuario();
            tipo.setDescripcion(descripcion);
            return tipos.save(tipo);
        });
    }

    private Comuna comuna(String nombre, Ciudad ciudad) {
        Comuna comuna = new Comuna();
        comuna.setNombreComuna(nombre);
        comuna.setCiudad(ciudad);
        return comunas.save(comuna);
    }

    private void usuario(int rut, String dv, String nombre, String email, String clave,
                         TipoUsuario tipo, Direccion direccion) {
        if (usuarios.existsByEmail(email) || usuarios.existsById(rut)) return;
        Usuario usuario = new Usuario();
        usuario.setNumRut(rut);
        usuario.setDvRut(dv);
        usuario.setNombre(nombre);
        usuario.setApellido("");
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(clave));
        usuario.setTipoUsuario(tipo);
        usuario.setDireccion(direccion);
        usuario.setBloqueado(false);
        usuarios.save(usuario);
    }
}
