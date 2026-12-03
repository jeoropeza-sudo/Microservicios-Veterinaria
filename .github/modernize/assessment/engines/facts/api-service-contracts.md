# API & Service Communication Contracts

El backend expone APIs REST para autenticación, perfiles, catálogo, órdenes, reservas, consultas y carrito. Las llamadas son síncronas sobre HTTP; el Gateway enruta hacia servicios registrados en Eureka, pero no compone respuestas de varios servicios.

## Service Catalog

| Servicio | Puerto | Categoría | Propósito |
|---|---:|---|---|
| `eureka-server` | 8761 | Infraestructura | Registro y descubrimiento de instancias. |
| `api-gateway` | 8090 | API Layer | Punto de entrada del frontend; enruta por prefijos y balancea con `lb://`. |
| `ms-auth` (proyecto `Autenticacion`) | 8083 | Negocio | Registro, inicio de sesión, JWT, roles y administración de cuentas. |
| `ms-usuarios` | 8087 | Negocio | Perfil personal y administración de perfiles. |
| `ms-productos` | 8081 | Negocio | Catálogo de productos y stock. |
| `ms-servicios` | 8082 | Negocio | Catálogo de servicios veterinarios. |
| `ms-ordenes` | 8084 | Negocio | Órdenes, detalle, consulta de productos y comprobante de prueba. |
| `ms-consulta` | 8080 | Negocio | Consultas enviadas por clientes y su estado de respuesta. |
| `ms-reserva` | 8086 | Negocio | Reservas y cambios de estado. |
| `ms-carrito` (proyecto `ms-carrito/carrito`) | 8085 | Negocio | Carrito persistente por usuario; su API no está conectada al Gateway ni al React actual. |

Todos los servicios backend usan Spring Boot/Java 21 y tienen cliente Eureka, salvo Eureka que es el servidor. El Gateway usa Spring Cloud Gateway WebFlux. Los servicios REST usan Spring MVC, Spring Data JPA y MySQL.

## API Endpoints Inventory

Los prefijos de la primera columna son las rutas externas al pasar por el Gateway. El carrito es una excepción: se consulta directamente en el puerto 8085 y no existe ruta `/api/v1/carrito/**` en el Gateway.

| Servicio | Método | Ruta | Entrada | Salida habitual |
|---|---|---|---|---|
| Autenticación | POST | `/api/aute/registrar` | JSON `RegistroRequestDTO` | 201, mensaje e identidad básica |
| Autenticación | POST | `/api/aute/login` | JSON `LoginRequestDTO` | 200, `AuthResponseDTO` con JWT, rol e identidad |
| Autenticación | GET | `/api/aute/listar` | JWT de ADMIN | 200, lista de `AuteDTO` |
| Autenticación | POST | `/api/aute/admin/usuarios` | JWT ADMIN, `CrearUsuarioAdminDTO` | 201, `AuteDTO` |
| Autenticación | DELETE | `/api/aute/admin/usuarios/{id}` | JWT ADMIN, id entero | 204 |
| Autenticación | PUT | `/api/aute/actualizar-password` | JWT, JSON `ActualizarPasswordDTO` | 200, mensaje |
| Autenticación | GET | `/api/aute/validar-token` | `Authorization: Bearer ...` | 200, `AuteDTO`; 401 si no es válido |
| Usuarios | POST | `/api/usuarios/crear-base` | `CrearPerfilDTO` y `X-Usuarios-Token` interno | 201, `PerfilUsuarioDTO` |
| Usuarios | GET | `/api/usuarios/mi-perfil` | JWT CLIENTE o ADMIN | 200, `PerfilUsuarioDTO` |
| Usuarios | PUT | `/api/usuarios/mi-perfil` | JWT, `ActualizarPerfilDTO` | 200, `PerfilUsuarioDTO` actualizado |
| Usuarios | GET | `/api/usuarios/admin/todos` | JWT ADMIN | 200, lista de `PerfilUsuarioDTO` |
| Usuarios | PUT | `/api/usuarios/admin/{idAuth}` | JWT ADMIN, id de cuenta y `ActualizarPerfilDTO` | 200, `PerfilUsuarioDTO` |
| Usuarios | DELETE | `/api/usuarios/interno/{idAuth}` | `X-Usuarios-Token` interno | 204 |
| Productos | GET | `/api/productos` | — | 200, lista de `Producto` |
| Productos | GET | `/api/productos/{codigo}` | código de producto | 200, `Producto`; 404 si no existe |
| Productos | POST | `/api/productos` | JSON `Producto` | 201; 400 si inválido; 409 si código duplicado |
| Productos | PUT | `/api/productos/{codigo}` | código y JSON `Producto` | 200; 404 si no existe |
| Productos | PATCH | `/api/productos/{codigo}/descontar-stock?cantidad=n` | código y query `cantidad` | 200, producto actualizado; 400 stock insuficiente; 404 ausente |
| Productos | DELETE | `/api/productos/{codigo}` | código | 204; 404 si no existe |
| Servicios | GET | `/api/servicios` | — | 200, lista de `Servicio` |
| Servicios | GET | `/api/servicios/{codigo}` | código de servicio | 200, `Servicio`; 404 si no existe |
| Servicios | POST | `/api/servicios` | JSON `Servicio` | 201; 400 inválido; 409 código duplicado |
| Servicios | PUT | `/api/servicios/{codigo}` | código y JSON `Servicio` | 200; 404 si no existe |
| Servicios | DELETE | `/api/servicios/{codigo}` | código | 204; 404 si no existe |
| Órdenes | POST | `/api/ordenes` | JWT CLIENTE, `CrearOrdenDTO` con `ItemOrdenDTO[]` | 201, `OrdenResponseDTO` con items y `ComprobantePruebaDTO` |
| Órdenes | GET | `/api/ordenes/mis-ordenes` | JWT | 200, órdenes del titular, ordenadas por fecha |
| Órdenes | GET | `/api/ordenes/{id}` | JWT, id | 200 si pertenece al usuario o es ADMIN; 404 si no existe o no corresponde |
| Órdenes | GET | `/api/ordenes/admin/todas` | JWT ADMIN | 200, todas las órdenes |
| Reservas | GET | `/api/reservas` | — | 200, lista de `Reserva` |
| Reservas | GET | `/api/reservas/{id}` | id | 200, `Reserva`; 404 si no existe |
| Reservas | GET | `/api/reservas/cliente/{email}` | email en path | 200, lista de reservas de ese email |
| Reservas | POST | `/api/reservas` | JSON `Reserva` | objeto creado; estado inicial `PENDIENTE` si no se envía |
| Reservas | PUT | `/api/reservas/{id}` | id y JSON `Reserva` | 200; 404 si no existe |
| Reservas | PATCH | `/api/reservas/{id}/estado?estado=...` | id y query `estado` | 200; 404 si no existe |
| Reservas | DELETE | `/api/reservas/{id}` | id | 204 |
| Consultas | GET | `/api/consultas` | — | 200, lista de `Consulta` |
| Consultas | GET | `/api/consultas/{id}` | id | 200, `Consulta`; 404 si no existe |
| Consultas | POST | `/api/consultas` | JSON `Consulta` | 201, consulta guardada |
| Consultas | PUT | `/api/consultas/{id}/responder` | id | 200, consulta marcada respondida; 404 si no existe |
| Consultas | DELETE | `/api/consultas/{id}` | id | 204; 404 si no existe |
| Carrito | GET | `/api/v1/carrito/{usuarioId}` | id de usuario | 200, `Carrito` |
| Carrito | POST | `/api/v1/carrito/{usuarioId}/items` | id y `AgregarItemRequest` | 201, carrito actualizado |
| Carrito | PUT | `/api/v1/carrito/{usuarioId}/items/{tipo}/{codigo}?cantidad=n` | usuario, tipo, código y cantidad | 200, carrito actualizado |
| Carrito | DELETE | `/api/v1/carrito/{usuarioId}/items/{tipo}/{codigo}` | usuario, tipo y código | 200, carrito actualizado |
| Carrito | DELETE | `/api/v1/carrito/{usuarioId}` | id de usuario | 204 |

La API no tiene versionado uniforme. Solo el carrito incorpora `/v1` en su ruta. Los códigos de respuesta descritos son los declarados o devueltos por los controladores revisados; no todos los endpoints tienen un contrato uniforme de errores.

## Management & Observability Endpoints

| Servicio | Endpoint o acceso | Observación |
|---|---|---|
| Eureka | `http://localhost:8761` | Consola web de registro de instancias. |
| Servicios con Springdoc | `/swagger-ui/index.html` y `/v3/api-docs` en cada servicio | Dependencia Springdoc observada en auth, usuarios, productos, servicios, órdenes, consultas, reservas y carrito. |
| Gateway | `/swagger/{auth,usuarios,productos,servicios,ordenes,consultas,reservas}/...` | Rutas de documentación con reescritura al servicio; no existe ruta Swagger para carrito. |
| Autenticación | Actuator incluido en dependencias | No se encontró configuración explícita de métricas personalizadas ni ruta de Actuator en Gateway. |
| Resto de servicios | Sin exposición de Actuator identificada | No se encontraron métricas custom Prometheus ni endpoints de health personalizados. |

El path del Swagger del carrito debe abrirse directamente en `localhost:8085`. Que Swagger permita ejecutar una solicitud no implica que el endpoint esté protegido.

## DTOs & Contracts

- **Autenticación:** `RegistroRequestDTO` y `LoginRequestDTO` son cuerpos de solicitud; `AuthResponseDTO` y `AuteDTO` son respuestas. `CrearUsuarioAdminDTO` y `ActualizarPasswordDTO` cubren operaciones administrativas y de credenciales. Son POJOs con Lombok, no records inmutables.
- **Usuarios:** `CrearPerfilDTO` y `ActualizarPerfilDTO` son requests; `PerfilUsuarioDTO` es una respuesta Java record inmutable.
- **Órdenes:** `CrearOrdenDTO` contiene una lista de `ItemOrdenDTO`; `OrdenResponseDTO` y `DetalleOrdenResponseDTO` son respuestas record. `ComprobantePruebaDTO` describe un documento simulado.
- **Catálogo, consultas, reservas y carrito:** varios endpoints reciben/devuelven las propias entidades (`Producto`, `Servicio`, `Consulta`, `Reserva`, `Carrito`). Eso acopla el contrato HTTP a los modelos JPA.
- No se identificó un DTO de agregación en el Gateway. Jackson realiza la serialización JSON; no se encontraron contratos protobuf o GraphQL.
- Springdoc/OpenAPI ofrece documentación generada desde las dependencias y anotaciones; no se detectó una especificación OpenAPI estática compartida.

## Communication Patterns

- El navegador React llama a `http://localhost:8090`; Gateway enruta prefijos `/api/...` hacia `lb://<service-name>`. Eureka proporciona registro y descubrimiento para el balanceo del Gateway.
- Las llamadas internas revisadas son síncronas REST mediante `RestTemplate`: `ms-auth` sincroniza la creación/eliminación de perfiles con `ms-usuarios`; `ms-ordenes` consulta y descuenta stock llamando a `ms-productos`. En estos clientes la URL se configura como URL de servicio, no como una ruta del Gateway.
- No se encontraron Kafka, RabbitMQ, colas, eventos asíncronos, retry, circuit breaker ni una política explícita común de timeout. Un servicio downstream lento o caído puede hacer fallar la solicitud que lo necesita.
- El Gateway enruta, no agrega datos. La composición del perfil/orden/reservas se realiza en React con solicitudes separadas.
- Autenticación, Usuarios y Órdenes validan JWT y aplican roles en Spring Security. `ms-usuarios` protege rutas administrativas por rol y limita las operaciones internas mediante un header compartido. Productos, Servicios, Consultas, Reservas y Carrito no muestran configuración Spring Security: no asumir que la protección de rutas React protege esos endpoints.
- No se identificó TLS en la configuración local (`http://localhost`). CORS del Gateway permite orígenes locales 5173/3000; varios controladores declaran `@CrossOrigin("*")`.
- No hay transacción distribuida entre stock, orden y comprobante. Una transacción JPA de órdenes no puede revertir por sí misma una actualización ya confirmada en la base de productos.

## Service Technology Matrix

| Servicio | Web | Acceso a datos | Eureka | Gateway | Actuator | Cache | Métricas |
|---|---|---|---|---|---|---|---|
| `eureka-server` | Netflix Eureka Server | Ninguno | Servidor | No | No identificado | No | No identificado |
| `api-gateway` | Spring Cloud Gateway WebFlux | Ninguno | Cliente | Sí | No identificado | No | No identificado |
| `ms-auth` | Spring MVC | Spring Data JPA / MySQL | Cliente | No | Dependencia presente | No identificado | No custom identificadas |
| `ms-usuarios` | Spring MVC | Spring Data JPA / MySQL | Cliente | No | No identificado | No identificado | No identificadas |
| `ms-productos` | Spring MVC | Spring Data JPA / MySQL | Cliente | No | No identificado | No identificado | No identificadas |
| `ms-servicios` | Spring MVC | Spring Data JPA / MySQL | Cliente | No | No identificado | No identificado | No identificadas |
| `ms-ordenes` | Spring MVC | Spring Data JPA / MySQL | Cliente | No | No identificado | No identificado | No identificadas |
| `ms-consulta` | Spring MVC | Spring Data JPA / MySQL | Cliente | No | No identificado | No identificado | No identificadas |
| `ms-reserva` | Spring MVC | Spring Data JPA / MySQL | Cliente | No | No identificado | No identificado | No identificadas |
| `ms-carrito` | Spring MVC | Spring Data JPA / MySQL | Cliente | No | No identificado | No identificado | No identificadas |

## Service Communication Sequence

<!-- mermaid-checked: every participant uses `participant Id as "Label"`, no \n in aliases/messages/notes, every alt/opt/loop closed by end, no `:` inside any alias -->
```mermaid
sequenceDiagram
    participant React as "React Browser"
    participant Gateway as "API Gateway"
    participant Eureka as "Eureka Registry"
    participant Orders as "Orders Service"
    participant Products as "Products Service"
    participant DbOrders as "Orders Database"
    participant DbProducts as "Products Database"

    React->>Gateway: POST /api/ordenes with JWT and item codes
    Gateway->>Eureka: Resolve ms-ordenes instance
    Eureka-->>Gateway: Service address
    Gateway->>Orders: Forward order request
    Orders->>Products: GET product by code
    Products->>DbProducts: Read price and stock
    DbProducts-->>Products: Product data
    Products-->>Orders: Current product data
    alt Stock is sufficient
        Orders->>Products: PATCH decrement stock
        Products->>DbProducts: Save stock change
        DbProducts-->>Products: Updated product
        Products-->>Orders: Stock updated
        Orders->>DbOrders: Save order and details
        DbOrders-->>Orders: Order persisted
        Orders->>DbOrders: Save test receipt
        DbOrders-->>Orders: Receipt persisted
        Orders-->>Gateway: 201 OrdenResponseDTO
        Gateway-->>React: Order and simulated receipt
    else Stock is insufficient or product call fails
        Orders-->>Gateway: Error response
        Gateway-->>React: Request failed
    end
```
