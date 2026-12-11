package com.example.oursour.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recetas")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaReceta categoria;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    /** Pasos separados por salto de línea (igual que en Room). */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String pasos;

    @Column(nullable = false)
    private int tiempoMin;

    /** 1 = Fácil, 2 = Media, 3 = Difícil */
    @Column(nullable = false)
    private int dificultad;

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<RecetaIngrediente> ingredientes = new ArrayList<>();

    public Integer getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public CategoriaReceta getCategoria() { return categoria; }
    public void setCategoria(CategoriaReceta categoria) { this.categoria = categoria; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getPasos() { return pasos; }
    public void setPasos(String pasos) { this.pasos = pasos; }
    public int getTiempoMin() { return tiempoMin; }
    public void setTiempoMin(int tiempoMin) { this.tiempoMin = tiempoMin; }
    public int getDificultad() { return dificultad; }
    public void setDificultad(int dificultad) { this.dificultad = dificultad; }
    public List<RecetaIngrediente> getIngredientes() { return ingredientes; }
}
