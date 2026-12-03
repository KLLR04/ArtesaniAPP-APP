package com.example.ms_usuario.controller;

import com.example.ms_usuario.model.Direccion;
import com.example.ms_usuario.service.DireccionService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/direcciones")
public class DireccionController {

    private final DireccionService direccionService;

    public DireccionController(DireccionService direccionService) {
        this.direccionService = direccionService;
    }

    @GetMapping
    public List<Direccion> listar() {
        return direccionService.listar();
    }

    @GetMapping("/{id}")
    public Direccion buscarPorId(@PathVariable Integer id) {
        return direccionService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Direccion guardar(@RequestBody Direccion direccion) {
        return direccionService.guardar(direccion);
    }

    @PutMapping("/{id}")
    public Direccion actualizar(
            @PathVariable Integer id,
            @RequestBody Direccion direccion) {
        return direccionService.actualizar(id, direccion);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        direccionService.eliminar(id);
    }
}

