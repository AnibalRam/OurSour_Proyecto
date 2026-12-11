package com.example.oursour.service;

import com.example.oursour.dto.Dtos.CompraItemRequest;
import com.example.oursour.dto.Dtos.CompraItemResponse;
import com.example.oursour.dto.Dtos.CompraRequest;
import com.example.oursour.dto.Dtos.CompraResponse;
import com.example.oursour.exception.ApiException;
import com.example.oursour.model.Compra;
import com.example.oursour.model.CompraItem;
import com.example.oursour.model.Producto;
import com.example.oursour.model.Usuario;
import com.example.oursour.repository.CompraRepository;
import com.example.oursour.repository.ProductoRepository;
import com.example.oursour.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompraService {

    private final CompraRepository compras;
    private final UsuarioRepository usuarios;
    private final ProductoRepository productos;

    public CompraService(CompraRepository compras, UsuarioRepository usuarios, ProductoRepository productos) {
        this.compras = compras;
        this.usuarios = usuarios;
        this.productos = productos;
    }

    /** Guarda la compra, sus ítems y el descuento de stock en una sola transacción. */
    @Transactional
    public CompraResponse crear(CompraRequest req) {
        Usuario usuario = buscarUsuario(req.usuarioId());

        Set<Integer> ids = new HashSet<>();
        for (CompraItemRequest item : req.items()) {
            if (!ids.add(item.productoId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Hay un producto repetido en la compra");
            }
        }
        // Con bloqueo: si dos compras llegan a la vez, la segunda espera y ve el stock ya descontado
        Map<Integer, Producto> porId = productos.buscarParaActualizar(ids).stream()
                .collect(Collectors.toMap(Producto::getId, Function.identity()));

        Compra compra = new Compra();
        compra.setUsuario(usuario);
        compra.setFecha(LocalDateTime.now());
        compra.setEstado(Compra.PAGADA); // pago simulado

        int total = 0;
        for (CompraItemRequest item : req.items()) {
            Producto p = porId.get(item.productoId());
            if (p == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "El producto " + item.productoId() + " no existe");
            }
            if (p.getStock() < item.cantidad()) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "No hay stock suficiente de \"" + p.getNombre() + "\" (quedan " + p.getStock() + ")");
            }
            p.setStock(p.getStock() - item.cantidad());

            CompraItem ci = new CompraItem();
            ci.setCompra(compra);
            ci.setProducto(p);
            ci.setNombre(p.getNombre());
            ci.setIngredienteId(p.getIngrediente() == null ? null : p.getIngrediente().getId());
            ci.setCantidad(item.cantidad());
            ci.setPrecioUnitario(p.getPrecio());
            compra.getItems().add(ci);
            total += p.getPrecio() * item.cantidad();
        }
        compra.setTotal(total);
        return aRespuesta(compras.save(compra));
    }

    // Se mapea a DTO dentro de la transacción para poder leer los ítems de cada compra
    @Transactional(readOnly = true)
    public List<CompraResponse> historial(Integer usuarioId) {
        buscarUsuario(usuarioId);
        return compras.findByUsuarioIdOrderByFechaDescIdDesc(usuarioId).stream().map(this::aRespuesta).toList();
    }

    private Usuario buscarUsuario(Integer id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private CompraResponse aRespuesta(Compra c) {
        List<CompraItemResponse> items = c.getItems().stream()
                .map(i -> new CompraItemResponse(i.getProducto().getId(), i.getNombre(), i.getIngredienteId(),
                        i.getCantidad(), i.getPrecioUnitario(), i.getPrecioUnitario() * i.getCantidad()))
                .toList();
        return new CompraResponse(c.getId(), c.getUsuario().getId(), c.getFecha(), c.getTotal(),
                c.getEstado(), items);
    }
}
