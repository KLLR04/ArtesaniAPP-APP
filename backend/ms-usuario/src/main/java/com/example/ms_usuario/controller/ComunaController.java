package com.example.ms_usuario.controller;

import com.example.ms_usuario.model.Comuna;
import com.example.ms_usuario.service.ComunaService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comunas")
public class ComunaController {

    private final ComunaService comunaService;

    public ComunaController(ComunaService comunaService) {
        this.comunaService = comunaService;
    }

    @GetMapping
    public List<Comuna> listar() {
        return comunaService.listar();
    }

    @GetMapping("/{id}")
    public Comuna buscarPorId(@PathVariable Integer id) {
        return comunaService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Comuna guardar(@RequestBody Comuna comuna) {
        return comunaService.guardar(comuna);
    }

    @PutMapping("/{id}")
    public Comuna actualizar(
            @PathVariable Integer id,
            @RequestBody Comuna comuna) {
        return comunaService.actualizar(id, comuna);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        comunaService.eliminar(id);
    }
}

