package com.example.myapplication.data

import com.example.myapplication.R
import com.example.myapplication.model.CategoriaIngrediente.*
import com.example.myapplication.model.CategoriaReceta
import com.example.myapplication.model.Ingrediente
import com.example.myapplication.model.IngredienteReceta
import com.example.myapplication.model.Producto
import com.example.myapplication.model.Receta

/**
 * Datos ficticios locales (el caso exige datos sintéticos).
 * En pasos siguientes se reemplazan por los datos que entregue el backend.
 */
object DatosFicticios {

    val ingredientes = listOf(
        Ingrediente(1, "Gin", DESTILADO),
        Ingrediente(2, "Vodka", DESTILADO),
        Ingrediente(3, "Pisco", DESTILADO),
        Ingrediente(4, "Ron blanco", DESTILADO),
        Ingrediente(5, "Tequila", DESTILADO),
        Ingrediente(6, "Limón", FRUTA),
        Ingrediente(7, "Frutilla", FRUTA),
        Ingrediente(8, "Menta", FRUTA),
        Ingrediente(9, "Jugo de naranja", JUGO),
        Ingrediente(10, "Agua tónica", MIXER),
        Ingrediente(11, "Agua con gas", MIXER),
        Ingrediente(12, "Ginger ale", MIXER),
        Ingrediente(13, "Hielo", OTRO),
        Ingrediente(14, "Azúcar", OTRO),
        Ingrediente(15, "Clara de huevo", OTRO),
        Ingrediente(16, "Our Sour Limón", OUR_SOUR),
        Ingrediente(17, "Our Sour Maracuyá", OUR_SOUR),
        Ingrediente(18, "Our Sour Frutilla", OUR_SOUR)
    )

    val productos = listOf(
        Producto(1, "Our Sour Limón", "Mezcla lista para sours clásicos de limón.", 5990, 25, 16, R.drawable.ic_limon),
        Producto(2, "Our Sour Maracuyá", "Base de maracuyá para sours y mocktails.", 6490, 18, 17, R.drawable.ic_maracuya),
        Producto(3, "Our Sour Frutilla", "Base de frutilla, ideal para mocktails.", 6490, 12, 18, R.drawable.ic_frutilla)
    )

    val recetas = listOf(
        Receta(
            id = 1, tiempoMin = 10, dificultad = 2, titulo = "Pisco Sour", categoria = CategoriaReceta.SOUR,
            descripcion = "El clásico chileno, cítrico y espumoso.",
            ingredientes = listOf(
                IngredienteReceta(3, "60 ml"), IngredienteReceta(16, "30 ml"),
                IngredienteReceta(15, "1 unidad"), IngredienteReceta(13, "A gusto")
            ),
            pasos = listOf(
                "Agrega el pisco, el Our Sour Limón y la clara a una coctelera.",
                "Agita fuerte sin hielo durante 10 segundos.",
                "Agrega hielo y agita 10 segundos más.",
                "Cuela en un vaso frío y sirve."
            )
        ),
        Receta(
            id = 2, tiempoMin = 10, dificultad = 2, titulo = "Gin Sour", categoria = CategoriaReceta.SOUR,
            descripcion = "Gin con perfil cítrico y textura suave.",
            ingredientes = listOf(
                IngredienteReceta(1, "60 ml"), IngredienteReceta(16, "30 ml"),
                IngredienteReceta(15, "1 unidad"), IngredienteReceta(13, "A gusto")
            ),
            pasos = listOf(
                "Mezcla el gin, el Our Sour Limón y la clara en una coctelera.",
                "Agita con hielo durante 15 segundos.",
                "Cuela sobre un vaso con hielo fresco."
            )
        ),
        Receta(
            id = 3, tiempoMin = 5, dificultad = 1, titulo = "Gin Tonic", categoria = CategoriaReceta.LONG_DRINK,
            descripcion = "Simple, fresco y siempre a mano.",
            ingredientes = listOf(
                IngredienteReceta(1, "50 ml"), IngredienteReceta(10, "150 ml"),
                IngredienteReceta(6, "1 rodaja"), IngredienteReceta(13, "A gusto")
            ),
            pasos = listOf(
                "Llena un vaso alto con hielo.",
                "Agrega el gin y luego la tónica.",
                "Decora con la rodaja de limón."
            )
        ),
        Receta(
            id = 4, tiempoMin = 5, dificultad = 1, titulo = "Vodka Mule", categoria = CategoriaReceta.LONG_DRINK,
            descripcion = "Picante de jengibre con toque de limón.",
            ingredientes = listOf(
                IngredienteReceta(2, "50 ml"), IngredienteReceta(12, "120 ml"),
                IngredienteReceta(6, "1/2 unidad"), IngredienteReceta(13, "A gusto")
            ),
            pasos = listOf(
                "Exprime el medio limón en un vaso con hielo.",
                "Agrega el vodka y completa con ginger ale.",
                "Revuelve suavemente y sirve."
            )
        ),
        Receta(
            id = 5, tiempoMin = 8, dificultad = 2, titulo = "Mojito", categoria = CategoriaReceta.LONG_DRINK,
            descripcion = "Menta, limón y burbujas.",
            ingredientes = listOf(
                IngredienteReceta(4, "50 ml"), IngredienteReceta(6, "1/2 unidad"),
                IngredienteReceta(8, "8 hojas"), IngredienteReceta(14, "2 cucharaditas"),
                IngredienteReceta(11, "100 ml"), IngredienteReceta(13, "A gusto")
            ),
            pasos = listOf(
                "Machaca suavemente la menta con el azúcar y el limón.",
                "Agrega hielo y el ron.",
                "Completa con agua con gas y revuelve."
            )
        ),
        Receta(
            id = 6, tiempoMin = 5, dificultad = 2, titulo = "Margarita", categoria = CategoriaReceta.SOUR,
            descripcion = "Tequila y cítrico en equilibrio.",
            ingredientes = listOf(
                IngredienteReceta(5, "50 ml"), IngredienteReceta(16, "30 ml"),
                IngredienteReceta(13, "A gusto")
            ),
            pasos = listOf(
                "Agita el tequila y el Our Sour Limón con hielo.",
                "Cuela en un vaso frío y sirve."
            )
        ),
        Receta(
            id = 7, tiempoMin = 7, dificultad = 1, titulo = "Limonada de Frutilla", categoria = CategoriaReceta.MOCKTAIL,
            descripcion = "Mocktail refrescante y sin alcohol.",
            ingredientes = listOf(
                IngredienteReceta(18, "40 ml"), IngredienteReceta(7, "4 unidades"),
                IngredienteReceta(11, "150 ml"), IngredienteReceta(13, "A gusto")
            ),
            pasos = listOf(
                "Machaca las frutillas en el fondo del vaso.",
                "Agrega hielo y el Our Sour Frutilla.",
                "Completa con agua con gas y mezcla."
            )
        ),
        Receta(
            id = 8, tiempoMin = 5, dificultad = 1, titulo = "Maracuyá Sunrise", categoria = CategoriaReceta.MOCKTAIL,
            descripcion = "Tropical, dulce y ácido, sin alcohol.",
            ingredientes = listOf(
                IngredienteReceta(17, "40 ml"), IngredienteReceta(9, "100 ml"),
                IngredienteReceta(13, "A gusto")
            ),
            pasos = listOf(
                "Llena un vaso con hielo.",
                "Agrega el jugo de naranja y el Our Sour Maracuyá.",
                "Revuelve y sirve."
            )
        )
    )

    fun productoPorId(id: Int): Producto? = productos.find { it.id == id }

    fun ingredientePorId(id: Int): Ingrediente? = ingredientes.find { it.id == id }

    fun recetaPorId(id: Int): Receta? = recetas.find { it.id == id }
}
