package com.example.ms_catalogo.repository;

import com.example.ms_catalogo.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    // La app maneja la categoria como texto libre
    Optional<Categoria> findFirstByNombreIgnoreCase(String nombre);
}
