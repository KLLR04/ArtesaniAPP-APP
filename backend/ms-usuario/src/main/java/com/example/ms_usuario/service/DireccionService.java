package com.example.ms_usuario.service;

import com.example.ms_usuario.model.Direccion;
import com.example.ms_usuario.model.Comuna;
import com.example.ms_usuario.repository.DireccionRepository;
import com.example.ms_usuario.repository.ComunaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DireccionService {

    private final DireccionRepository direccionRepository;
    private final ComunaRepository comunaRepository;

    public DireccionService(
            DireccionRepository direccionRepository,
            ComunaRepository comunaRepository) {
        this.direccionRepository = direccionRepository;
        this.comunaRepository = comunaRepository;
    }

    public List<Direccion> listar() {
        return direccionRepository.findAll();
    }

    public Direccion buscarPorId(Integer id) {
        return direccionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Direccion no encontrada"));
    }

    public Direccion guardar(Direccion direccion) {
        validarComuna(direccion);
        direccion.setIdDireccion(null);
        return direccionRepository.save(direccion);
    }

    public Direccion actualizar(Integer id, Direccion datos) {
        Direccion direccion = buscarPorId(id);

        validarComuna(datos);

        direccion.setNombreDireccion(datos.getNombreDireccion());
        direccion.setEnumeracion(datos.getEnumeracion());
        direccion.setComuna(datos.getComuna());

        return direccionRepository.save(direccion);
    }

    public void eliminar(Integer id) {
        Direccion direccion = buscarPorId(id);
        direccionRepository.delete(direccion);
    }

    private void validarComuna(Direccion direccion) {

        if (direccion.getComuna() == null ||
                direccion.getComuna().getIdComuna() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar una comuna");
        }

        Integer idComuna = direccion.getComuna().getIdComuna();

        Comuna comuna = comunaRepository.findById(idComuna)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La comuna indicada no existe"));

        direccion.setComuna(comuna);
    }
}
