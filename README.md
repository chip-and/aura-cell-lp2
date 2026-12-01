# Aura-Cell

Sistema integrado de ventas y comercio electrónico para una tienda de celulares y accesorios. Incluye catálogo público y reservas, administración del inventario, pedidos, clientes, ventas, devoluciones y servicio técnico.

## Requisitos

- Para iniciar la demostración con contenedores, Docker con Compose v2.
- Para trabajar sin contenedores, Java 21 y MySQL 8. El proyecto incluye el wrapper de Maven.

## Inicio local con Docker

1. Copia `.env.example` a `.env`. Usa `Copy-Item .env.example .env` en PowerShell o `cp .env.example .env` en un shell POSIX.
2. Define contraseñas distintas para `MYSQL_ROOT_PASSWORD`, `MYSQL_PASSWORD` y `BOOTSTRAP_ADMIN_PASSWORD`. Configura también `JWT_SECRET` con al menos 32 bytes aleatorios codificados en Base64. Por ejemplo, en PowerShell puedes generar cada valor con `[Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))`.
3. Ejecuta `docker compose config --quiet` para comprobar la configuración y `docker compose up -d --build` para compilar y arrancar la aplicación.
4. Abre [el inicio de sesión](http://localhost:8080/ventas/login/index.html). En una base nueva se crea el administrador con los valores `BOOTSTRAP_ADMIN_USERNAME` y `BOOTSTRAP_ADMIN_PASSWORD` de tu `.env` local.

La base usa un volumen persistente. Las migraciones Flyway se aplican sobre un esquema nuevo y cargan registros de demostración. Esta edición pública tiene migraciones saneadas y usa un esquema nuevo en lugar de los volúmenes de una instalación anterior.

## Ejecución con Java y MySQL

Crea un esquema nuevo y configura `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` en el entorno, junto con `JWT_SECRET` y `BOOTSTRAP_ADMIN_PASSWORD`. Spring Boot reconoce variables de entorno. El archivo `.env` se usa automáticamente con Docker Compose.

En Windows ejecuta `./mvnw.cmd spring-boot:run`. En Linux o macOS ejecuta `sh ./mvnw spring-boot:run`.

## API y pruebas

- [Swagger UI](http://localhost:8080/swagger-ui.html) y [descripción OpenAPI](http://localhost:8080/api-docs). Si la instalación restringe el acceso, inicia sesión como administrador.
- `GET /api/publico/celulares` muestra el catálogo. `POST /api/publico/solicitudes-reserva` recibe una solicitud de reserva.
- `/api/categorias` permite consultar categorías y, con rol administrativo, crearlas, actualizarlas y darlas de baja de forma lógica.
- `/api/pedidos` y los recursos de ventas gestionan operaciones de administración y venta.
- `postman/` incluye una colección para explorar la API local. Los secretos y el token se configuran en el entorno de Postman, sin guardarlos en el repositorio.
- `./mvnw.cmd test` en Windows o `sh ./mvnw test` en Linux o macOS ejecuta las pruebas del proyecto.

El flujo de reservas comprueba disponibilidad y puede registrar un abono para su verificación manual. No realiza cobros en línea. WhatsApp y el correo se inician deshabilitados. Actívalos únicamente con una cuenta y destinatarios de prueba autorizados.
