package com.example.oursour.service;

import com.example.oursour.dto.Dtos.RecetaIngredienteDto;
import com.example.oursour.dto.Dtos.RecetaRequest;
import com.example.oursour.dto.Dtos.RecetaResponse;
import com.example.oursour.exception.ApiException;
import com.example.oursour.model.Ingrediente;
import com.example.oursour.model.Receta;
import com.example.oursour.model.RecetaIngrediente;
import com.example.oursour.repository.IngredienteRepository;
import com.example.oursour.repository.RecetaRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecetaService {

    private final RecetaRepository recetas;
    private final IngredienteRepository ingredientes;

    public RecetaService(RecetaRepository recetas, IngredienteRepository ingredientes) {
        this.recetas = recetas;
        this.ingredientes = ingredientes;
    }

    // Se mapea a DTO dentro de la transacción para poder leer los ingredientes de cada receta
    @Transactional(readOnly = true)
    public List<RecetaResponse> listar() {
        return recetas.findAll(Sort.by("id")).stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public RecetaResponse obtener(Integer id) {
        return aRespuesta(buscar(id));
    }

    @Transactional
    public RecetaResponse crear(RecetaRequest req) {
        if (recetas.existsByTituloIgnoreCase(req.titulo().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una receta con ese título");
        }
        Receta r = new Receta();
        aplicar(r, req);
        return aRespuesta(recetas.save(r));
    }

    @Transactional
    public RecetaResponse actualizar(Integer id, RecetaRequest req) {
        Receta r = buscar(id);
        if (recetas.existsByTituloIgnoreCaseAndIdNot(req.titulo().trim(), id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una receta con ese título");
        }
        aplicar(r, req);
        return aRespuesta(recetas.save(r));
    }

    @Transactional
    public void eliminar(Integer id) {
        recetas.delete(buscar(id));
    }

    private Receta buscar(Integer id) {
        return recetas.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Receta no encontrada"));
    }

    /** Copia los datos del request a la entidad y valida los ingredientes. */
    private void aplicar(Receta r, RecetaRequest req) {
        Set<Integer> vistos = new HashSet<>();
        List<RecetaIngrediente> nuevos = new ArrayList<>();
        for (RecetaIngredienteDto dto : req.ingredientes()) {
            if (!vistos.add(dto.ingredienteId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Hay un ingrediente repetido en la receta");
            }
            Ingrediente ing = ingredientes.findById(dto.ingredienteId())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                            "El ingrediente " + dto.ingredienteId() + " no existe"));
            RecetaIngrediente ri = new RecetaIngrediente();
            ri.setReceta(r);
            ri.setIngrediente(ing);
            ri.setCantidad(dto.cantidad().trim());
            nuevos.add(ri);
        }
        List<String> pasos = req.pasos().stream()
                .map(String::trim)
                .filter(p -> !p.isEmpty())
                .toList();
        if (pasos.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La receta necesita al menos un paso");
        }
        r.setTitulo(req.titulo().trim());
        r.setCategoria(req.categoria());
        r.setDescripcion(req.descripcion().trim());
        r.setPasos(String.join("\n", pasos));
        r.setTiempoMin(req.tiempoMin());
        r.setDificultad(req.dificultad());
        r.getIngredientes().clear();
        r.getIngredientes().addAll(nuevos);
    }

    private RecetaResponse aRespuesta(Receta r) {
        List<RecetaIngredienteDto> ings = r.getIngredientes().stream()
                .map(i -> new RecetaIngredienteDto(i.getIngrediente().getId(), i.getCantidad()))
                .toList();
        List<String> pasos = java.util.Arrays.stream(r.getPasos().split("\n"))
                .filter(p -> !p.isBlank())
                .toList();
        return new RecetaResponse(r.getId(), r.getTitulo(), r.getCategoria(), r.getDescripcion(),
                ings, pasos, r.getTiempoMin(), r.getDificultad());
    }
}
