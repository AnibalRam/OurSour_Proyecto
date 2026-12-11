package com.example.oursour.repository;

import com.example.oursour.model.Compra;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompraRepository extends JpaRepository<Compra, Integer> {

    // Historial de un usuario: de la más reciente a la más antigua
    List<Compra> findByUsuarioIdOrderByFechaDescIdDesc(Integer usuarioId);
}
