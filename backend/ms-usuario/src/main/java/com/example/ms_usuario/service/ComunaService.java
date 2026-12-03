
package com.example.ms_usuario.service;

import com.example.ms_usuario.model.Comuna;
import com.example.ms_usuario.model.Ciudad;
import com.example.ms_usuario.repository.ComunaRepository;
import com.example.ms_usuario.repository.CiudadRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ComunaService {

    private final ComunaRepository comunaRepository;
    private final CiudadRepository ciudadRepository;

    public ComunaService(
            ComunaRepository comunaRepository,
            CiudadRepository ciudadRepository) {
        this.comunaRepository = comunaRepository;
        this.ciudadRepository = ciudadRepository;
    }

    public List<Comuna> listar() {
        return comunaRepository.findAll();
    }

    public Comuna buscarPorId(Integer id) {
        return comunaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Comuna no encontrada"));
    }

    public Comuna guardar(Comuna comuna) {
        validarCiudad(comuna);
        comuna.setIdComuna(null);
        return comunaRepository.save(comuna);
    }

    public Comuna actualizar(Integer id, Comuna datos) {
        Comuna comuna = buscarPorId(id);

        validarCiudad(datos);

        comuna.setNombreComuna(datos.getNombreComuna());
        comuna.setCiudad(datos.getCiudad());

        return comunaRepository.save(comuna);
    }

    public void eliminar(Integer id) {
        Comuna comuna = buscarPorId(id);
        comunaRepository.delete(comuna);
    }

    private void validarCiudad(Comuna comuna) {

        if (comuna.getCiudad() == null ||
                comuna.getCiudad().getIdCiudad() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar una ciudad");
        }

        Integer idCiudad = comuna.getCiudad().getIdCiudad();

        Ciudad ciudad = ciudadRepository.findById(idCiudad)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La ciudad indicada no existe"));

        comuna.setCiudad(ciudad);
    }
}
