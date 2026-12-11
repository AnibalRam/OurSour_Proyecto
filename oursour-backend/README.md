# OurSour backend

API REST (Spring Boot 4 + MySQL) para la app Android OurSour: usuarios, ingredientes y recetas.

## Cómo correrlo
1. Enciende MySQL (XAMPP → Start en MySQL). Usuario `root` sin contraseña, puerto 3307.
2. En esta carpeta:
   - Windows: `mvnw.cmd spring-boot:run`
   - Mac/Linux: `./mvnw spring-boot:run`
   (necesita Java 21 instalado)
3. La base `db_oursour` y las tablas se crean solas. Al primer arranque se siembran el usuario
   **admin / 123** y los 18 ingredientes y 8 recetas del catálogo.
4. Prueba en el navegador: http://localhost:8080/api/recetas

Si tu MySQL tiene otra clave, cámbiala en `src/main/resources/application.properties`.

## Endpoints
| Método | Ruta | Respuesta |
|---|---|---|
| POST | `/api/usuarios/registro` | 201, o 409 si el correo ya existe |
| POST | `/api/usuarios/login` | 200, o 401 si las credenciales son incorrectas |
| GET / POST | `/api/ingredientes` | 200 / 201 |
| GET / PUT / DELETE | `/api/ingredientes/{id}` | 200 / 200 / 204 (409 si lo usa una receta) |
| GET / POST | `/api/recetas` | 200 / 201 |
| GET / PUT / DELETE | `/api/recetas/{id}` | 200 / 200 / 204 |

Los errores llegan como `{ "status": 409, "mensaje": "..." }`.

## Pruebas rápidas (curl)
```
curl -X POST localhost:8080/api/usuarios/login -H "Content-Type: application/json" -d "{\"mail\":\"admin\",\"pass\":\"123\"}"
curl -X POST localhost:8080/api/usuarios/registro -H "Content-Type: application/json" -d "{\"nombre\":\"Ana\",\"mail\":\"ana@mail.com\",\"pass\":\"123456\"}"
curl -X POST localhost:8080/api/ingredientes -H "Content-Type: application/json" -d "{\"nombre\":\"Pomelo\",\"categoria\":\"FRUTA\"}"
curl -X DELETE localhost:8080/api/ingredientes/1
```
(el último debe dar 409 porque el Gin lo usan recetas)

## Desde la app Android
- Emulador: `http://10.0.2.2:8080/`
- Celular físico: la IP de tu PC (misma red wifi) y permitir el puerto 8080 en el firewall de Windows.
- Los JSON usan los mismos nombres que las clases de la app (`titulo`, `tiempoMin`, `dificultad`...) y
  los enums viajan como texto (`SOUR`, `LONG_DRINK`, `DESTILADO`...).
- DELETE responde 204 sin cuerpo: en Retrofit declara `suspend fun eliminar(...): Response<Unit>`.

## Pendiente a propósito
- Los endpoints de admin no exigen token (el rol viaja en la respuesta del login y la app decide qué mostrar).
  Para un proyecto real habría que agregar JWT.
- Productos y carrito siguen locales en la app.
