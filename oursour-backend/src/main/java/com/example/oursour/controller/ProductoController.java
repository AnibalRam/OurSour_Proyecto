package com.example.oursour.controller;

import com.example.oursour.dto.Dtos.ProductoResponse;
import com.example.oursour.dto.Dtos.StockRequest;
import com.example.oursour.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductoResponse> listar() {
        return service.listar();
    }

    @PutMapping("/{id}/stock")
    public ProductoResponse actualizarStock(@PathVariable Integer id, @Valid @RequestBody StockRequest req) {
        return service.actualizarStock(id, req);
    }
}
