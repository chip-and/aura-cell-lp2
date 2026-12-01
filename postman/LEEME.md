# Colección Postman del Sistema de Ventas

La colección consulta la API local de Aura-Cell.

## Uso

1. Inicia Docker y confirma que el API esté activo en `http://localhost:8080`.
2. Importa `SistemaVentas-Postman-Collection.json` en Postman.
3. En las variables de la colección, escribe la contraseña localmente; no se guarda en este archivo.
4. Ejecuta `00 - Autenticación > Iniciar sesión y guardar token`.
5. Ejecuta las peticiones GET para ver los datos de la base del proyecto.

El token se guarda solo en la colección local de Postman y vence según la configuración del API. No compartas el token ni las credenciales ADMIN.

## Alcance

La colección incluye rutas GET ya implementadas, y algunas consultas por ID. No expone directamente todas las tablas físicas. Las tablas internas de migraciones e inicialización no son recursos de negocio; varias tablas de detalle se consultan mediante el recurso padre. Para mostrar todas las tablas SQL de forma individual habrá que agregar endpoints de solo lectura específicos para las que aún no tienen ruta.
