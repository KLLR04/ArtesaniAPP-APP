package com.example.ms_usuario.service;

import com.example.ms_usuario.model.Region;
import com.example.ms_usuario.repository.RegionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RegionService {

    private final RegionRepository regionRepository;

    public RegionService(RegionRepository regionRepository) {
        this.regionRepository = regionRepository;
    }

    // Obtener todas las regiones
    public List<Region> listarRegiones() {
        return regionRepository.findAll();
    }

    // Buscar una región por su ID
    public Optional<Region> buscarRegionPorId(Integer id) {
        return regionRepository.findById(id);
    }

    // Guardar o actualizar una región
    public Region guardarRegion(Region region) {
        return regionRepository.save(region);
    }

    // Eliminar una región por su ID
    public void eliminarRegion(Integer id) {
        regionRepository.deleteById(id);
    }
}
