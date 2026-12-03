package com.example.ms_usuario.controller;

import com.example.ms_usuario.model.Region;
import com.example.ms_usuario.service.RegionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/regiones")
public class RegionController {

    private final RegionService regionService;

    public RegionController(RegionService regionService) {
        this.regionService = regionService;
    }

    // Obtener todas las regiones
    @GetMapping
    public List<Region> listarRegiones() {
        return regionService.listarRegiones();
    }

    // Buscar una región por ID
    @GetMapping("/{id}")
    public ResponseEntity<Region> buscarRegion(@PathVariable Integer id) {
        return regionService.buscarRegionPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Crear una región
    @PostMapping
    public ResponseEntity<Region> crearRegion(@RequestBody Region region) {
        region.setIdRegion(null);
        Region nuevaRegion = regionService.guardarRegion(region);
        return ResponseEntity.status(201).body(nuevaRegion);
    }

    // Actualizar una región
    @PutMapping("/{id}")
    public ResponseEntity<Region> actualizarRegion(
            @PathVariable Integer id,
            @RequestBody Region region) {

        if (regionService.buscarRegionPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        region.setIdRegion(id);
        return ResponseEntity.ok(regionService.guardarRegion(region));
    }

    // Eliminar una región
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegion(@PathVariable Integer id) {

        if (regionService.buscarRegionPorId(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        regionService.eliminarRegion(id);
        return ResponseEntity.noContent().build();
    }
}
