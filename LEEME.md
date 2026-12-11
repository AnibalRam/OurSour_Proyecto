# Proyecto OurSour

- `oursour-backend/`: API Spring Boot + MySQL (puerto MySQL 3307, API en el 8080).
- `OurSour/`: app Android (Kotlin + Compose + Retrofit).

## Orden para ejecutar
1. Enciende MySQL en XAMPP (puerto 3307).
2. En `oursour-backend`: `.\mvnw.cmd spring-boot:run` (PowerShell) o `mvnw.cmd spring-boot:run` (CMD). Necesita Java 21.
   La base `db_oursour`, el admin (admin / 123), 18 ingredientes y 8 recetas se crean solos.
3. Abre `OurSour` en Android Studio, sincroniza Gradle y ejecuta en el emulador.
   (Celular físico: cambia BASE_URL en RetrofitClient.kt y la IP en network_security_config.xml.)
