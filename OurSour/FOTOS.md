# Fotos de los tragos

Copia las fotos a `app/src/main/res/drawable-nodpi/` con estos nombres (minúsculas, sin espacios ni tildes):

| Archivo | Se usa en |
|---|---|
| receta_1.jpg | Pisco Sour |
| receta_2.jpg | Gin Sour |
| receta_3.jpg | Gin Tonic |
| receta_4.jpg | Vodka Mule |
| receta_5.jpg | Mojito |
| receta_6.jpg | Margarita |
| receta_7.jpg | Limonada de Frutilla |
| receta_8.jpg | Maracuyá Sunrise |
| categoria_sour.jpg | Tarjeta "Sours" en Explorar |
| categoria_long_drink.jpg | Tarjeta "Long drinks" en Explorar |
| categoria_mocktail.jpg | Tarjeta "Mocktails" en Explorar |
| producto_1.jpg / producto_2.jpg / producto_3.jpg | Our Sour Limón / Maracuyá / Frutilla (Comprar) |

- Cada `receta_N` se ve en el trago del día (Home), la lista de recetas, favoritos y la cabecera del detalle.
- Las recetas creadas desde el panel de admin tienen id 9, 10, ...; si quieres foto para ellas, agrega `receta_9.jpg`, etc.
  Sin foto muestran el degradé de siempre.
- Tamaño recomendado: ~800 px de ancho, JPG, menos de 150 KB cada una.
- Usa una sola extensión por nombre (no dejes `receta_1.jpg` y `receta_1.png` juntos).
- Fuentes libres: Unsplash, Pexels, Pixabay. Anota el autor para los créditos.
- Después de copiar las fotos: Build > Rebuild Project y ejecutar.

## Fondo
El fondo (crema con degradé menta, rodajas de limón y de lima, y hojitas verdes) está en `view/components/Fondo.kt`
y se aplica a toda la app en `AppNavigation.kt`. Se dibuja con Canvas, no usa imágenes.
