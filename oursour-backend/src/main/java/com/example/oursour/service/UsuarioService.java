package com.example.oursour.service;

import com.example.oursour.dto.Dtos.LoginRequest;
import com.example.oursour.dto.Dtos.RegistroRequest;
import com.example.oursour.dto.Dtos.UsuarioResponse;
import com.example.oursour.exception.ApiException;
import com.example.oursour.model.Roles;
import com.example.oursour.model.Usuario;
import com.example.oursour.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    public UsuarioResponse registrar(RegistroRequest req) {
        String mail = req.mail().trim();
        if (usuarios.existsByMail(mail)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ese correo ya está registrado");
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre().trim());
        u.setMail(mail);
        u.setPassHash(encoder.encode(req.pass()));
        u.setRol(Roles.USUARIO);
        return aRespuesta(usuarios.save(u));
    }

    public UsuarioResponse login(LoginRequest req) {
        Usuario u = usuarios.findByMail(req.mail().trim()).orElse(null);
        if (u == null || !encoder.matches(req.pass(), u.getPassHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        return aRespuesta(u);
    }

    private UsuarioResponse aRespuesta(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getMail(), u.getRol());
    }
}
