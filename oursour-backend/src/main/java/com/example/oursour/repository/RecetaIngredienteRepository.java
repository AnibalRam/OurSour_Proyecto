package com.example.oursour.repository;

import com.example.oursour.model.RecetaIngrediente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecetaIngredienteRepository extends JpaRepository<RecetaIngrediente, Integer> {

    /** Cuántas recetas usan este ingrediente (para bloquear el borrado). */
    long countByIngredienteId(Integer ingredienteId);
}
