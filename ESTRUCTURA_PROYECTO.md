# Partes del proyecto

Este proyecto es una API REST de supermercado organizada por funcionalidades (*features*). Este archivo sirve como mapa del código; para levantar la aplicación, consulta el [README](README.md), y para las rutas y los cuerpos HTTP, el [contrato OpenAPI](openapi.yaml).

## Vista general

```text
.
├── pom.xml                    Dependencias y compilación con Maven
├── Dockerfile                 Imagen de la API
├── compose.yaml               API y PostgreSQL en contenedores
├── .env.example               Variables de ejemplo para Docker
├── openapi.yaml               Contrato de la API
└── src/
    ├── main/
    │   ├── java/com/example/supermarket/
    │   │   ├── auth/           Registro, login y seguridad JWT
    │   │   ├── users/          Usuarios y roles
    │   │   ├── catalog/        Categorías, productos y stock
    │   │   ├── cart/           Carrito de cada cliente
    │   │   ├── orders/         Compra e historial de pedidos
    │   │   └── shared/         Errores y utilidades comunes
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/  Migraciones SQL de Flyway
    └── test/java/             Pruebas unitarias y de integración
```

La clase `SupermarketApplication` inicia Spring Boot. `application.properties` define la conexión, el puerto y los ajustes de JWT; los valores sensibles se obtienen de variables de entorno.

## Qué contiene cada feature

| Feature | Responsabilidad principal |
| --- | --- |
| `auth` | Registra clientes, verifica credenciales, emite JWT y configura Spring Security. `DevAdminBootstrap` crea el administrador solo en el perfil `dev` cuando se proporcionan sus credenciales. |
| `users` | Define las entidades `UserAccount` y `Role` y sus repositorios. |
| `catalog` | Expone categorías y productos; permite al administrador crearlos, editarlos, actualizar stock y desactivar productos. |
| `cart` | Guarda productos y cantidades por usuario y devuelve un total estimado. |
| `orders` | Convierte el carrito en un pedido, comprueba stock, conserva el precio de compra y muestra el historial del cliente. |
| `shared` | Centraliza `ApiException`, `ApiError`, `GlobalExceptionHandler` y la lectura del ID del usuario autenticado mediante `CurrentUser`. |

Dentro de una feature, `controller` recibe HTTP, `dto` define los datos de entrada o salida, `service` aplica las reglas, `model` contiene las entidades, `repository` accede a la base y `mapper` convierte entidades en respuestas. No todas las features necesitan todas esas carpetas. Cada DTO está en un archivo separado.

## Cómo se conectan las piezas

1. El cliente llama a un controlador. Spring Security valida el JWT cuando la ruta está protegida.
2. En carrito y pedidos, el controlador obtiene `userId` del principal autenticado. Ese ID no se acepta como identidad desde el cuerpo HTTP.
3. El servicio ejecuta la regla de negocio dentro de una transacción y usa repositorios o puertos para acceder a los datos.
4. Un mapper produce el DTO de respuesta; `GlobalExceptionHandler` convierte errores de aplicación y validación en respuestas HTTP consistentes.

`orders` es el ejemplo de inversión de dependencias: `OrderService` depende de `OrderPersistencePort` y `OrderResponsePort`. `OrderJpaAdapter` conecta el primer puerto con los repositorios JPA; `OrderMapper` implementa el segundo mediante MapStruct. Así, el servicio no conoce los repositorios ni el mapper concretos.

Al confirmar una compra, `OrderService` lee el carrito, bloquea cada producto, comprueba el stock, crea el pedido y vacía el carrito en la misma transacción. Cada `OrderItem` guarda el nombre y el precio vigentes en ese momento.

## Base de datos y pruebas

Flyway aplica los archivos de `src/main/resources/db/migration/`. La migración V1 crea el esquema original y V2 transforma los IDs a enteros y los precios a `REAL`. Para cambios futuros, añade una nueva migración; no edites una que ya se haya aplicado.

Las pruebas están en `src/test/java/`: las unitarias y con Mockito comprueban reglas y componentes aislados; `SupermarketIntegrationTest` y `MigrationUpgradeTest` usan PostgreSQL con Testcontainers para comprobar el flujo HTTP, la persistencia y las migraciones. Se ejecutan con `mvn test`.
