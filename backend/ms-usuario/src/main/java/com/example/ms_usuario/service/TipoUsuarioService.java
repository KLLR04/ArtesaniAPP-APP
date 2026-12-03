package com.example.ms_usuario.service;

import com.example.ms_usuario.model.TipoUsuario;
import com.example.ms_usuario.repository.TipoUsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class TipoUsuarioService {

    private final TipoUsuarioRepository repository;

    public TipoUsuarioService(TipoUsuarioRepository repository) {
        this.repository = repository;
    }

    public List<TipoUsuario> listar() {
        return repository.findAll();
    }

    public TipoUsuario buscarPorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tipo de usuario no encontrado"
                ));
    }

    public TipoUsuario guardar(TipoUsuario tipoUsuario) {
        tipoUsuario.setIdTipoUsuario(null);
        return repository.save(tipoUsuario);
    }

    public TipoUsuario actualizar(Integer id, TipoUsuario datos) {
        TipoUsuario existente = buscarPorId(id);
        existente.setDescripcion(datos.getDescripcion());
        return repository.save(existente);
    }

    public void eliminar(Integer id) {
        TipoUsuario existente = buscarPorId(id);
        repository.delete(existente);
    }
}
