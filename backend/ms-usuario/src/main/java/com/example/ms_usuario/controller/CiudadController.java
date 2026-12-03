
package com.example.ms_usuario.controller;

import com.example.ms_usuario.model.Ciudad;
import com.example.ms_usuario.service.CiudadService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ciudades")
public class CiudadController {

    private final CiudadService ciudadService;

    public CiudadController(CiudadService ciudadService) {
        this.ciudadService = ciudadService;
    }

    @GetMapping
    public List<Ciudad> listar() {
        return ciudadService.listar();
    }

    @GetMapping("/{id}")
    public Ciudad buscarPorId(@PathVariable Integer id) {
        return ciudadService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ciudad guardar(@RequestBody Ciudad ciudad) {
        return ciudadService.guardar(ciudad);
    }

    @PutMapping("/{id}")
    public Ciudad actualizar(
            @PathVariable Integer id,
            @RequestBody Ciudad ciudad) {
        return ciudadService.actualizar(id, ciudad);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        ciudadService.eliminar(id);
    }
}
