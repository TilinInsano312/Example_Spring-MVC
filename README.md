# Supermarket API

API REST de ejemplo para un supermercado. Incluye JWT, Spring Security, PostgreSQL, JPA, MapStruct, Flyway y organización vertical por funcionalidades.

## Arranque con Docker

Requiere Docker y Docker Compose. Copia `.env.example` a `.env`, cambia el secreto y la contraseña, y ejecuta:

```bash
docker compose up --build
```

La API queda en `http://localhost:8080`. Si el puerto está ocupado, ajusta `API_PORT` en `.env`. `GET /actuator/health` permite comprobar el arranque. El perfil `dev` crea o habilita un administrador únicamente cuando se configuran `ADMIN_EMAIL` y `ADMIN_PASSWORD`. El registro público siempre crea clientes.

Para ejecutar sin Docker, inicia PostgreSQL, configura `DB_URL`, `DB_USER`, `DB_PASSWORD` y `JWT_SECRET` (mínimo 32 bytes), y usa `mvn spring-boot:run`. El esquema se crea mediante Flyway; Hibernate solo lo valida.

## Uso rápido

Registra un cliente:

```bash
curl -i -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"cliente@example.com","password":"claveSegura123"}'
```

Inicia sesión con `POST /api/v1/auth/login` usando el mismo JSON. Usa `accessToken` en `Authorization: Bearer <token>`. El administrador configurado en `.env` inicia sesión por la misma ruta y puede crear categorías y productos. El contrato completo, con ejemplos y respuestas de error, está en [openapi.yaml](openapi.yaml).

## Organización

- `auth`: registro, login, emisión y validación de JWT.
- `users`: usuarios y roles.
- `catalog`: categorías, productos y stock.
- `cart`: carrito del cliente.
- `orders`: confirmación de compra e historial.
- `shared`: errores y utilidades comunes.

Cada feature tiene subcarpetas `controller`, `service`, `model`, `dto`, `repository` y `mapper` según lo que necesita. Cada DTO tiene su propio archivo. Para modificar una funcionalidad, empieza por su DTO y contrato OpenAPI; después actualiza servicio, mapper y controlador. Si cambias tablas, añade una migración nueva en `src/main/resources/db/migration` en lugar de editar una ya aplicada. Los comentarios en el código explican únicamente reglas de negocio menos evidentes.

## Reglas del ejemplo

El carrito guarda cantidades y muestra un total estimado. Al confirmar, el servidor vuelve a leer los precios, bloquea los productos, comprueba el stock y crea el pedido en una transacción. Cada ítem del pedido conserva el nombre y precio de ese momento. Un producto desactivado deja de aparecer en el catálogo y no puede comprarse, pero permanece asociado a pedidos anteriores. No hay pasarela de pago ni cancelación de pedidos.

Los IDs públicos y de base de datos son enteros. La migración V2 transforma los UUID históricos de V1 y conserva las relaciones de una base existente. Los precios y totales usan `float`/`REAL` por diseño de este ejemplo; pueden tener pequeñas diferencias de redondeo decimal.

Los JWT expiran en 60 minutos e incluyen el ID del usuario para las operaciones del carrito y los pedidos. El ID siempre sale del token, nunca del cuerpo de la petición. Los tokens emitidos antes de este cambio deben renovarse. Los permisos del token reflejan los roles al iniciar sesión; tras cambiar un rol, el usuario debe volver a autenticarse. Usa un secreto distinto y privado fuera de desarrollo.

## Pruebas

```bash
mvn test
```

Las pruebas unitarias y con Mockito no requieren Docker. La prueba de integración usa Testcontainers con PostgreSQL y se omite si Docker no está disponible. Verifica migraciones, seguridad, compra y rechazo por stock insuficiente.
