package com.example.oursour.repository;

import com.example.oursour.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByMail(String mail);

    boolean existsByMail(String mail);
}
