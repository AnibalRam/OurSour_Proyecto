package com.example.oursour.service;

import com.example.oursour.dto.Dtos.ProductoResponse;
import com.example.oursour.dto.Dtos.StockRequest;
import com.example.oursour.exception.ApiException;
import com.example.oursour.model.Producto;
import com.example.oursour.repository.ProductoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

    private final ProductoRepository productos;

    public ProductoService(ProductoRepository productos) {
        this.productos = productos;
    }

    // Se mapea a DTO dentro de la transacción para poder leer el ingrediente de cada producto
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productos.findAll(Sort.by("id")).stream().map(this::aRespuesta).toList();
    }

    /** Cambia la cantidad disponible. Usa el mismo bloqueo que las compras para no pisarse con una en curso. */
    @Transactional
    public ProductoResponse actualizarStock(Integer id, StockRequest req) {
        Producto p = productos.buscarParaActualizar(List.of(id)).stream().findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        p.setStock(req.stock());
        return aRespuesta(p);
    }

    private ProductoResponse aRespuesta(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getPrecio(), p.getStock(),
                p.getIngrediente() == null ? null : p.getIngrediente().getId());
    }
}
