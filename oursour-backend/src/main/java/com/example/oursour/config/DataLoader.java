package com.example.oursour.config;

import static com.example.oursour.model.CategoriaIngrediente.DESTILADO;
import static com.example.oursour.model.CategoriaIngrediente.FRUTA;
import static com.example.oursour.model.CategoriaIngrediente.JUGO;
import static com.example.oursour.model.CategoriaIngrediente.MIXER;
import static com.example.oursour.model.CategoriaIngrediente.OTRO;
import static com.example.oursour.model.CategoriaIngrediente.OUR_SOUR;

import com.example.oursour.model.CategoriaIngrediente;
import com.example.oursour.model.CategoriaReceta;
import com.example.oursour.model.Ingrediente;
import com.example.oursour.model.Producto;
import com.example.oursour.model.Receta;
import com.example.oursour.model.RecetaIngrediente;
import com.example.oursour.model.Roles;
import com.example.oursour.model.Usuario;
import com.example.oursour.repository.IngredienteRepository;
import com.example.oursour.repository.ProductoRepository;
import com.example.oursour.repository.RecetaRepository;
import com.example.oursour.repository.UsuarioRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Al arrancar, deja la base lista: usuario admin y catálogo de ingredientes y recetas
 * (los mismos datos ficticios que la app tenía en local). Solo siembra si las tablas están vacías.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final IngredienteRepository ingredientes;
    private final RecetaRepository recetas;
    private final ProductoRepository productos;
    private final PasswordEncoder encoder;

    // Posición en la lista (1..18) -> ingrediente guardado, para armar las recetas
    private final Map<Integer, Ingrediente> porPosicion = new HashMap<>();

    public DataLoader(UsuarioRepository usuarios, IngredienteRepository ingredientes,
                      RecetaRepository recetas, ProductoRepository productos, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.ingredientes = ingredientes;
        this.recetas = recetas;
        this.productos = productos;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        sembrarAdmin();
        if (ingredientes.count() == 0 && recetas.count() == 0) {
            sembrarIngredientes();
            sembrarRecetas();
        }
        // Aparte: la base puede tener ya el catálogo pero no los productos
        sembrarProductos();
    }

    /** Productos Our Sour de la tienda (los mismos que usa la app) con su precio y stock. */
    private void sembrarProductos() {
        if (productos.count() > 0) return;
        producto("Our Sour Limón", 5990, 25);
        producto("Our Sour Maracuyá", 6490, 18);
        producto("Our Sour Frutilla", 6490, 12);
    }

    // El ingrediente se busca por nombre; si no existe, el producto queda sin ingrediente
    private void producto(String nombre, int precio, int stock) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setIngrediente(ingredientes.findByNombreIgnoreCase(nombre).orElse(null));
        productos.save(p);
    }

    private void sembrarAdmin() {
        if (usuarios.findByMail("admin").isPresent()) return;
        Usuario admin = new Usuario();
        admin.setNombre("Admin");
        admin.setMail("admin");
        admin.setPassHash(encoder.encode("123"));
        admin.setRol(Roles.ADMIN);
        usuarios.save(admin);
    }

    private void sembrarIngredientes() {
        agregar("Gin", DESTILADO);               // 1
        agregar("Vodka", DESTILADO);             // 2
        agregar("Pisco", DESTILADO);             // 3
        agregar("Ron blanco", DESTILADO);        // 4
        agregar("Tequila", DESTILADO);           // 5
        agregar("Limón", FRUTA);                 // 6
        agregar("Frutilla", FRUTA);              // 7
        agregar("Menta", FRUTA);                 // 8
        agregar("Jugo de naranja", JUGO);        // 9
        agregar("Agua tónica", MIXER);           // 10
        agregar("Agua con gas", MIXER);          // 11
        agregar("Ginger ale", MIXER);            // 12
        agregar("Hielo", OTRO);                  // 13
        agregar("Azúcar", OTRO);                 // 14
        agregar("Clara de huevo", OTRO);         // 15
        agregar("Our Sour Limón", OUR_SOUR);     // 16
        agregar("Our Sour Maracuyá", OUR_SOUR);  // 17
        agregar("Our Sour Frutilla", OUR_SOUR);  // 18
    }

    private void agregar(String nombre, CategoriaIngrediente categoria) {
        Ingrediente i = new Ingrediente();
        i.setNombre(nombre);
        i.setCategoria(categoria);
        porPosicion.put(porPosicion.size() + 1, ingredientes.save(i));
    }

    private void sembrarRecetas() {
        receta("Pisco Sour", CategoriaReceta.SOUR, 10, 2, "El clásico chileno, cítrico y espumoso.",
                List.of("Agrega el pisco, el Our Sour Limón y la clara a una coctelera.",
                        "Agita fuerte sin hielo durante 10 segundos.",
                        "Agrega hielo y agita 10 segundos más.",
                        "Cuela en un vaso frío y sirve."),
                3, "60 ml", 16, "30 ml", 15, "1 unidad", 13, "A gusto");

        receta("Gin Sour", CategoriaReceta.SOUR, 10, 2, "Gin con perfil cítrico y textura suave.",
                List.of("Mezcla el gin, el Our Sour Limón y la clara en una coctelera.",
                        "Agita con hielo durante 15 segundos.",
                        "Cuela sobre un vaso con hielo fresco."),
                1, "60 ml", 16, "30 ml", 15, "1 unidad", 13, "A gusto");

        receta("Gin Tonic", CategoriaReceta.LONG_DRINK, 5, 1, "Simple, fresco y siempre a mano.",
                List.of("Llena un vaso alto con hielo.",
                        "Agrega el gin y luego la tónica.",
                        "Decora con la rodaja de limón."),
                1, "50 ml", 10, "150 ml", 6, "1 rodaja", 13, "A gusto");

        receta("Vodka Mule", CategoriaReceta.LONG_DRINK, 5, 1, "Picante de jengibre con toque de limón.",
                List.of("Exprime el medio limón en un vaso con hielo.",
                        "Agrega el vodka y completa con ginger ale.",
                        "Revuelve suavemente y sirve."),
                2, "50 ml", 12, "120 ml", 6, "1/2 unidad", 13, "A gusto");

        receta("Mojito", CategoriaReceta.LONG_DRINK, 8, 2, "Menta, limón y burbujas.",
                List.of("Machaca suavemente la menta con el azúcar y el limón.",
                        "Agrega hielo y el ron.",
                        "Completa con agua con gas y revuelve."),
                4, "50 ml", 6, "1/2 unidad", 8, "8 hojas", 14, "2 cucharaditas", 11, "100 ml", 13, "A gusto");

        receta("Margarita", CategoriaReceta.SOUR, 5, 2, "Tequila y cítrico en equilibrio.",
                List.of("Agita el tequila y el Our Sour Limón con hielo.",
                        "Cuela en un vaso frío y sirve."),
                5, "50 ml", 16, "30 ml", 13, "A gusto");

        receta("Limonada de Frutilla", CategoriaReceta.MOCKTAIL, 7, 1, "Mocktail refrescante y sin alcohol.",
                List.of("Machaca las frutillas en el fondo del vaso.",
                        "Agrega hielo y el Our Sour Frutilla.",
                        "Completa con agua con gas y mezcla."),
                18, "40 ml", 7, "4 unidades", 11, "150 ml", 13, "A gusto");

        receta("Maracuyá Sunrise", CategoriaReceta.MOCKTAIL, 5, 1, "Tropical, dulce y ácido, sin alcohol.",
                List.of("Llena un vaso con hielo.",
                        "Agrega el jugo de naranja y el Our Sour Maracuyá.",
                        "Revuelve y sirve."),
                17, "40 ml", 9, "100 ml", 13, "A gusto");
    }

    /** ingredientes = pares (posición del ingrediente, cantidad). */
    private void receta(String titulo, CategoriaReceta categoria, int tiempoMin, int dificultad,
                        String descripcion, List<String> pasos, Object... ingredientesYCantidades) {
        Receta r = new Receta();
        r.setTitulo(titulo);
        r.setCategoria(categoria);
        r.setDescripcion(descripcion);
        r.setPasos(String.join("\n", pasos));
        r.setTiempoMin(tiempoMin);
        r.setDificultad(dificultad);
        for (int i = 0; i < ingredientesYCantidades.length; i += 2) {
            RecetaIngrediente ri = new RecetaIngrediente();
            ri.setReceta(r);
            ri.setIngrediente(porPosicion.get((Integer) ingredientesYCantidades[i]));
            ri.setCantidad((String) ingredientesYCantidades[i + 1]);
            r.getIngredientes().add(ri);
        }
        recetas.save(r);
    }
}
