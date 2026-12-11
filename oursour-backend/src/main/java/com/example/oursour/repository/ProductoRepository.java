package com.example.oursour.repository;

import com.example.oursour.model.Producto;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    // FOR UPDATE bloquea las filas hasta el fin de la transacción: dos compras a la vez no pueden
    // gastar el mismo stock. Es SQL nativo porque MariaDB (XAMPP) no acepta el "FOR UPDATE OF"
    // que genera Hibernate con @Lock.
    @Query(value = "SELECT * FROM productos WHERE id IN (:ids) ORDER BY id FOR UPDATE", nativeQuery = true)
    List<Producto> buscarParaActualizar(@Param("ids") Collection<Integer> ids);
}
