package com.example.ms_usuario.service;

import com.example.ms_usuario.model.Ciudad;
import com.example.ms_usuario.repository.CiudadRepository;
import com.example.ms_usuario.repository.RegionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CiudadService {

    private final CiudadRepository ciudadRepository;
    private final RegionRepository regionRepository;

    public CiudadService(
            CiudadRepository ciudadRepository,
            RegionRepository regionRepository) {
        this.ciudadRepository = ciudadRepository;
        this.regionRepository = regionRepository;
    }

    public List<Ciudad> listar() {
        return ciudadRepository.findAll();
    }

    public Ciudad buscarPorId(Integer id) {
        return ciudadRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ciudad no encontrada"));
    }

    public Ciudad guardar(Ciudad ciudad) {
        validarRegion(ciudad);
        ciudad.setIdCiudad(null);
        return ciudadRepository.save(ciudad);
    }

    public Ciudad actualizar(Integer id, Ciudad datos) {
        Ciudad ciudad = buscarPorId(id);

        validarRegion(datos);

        ciudad.setNombreCiudad(datos.getNombreCiudad());
        ciudad.setRegion(datos.getRegion());

        return ciudadRepository.save(ciudad);
    }

    public void eliminar(Integer id) {
        Ciudad ciudad = buscarPorId(id);
        ciudadRepository.delete(ciudad);
    }

    private void validarRegion(Ciudad ciudad) {
        if (ciudad.getRegion() == null ||
                ciudad.getRegion().getIdRegion() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Debe indicar una region");
        }

        Integer idRegion = ciudad.getRegion().getIdRegion();

        ciudad.setRegion(
                regionRepository.findById(idRegion)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "La region indicada no existe"))
        );
    }
}
