package com.example.oursour.controller;

import com.example.oursour.dto.Dtos.CompraRequest;
import com.example.oursour.dto.Dtos.CompraResponse;
import com.example.oursour.service.CompraService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/compras")
public class CompraController {

    private final CompraService service;

    public CompraController(CompraService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompraResponse crear(@Valid @RequestBody CompraRequest req) {
        return service.crear(req);
    }

    @GetMapping
    public List<CompraResponse> historial(@RequestParam Integer usuarioId) {
        return service.historial(usuarioId);
    }
}
