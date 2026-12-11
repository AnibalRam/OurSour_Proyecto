package com.example.oursour.service;

import com.example.oursour.dto.Dtos.IngredienteRequest;
import com.example.oursour.dto.Dtos.IngredienteResponse;
import com.example.oursour.exception.ApiException;
import com.example.oursour.model.Ingrediente;
import com.example.oursour.repository.IngredienteRepository;
import com.example.oursour.repository.RecetaIngredienteRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IngredienteService {

    private final IngredienteRepository ingredientes;
    private final RecetaIngredienteRepository usos;

    public IngredienteService(IngredienteRepository ingredientes, RecetaIngredienteRepository usos) {
        this.ingredientes = ingredientes;
        this.usos = usos;
    }

    public List<IngredienteResponse> listar() {
        return ingredientes.findAll(Sort.by("id")).stream().map(this::aRespuesta).toList();
    }

    public IngredienteResponse obtener(Integer id) {
        return aRespuesta(buscar(id));
    }

    @Transactional
    public IngredienteResponse crear(IngredienteRequest req) {
        String nombre = req.nombre().trim();
        if (ingredientes.existsByNombreIgnoreCase(nombre)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un ingrediente con ese nombre");
        }
        Ingrediente i = new Ingrediente();
        i.setNombre(nombre);
        i.setCategoria(req.categoria());
        return aRespuesta(ingredientes.save(i));
    }

    @Transactional
    public IngredienteResponse actualizar(Integer id, IngredienteRequest req) {
        Ingrediente i = buscar(id);
        String nombre = req.nombre().trim();
        boolean repetido = ingredientes.findByNombreIgnoreCase(nombre)
                .map(otro -> !otro.getId().equals(id))
                .orElse(false);
        if (repetido) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un ingrediente con ese nombre");
        }
        i.setNombre(nombre);
        i.setCategoria(req.categoria());
        return aRespuesta(ingredientes.save(i));
    }

    @Transactional
    public void eliminar(Integer id) {
        Ingrediente i = buscar(id);
        long recetas = usos.countByIngredienteId(id);
        if (recetas > 0) {
            String texto = recetas == 1 ? "1 receta" : recetas + " recetas";
            throw new ApiException(HttpStatus.CONFLICT,
                    "\"" + i.getNombre() + "\" lo usa " + texto
                            + ". Quítalo de esas recetas antes de eliminarlo.");
        }
        ingredientes.delete(i);
    }

    private Ingrediente buscar(Integer id) {
        return ingredientes.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ingrediente no encontrado"));
    }

    private IngredienteResponse aRespuesta(Ingrediente i) {
        return new IngredienteResponse(i.getId(), i.getNombre(), i.getCategoria());
    }
}
