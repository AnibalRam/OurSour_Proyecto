package com.example.oursour.repository;

import com.example.oursour.model.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecetaRepository extends JpaRepository<Receta, Integer> {

    boolean existsByTituloIgnoreCase(String titulo);

    // Para editar: ¿hay OTRA receta (id distinto) con ese título?
    boolean existsByTituloIgnoreCaseAndIdNot(String titulo, Integer id);
}
