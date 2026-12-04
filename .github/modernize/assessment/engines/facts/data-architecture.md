# Data Architecture & Persistence Layer

Los servicios de negocio persisten sus entidades con Spring Data JPA/Hibernate en bases MySQL locales separadas. El acceso a datos se distribuye por dominio; no se identificaron Redis, caché de aplicación ni una herramienta de migraciones de esquema.

## Database Configuration

| Servicio/Módulo | DB Type | Perfil | Driver | Conexión | Migración |
|---|---|---|---|---|---|
| `ms-auth` | MySQL | Configuración local por defecto; URL puede sustituirse por variable de entorno | MySQL Connector/J | Base `Autenticacion` en localhost | No identificada; Hibernate actualiza esquema |
| `ms-usuarios` | MySQL | Configuración local por defecto; URL configurable por entorno | MySQL Connector/J | Base `usuarios_db` en localhost | No identificada; Hibernate actualiza esquema |
| `ms-productos` | MySQL | Configuración local por defecto | MySQL Connector/J | Base `productos_db` en localhost | No identificada; Hibernate actualiza esquema |
| `ms-servicios` | MySQL | Configuración local por defecto | MySQL Connector/J | Base `servicios_db` en localhost | No identificada; Hibernate actualiza esquema |
| `ms-ordenes` | MySQL | Configuración local por defecto; URL configurable por entorno | MySQL Connector/J | Base `ordenes_db` en localhost | No identificada; Hibernate actualiza esquema |
| `ms-consulta` | MySQL | Configuración local por defecto | MySQL Connector/J | Base `consulta_db` en localhost | No identificada; Hibernate actualiza esquema |
| `ms-reserva` | MySQL | Configuración local por defecto; URL configurable por entorno | MySQL Connector/J | Base `reservas-db` en localhost | No identificada; Hibernate actualiza esquema |
| `ms-carrito` | MySQL | Configuración local por defecto | MySQL Connector/J | Base `db_carrito` en localhost | No identificada; Hibernate actualiza esquema |

Las URLs usan nombres de bases independientes y `ddl-auto=update`; no se hallaron perfiles de DB alternativos, Flyway, Liquibase ni scripts de migración en el material revisado. HikariCP es el pool por defecto de Spring Boot; no se encontró configuración explícita de tamaños. El arranque de `ms-auth` crea cuentas de prueba configuradas y pide a Usuarios crear perfiles si aún no existen. Se omiten valores de credenciales de prueba del informe.

## Data Ownership per Service

| Servicio | Tablas/entidades propias | ORM | Caché | Notas |
|---|---|---|---|---|
| `ms-auth` | `AuteUsuario` | Hibernate/JPA | No identificada | Cuenta, hash de contraseña, email y rol. |
| `ms-usuarios` | `PerfilUsuario` | Hibernate/JPA | No identificada | Perfil vinculado por `idAuth` como referencia lógica a Auth. |
| `ms-productos` | `Producto` | Hibernate/JPA | No identificada | Catálogo y stock. |
| `ms-servicios` | `Servicio` | Hibernate/JPA | No identificada | Catálogo de prestaciones. |
| `ms-ordenes` | `Orden`, colección `DetalleOrden`, `ComprobantePrueba` | Hibernate/JPA | No identificada | Detalles como `@ElementCollection`; comprobante tiene asociación lógica única a orden. |
| `ms-consulta` | `Consulta` | Hibernate/JPA | No identificada | Mensajes de contacto y marca de respuesta. |
| `ms-reserva` | `Reserva` | Hibernate/JPA | No identificada | Cliente, mascota, servicio, fecha y estado. |
| `ms-carrito` | `Carrito`, `ItemCarrito` | Hibernate/JPA | No identificada | Carrito persistido, aunque el frontend actual conserva su carrito en localStorage. |

## Entity Model

Los modelos JPA clave son `AuteUsuario`, `PerfilUsuario`, `Producto`, `Servicio`, `Orden`, `DetalleOrden`, `ComprobantePrueba`, `Consulta`, `Reserva`, `Carrito` e `ItemCarrito`. Las relaciones Auth-Perfil, Orden-Comprobante y referencias a IDs de otros servicios son asociaciones lógicas: no constituyen una FK compartida entre bases de datos.

<!-- mermaid-checked: every attribute is `<type> <name> [<key>] ["<description>"]` with at most one of PK/FK/UK, no \n in descriptions, no {} in descriptions, every relationship label is double-quoted -->
```mermaid
erDiagram
    Orden ||--o{ DetalleOrden : "contains"
    Orden ||--o| ComprobantePrueba : "has logical receipt"
    Carrito ||--o{ ItemCarrito : "contains"
    AuteUsuario {
        int id PK
        string email UK
        string passwordHash
        string rol
    }
    PerfilUsuario {
        int id PK
        int idAuth
        string email
        string nombre
        string apellidos
        string direccion
    }
    Producto {
        string codigo PK
        string nombre
        decimal precio
        int stock
        string categoria
    }
    Servicio {
        string codigo PK
        string nombre
        decimal precio
        string categoria
    }
    Orden {
        int id PK
        int clienteId
        string emailCliente
        decimal total
        string estado
    }
    DetalleOrden {
        int ordenId FK
        string codigoProducto
        int cantidad
        decimal precioUnitario
        decimal subtotal
    }
    ComprobantePrueba {
        int id PK
        int ordenId UK "unique logical association; no ORM FK"
        string codigoPrueba UK
        decimal neto
        decimal iva
        decimal total
    }
    Consulta {
        int id PK
        string email
        string mensaje
        boolean respondida
    }
    Reserva {
        int id PK
        string emailCliente
        string nombreMascota
        string servicio
        string estado
    }
    Carrito {
        int id PK
        int usuarioId UK
    }
    ItemCarrito {
        int id PK
        int carritoId FK
        string tipo
        string codigo
        int cantidad
    }
```

`Orden` contiene los items como `@ElementCollection` y una columna de orden para su posición. `Carrito` tiene items asociados por JPA. La entidad de comprobante guarda `ordenId` con restricción de unicidad, pero no mapea un `@OneToOne` ni declara una FK explícita. Los demás IDs entre servicios no son relaciones ORM.

## Key Repository Methods

| Servicio | Repositorio | Métodos destacados | Propósito |
|---|---|---|---|
| Auth | `AuteRepository` | `findByEmail`, `findByEmailIgnoreCase`, `existsByEmailIgnoreCase`, `countByRolIgnoreCase` | Búsqueda normalizada, unicidad y conteo de administradores/roles. |
| Usuarios | `PerfilUsuarioRepository` | `findByIdAuth(Integer)`, `findByEmailIgnoreCase(String)` | Resolver perfil desde identidad Auth o email. |
| Productos | `ProductoRepository` | Solo CRUD heredado de `JpaRepository` | Código de producto como identificador. |
| Servicios | `ServicioRepository` | `findByCategoriaIgnoreCase`, `findByEspecieContainingIgnoreCase` | Filtrar catálogo por categoría/especie. |
| Órdenes | `OrdenRepository` | `findByClienteIdOrderByFechaCreacionDesc`, `findAllByOrderByFechaCreacionDesc` | Historial de cliente y listado administrativo cronológico. |
| Órdenes | `ComprobantePruebaRepository` | `findByOrdenId(Long)` | Obtener el documento simulado asociado a una orden. |
| Reservas | `ReservaRepository` | `findByEmailCliente`, `findByEstado` | Historial por email y filtro por estado. |
| Consultas | `ConsultaRepository` | Solo CRUD heredado de `JpaRepository` | Lectura, guardado y eliminación. |
| Carrito | `CarritoRepository` | `findByUsuarioId(Long)` | Recuperar o inicializar el carrito de la identidad indicada. |
| Carrito | `ItemCarritoRepository` | Solo CRUD heredado | Persistir y eliminar items. |

Los métodos CRUD estándar de `JpaRepository` se omiten de la tabla. No se encontraron consultas nativas o procedimientos almacenados.

## Caching Strategy

No se identificó un proveedor Redis, Caffeine, Ehcache, Spring Cache, caché de segundo nivel configurada ni anotaciones de caché. Los catálogos y perfiles se leen desde las bases de datos a través de sus servicios.

## Data Ownership Boundaries

Cada servicio posee su base lógica y consulta a otros dominios mediante REST síncrono; no se detectó lectura directa de tablas de otro servicio. `ms-auth` envía operaciones de perfil a `ms-usuarios`, mientras `ms-ordenes` solicita precio/stock a `ms-productos`. El frontend hace solicitudes separadas para perfil, historial de órdenes, reservas y catálogos. No hay un modelo CQRS formal, réplica de lectura, eventos, outbox ni transacción distribuida.

El Gateway enruta por nombre de servicio con Eureka, pero la integración interna de Auth/Órdenes usa clientes REST con URLs configuradas y `RestTemplate`. La operación compuesta de orden y descuento de stock cruza dos bases; la transacción local de órdenes no puede garantizar rollback atómico en Productos.

### Data Classification & Sensitivity

| Entidad | Campos sensibles / potencialmente sensibles | Clasificación | Controles identificados |
|---|---|---|---|
| `AuteUsuario` | Email, hash de contraseña | PII / credencial | Contraseña almacenada con BCrypt; no se identificó cifrado de columnas. |
| `PerfilUsuario` | RUN, nombre, apellidos, fecha de nacimiento, región, comuna, dirección, email | PII | Control de acceso JWT y rol en el servicio; no se identificó cifrado de campo ni enmascaramiento. |
| `Reserva` | Nombre/email del cliente, nombre de mascota y detalles de servicio/fecha | PII; datos potencialmente sensibles | No se identificó Spring Security en el servicio; sin cifrado/enmascaramiento observado. |
| `Consulta` | Email, nombre y texto libre de consulta que podría contener datos de salud | PII y potencial dato sensible | No se identificó Spring Security; sin cifrado/enmascaramiento observado. |
| `Orden` / `ComprobantePrueba` | Email, ID cliente, RUN/RUT emisor y datos monetarios | PII y datos transaccionales | JWT/roles en Órdenes; no se identificó cifrado de campo. |
| `Producto`, `Servicio`, `Carrito` | Códigos, precios, cantidades; carrito asociado a ID de usuario | Ninguna o dato comercial; el vínculo del carrito puede ser PII indirecta | No se identificó control de acceso de backend para Carrito. |
| Todas las entidades | No se observaron campos de tarjetas de pago | PCI no detectado | No hay procesamiento de pagos identificado. |

Las conexiones locales usan HTTP y las bases se configuran para MySQL local; la revisión no confirmó cifrado de disco administrado por la infraestructura.
