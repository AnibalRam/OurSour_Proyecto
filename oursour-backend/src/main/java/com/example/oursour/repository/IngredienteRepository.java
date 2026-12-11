package com.example.oursour.repository;

import com.example.oursour.model.Ingrediente;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);

    Optional<Ingrediente> findByNombreIgnoreCase(String nombre);
}
