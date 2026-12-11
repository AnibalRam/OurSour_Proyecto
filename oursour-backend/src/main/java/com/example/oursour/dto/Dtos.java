package com.example.oursour.dto;

import com.example.oursour.model.CategoriaIngrediente;
import com.example.oursour.model.CategoriaReceta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/** Objetos que viajan por la API (la app nunca ve las entidades JPA). */
public final class Dtos {

    private Dtos() {
    }

    // ----- Usuarios -----
    public record RegistroRequest(
            @NotBlank(message = "El nombre es obligatorio") String nombre,
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no es válido") String mail,
            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String pass) {
    }

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio") String mail,
            @NotBlank(message = "La contraseña es obligatoria") String pass) {
    }

    public record UsuarioResponse(Integer id, String nombre, String mail, String rol) {
    }

    // ----- Ingredientes -----
    public record IngredienteRequest(
            @NotBlank(message = "El nombre no puede estar vacío") String nombre,
            @NotNull(message = "La categoría es obligatoria") CategoriaIngrediente categoria) {
    }

    public record IngredienteResponse(Integer id, String nombre, CategoriaIngrediente categoria) {
    }

    // ----- Recetas -----
    public record RecetaIngredienteDto(
            @NotNull(message = "Falta el id del ingrediente") Integer ingredienteId,
            @NotBlank(message = "Falta la cantidad del ingrediente") String cantidad) {
    }

    public record RecetaRequest(
            @NotBlank(message = "El título es obligatorio") String titulo,
            @NotNull(message = "La categoría es obligatoria") CategoriaReceta categoria,
            @NotBlank(message = "La descripción es obligatoria") String descripcion,
            @NotEmpty(message = "La receta necesita al menos un ingrediente")
            @Valid List<RecetaIngredienteDto> ingredientes,
            @NotEmpty(message = "La receta necesita al menos un paso") List<String> pasos,
            @Min(value = 1, message = "El tiempo debe ser de al menos 1 minuto") int tiempoMin,
            @Min(value = 1, message = "La dificultad va de 1 a 3")
            @Max(value = 3, message = "La dificultad va de 1 a 3") int dificultad) {
    }

    public record RecetaResponse(
            Integer id,
            String titulo,
            CategoriaReceta categoria,
            String descripcion,
            List<RecetaIngredienteDto> ingredientes,
            List<String> pasos,
            int tiempoMin,
            int dificultad) {
    }

    // ----- Productos (stock) -----
    public record ProductoResponse(Integer id, String nombre, int precio, int stock, Integer ingredienteId) {
    }

    public record StockRequest(
            @NotNull(message = "Falta el stock")
            @Min(value = 0, message = "El stock no puede ser negativo")
            @Max(value = 9999, message = "El stock no puede superar 9999") Integer stock) {
    }

    // ----- Compras (pago simulado) -----
    public record CompraItemRequest(
            @NotNull(message = "Falta el id del producto") Integer productoId,
            @Min(value = 1, message = "La cantidad debe ser mayor a 0") int cantidad) {
    }

    // No lleva total ni precios: los calcula el backend
    public record CompraRequest(
            @NotNull(message = "Falta el id del usuario") Integer usuarioId,
            @NotEmpty(message = "La compra necesita al menos un producto")
            @Valid List<CompraItemRequest> items) {
    }

    public record CompraItemResponse(
            Integer productoId, String nombre, Integer ingredienteId,
            int cantidad, int precioUnitario, int subtotal) {
    }

    public record CompraResponse(
            Integer id, Integer usuarioId, LocalDateTime fecha, int total, String estado,
            List<CompraItemResponse> items) {
    }
}
