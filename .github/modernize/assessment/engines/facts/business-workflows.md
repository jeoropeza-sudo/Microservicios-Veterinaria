# Core Business Workflows

El sistema permite que clientes consulten productos y servicios de una veterinaria, creen reservas, realicen compras de productos y revisen su perfil e historial. El personal administrador gestiona catálogos, cuentas, reservas y consultas recibidas.

## Domain Entities

| Entidad | Servicio / Bounded Context | Significado de negocio | Relaciones clave |
|---|---|---|---|
| Cuenta | Auth / Identidad | Identidad con credenciales y rol. | Identifica el perfil de Usuarios mediante `idAuth`; es dueño lógico de órdenes y reservas. |
| Perfil | Usuarios / Clientes | Datos personales del cliente, separados de sus credenciales. | Se relaciona con Cuenta a través del ID de Auth, no mediante FK entre bases. |
| Producto | Productos / Catálogo | Bien vendible con precio y stock. | Se copia como snapshot en el detalle de una orden; no hay FK compartida. |
| Servicio | Servicios / Catálogo | Prestación veterinaria disponible. | Se referencia por código/nombre en una reserva. |
| Orden | Órdenes / Ventas | Compra confirmada perteneciente a un cliente. | Contiene detalles; tiene un comprobante simulado asociado por `ordenId`. |
| Detalle de orden | Órdenes / Ventas | Snapshot de producto, cantidad y precio al comprar. | Pertenece a una orden. |
| Comprobante de prueba | Órdenes / Documentación de venta | Resumen simulado de neto, IVA y total. | Una emisión de prueba por orden; no es DTE tributario. |
| Reserva | Reservas / Agenda | Solicitud de atención con cliente, mascota, servicio y horario. | Asociada al cliente por email, no por una FK a Usuarios. |
| Consulta | Consultas / Atención | Mensaje enviado por formulario de contacto. | Puede marcarse como respondida. |
| Carrito | Carrito / Compra temporal | Selección temporal persistida de un usuario. | Contiene items, pero React no usa actualmente este servicio. |

## Service-to-Domain Mapping

| Servicio | Contexto | Entidades propias | Dependencias externas |
|---|---|---|---|
| `ms-auth` | Identidad y acceso | Cuenta | REST síncrono a Usuarios al crear/eliminar perfiles. |
| `ms-usuarios` | Perfil de cliente | Perfil | Valida JWT para identidad; recibe llamados internos con header compartido. |
| `ms-productos` | Catálogo e inventario | Producto | Consultado por Órdenes para validar precio/stock y descontar unidades. |
| `ms-servicios` | Catálogo de prestaciones | Servicio | Consumido por React al mostrar prestaciones; no hay integración backend para reservar. |
| `ms-ordenes` | Venta de productos | Orden, detalle, comprobante | REST a Productos; JWT con identidad y rol. |
| `ms-reserva` | Agenda | Reserva | React crea y consulta por email. |
| `ms-consulta` | Contacto | Consulta | React crea consultas; administración las marca respondidas/elimina. |
| `ms-carrito` | Compra temporal | Carrito, item | Independiente en el estado actual; React almacena el carrito en localStorage. |
| `api-gateway` | Entrada de APIs | Ninguna | Enruta por Eureka; no agrega respuestas. |

## Primary Workflows

### Workflow 1: Inicio de sesión y perfil

1. React envía las credenciales a Auth por `POST /api/aute/login`.
2. Auth valida la cuenta y emite JWT con identidad y rol.
3. React guarda el token y la sesión en `localStorage`; el wrapper de API envía `Authorization: Bearer <token>`.
4. React consulta el perfil en Usuarios y puede cargar órdenes y reservas con solicitudes separadas.
5. Usuarios valida el JWT y obtiene el perfil vinculado al ID de Auth.

Al iniciar Auth, un `ApplicationRunner` crea cuentas de prueba configuradas que aún no existan y solicita la creación de su perfil base en Usuarios. El informe no expone las contraseñas de demostración.

### Workflow 2: Compra de producto

1. React reúne los productos del carrito local y envía solo códigos y cantidades en `POST /api/ordenes`.
2. Gateway enruta la petición a Órdenes mediante Eureka. Spring Security verifica JWT y rol.
3. Órdenes consolida códigos repetidos, valida cantidades y solicita a Productos los datos actuales.
4. Órdenes compara stock, calcula subtotales con los precios devueltos por Productos y pide descontar el stock.
5. Órdenes guarda la compra confirmada y crea un comprobante de prueba con desglose de neto e IVA.
6. La respuesta vuelve con el detalle y comprobante, y React lo muestra en el perfil.

Si no hay stock suficiente o falla la llamada al catálogo, la operación de orden devuelve un error. No hay transacción distribuida; una falla después de descontar stock podría dejar cambios parciales. El comprobante está marcado como simulación y no tiene validez tributaria ni folio autorizado.

### Workflow 3: Reserva de un servicio

1. React obtiene el usuario autenticado y construye una `Reserva` con cliente, mascota, servicio y fecha/hora.
2. Envía la petición a `POST /api/reservas` a través del Gateway.
3. Reservas guarda el registro y usa `PENDIENTE` cuando no se especifica estado.
4. El perfil recupera reservas por email con `GET /api/reservas/cliente/{email}`.
5. Administración puede cambiar el estado o eliminar la reserva.

En la implementación examinada, el servicio de Reservas no muestra Spring Security. El control de pantallas y botones React no sustituye la autorización en el servidor.

### Workflow 4: Consulta de contacto

React envía el formulario de contacto a `POST /api/consultas`; Consultas guarda el mensaje. La administración consulta la lista y puede marcar una entrada como respondida o eliminarla. El texto libre puede contener información personal o de salud, por lo que requiere tratamiento cuidadoso.

### Other Workflows

- Administrador crea una cuenta mediante Auth; Auth crea el perfil base en Usuarios. La eliminación de la cuenta pide eliminar también el perfil.
- CRUD de Productos y Servicios actualiza sus respectivos catálogos. La actualización de stock se usa durante la compra.
- El carrito backend ofrece persistencia por usuario, pero la interfaz React actual usa `localStorage` y no llama a la API de Carrito.

## Cross-Service Data Flows

- **Auth a Usuarios:** REST síncrono para crear o eliminar el perfil vinculado por `idAuth`. Si Usuarios no responde, Auth no puede completar limpiamente esa sincronización; no se identificó cola ni compensación duradera.
- **Órdenes a Productos:** REST síncrono para leer precio/stock y descontar. El snapshot de nombre, código, precio y subtotal en la orden conserva el precio aplicado al momento de la compra. Sin retry/circuit breaker ni transacción distribuida.
- **React a varios servicios:** el Gateway enruta cada ruta, sin agregar payloads. React orquesta las llamadas a perfil, órdenes y reservas; el catálogo de productos y servicios se carga desde servicios diferentes.
- **Carrito:** existe una API independiente y base propia, pero está desconectada del Gateway y del flujo actual React. El estado del navegador no se comparte automáticamente entre dispositivos y se pierde si se limpia el almacenamiento local.
- No se observaron eventos, pub/sub, colas ni tareas programadas que alteren el flujo de compra/reserva.

## Business Workflow Sequence

<!-- mermaid-checked: every participant uses `participant Id as "Label"`, no \n in aliases/messages/notes, every alt/opt/loop closed by end, no `:` inside any alias -->
```mermaid
sequenceDiagram
    participant Client as "Cliente en React"
    participant Gateway as "API Gateway"
    participant Eureka as "Eureka"
    participant Orders as "Servicio de Órdenes"
    participant Products as "Servicio de Productos"
    participant OrderDb as "Base de Órdenes"
    participant ProductDb as "Base de Productos"

    Client->>Gateway: Envía compra con JWT y productos
    Gateway->>Eureka: Busca instancia ms-ordenes
    Eureka-->>Gateway: Devuelve dirección de instancia
    Gateway->>Orders: Reenvía POST /api/ordenes
    Orders->>Orders: Verifica usuario y consolida cantidades
    Orders->>Products: Solicita precio y stock por código
    Products->>ProductDb: Lee catálogo
    ProductDb-->>Products: Devuelve producto
    Products-->>Orders: Devuelve precio y stock actual
    alt Hay stock suficiente
        Orders->>Products: Solicita descuento de stock
        Products->>ProductDb: Guarda stock actualizado
        ProductDb-->>Products: Confirma actualización
        Products-->>Orders: Devuelve producto actualizado
        Orders->>OrderDb: Guarda orden y detalles
        OrderDb-->>Orders: Devuelve orden persistida
        Orders->>OrderDb: Guarda comprobante de prueba
        OrderDb-->>Orders: Devuelve comprobante simulado
        Orders-->>Gateway: Devuelve orden confirmada y comprobante
        Gateway-->>Client: Responde 201 Created
    else Falta stock o falla catálogo
        Orders-->>Gateway: Devuelve error de negocio o dependencia
        Gateway-->>Client: Muestra error de compra
    end
```

## Business Rules & Decision Logic

- El registro y login exigen email y contraseña; el endpoint de registro verifica formato y longitud mínima. Auth guarda el hash BCrypt, no la contraseña en texto plano.
- Los roles principales son `ADMIN` y `CLIENTE`. Auth, Usuarios y Órdenes aplican JWT/roles en backend. La interfaz React también limita rutas, pero ese control visual no protege endpoints públicos.
- Una orden debe tener al menos un item. Cada código y cantidad se valida; cantidades repetidas se suman, y overflow se rechaza. Precio y stock se consultan al servicio dueño del catálogo para no confiar en el total enviado por el navegador.
- La orden se guarda como `CONFIRMADA` al concluir el flujo y conserva snapshot de productos. Producto es la fuente de verdad de stock; Servicios es la fuente de verdad del catálogo de atenciones.
- La reserva obtiene estado `PENDIENTE` si el cliente no envía uno. Los cambios de estado se normalizan a mayúscula; no se observa una máquina de estados estricta.
- La consulta cambia a `respondida=true` al usar el endpoint correspondiente.
- El comprobante se genera junto a la orden, es único por orden y expresa neto, tasa de IVA, IVA y total. Es un documento de prueba de software, no una boleta/DTE aceptada por SII.
- **Transacciones:** `@Transactional` se usa en algunas operaciones locales. No hay saga ni compensación para sincronizar varias bases. Un fallo entre descuento de stock, persistencia de orden y comprobante puede crear estados parciales.
- **Errores y auditoría:** Órdenes usa errores HTTP de negocio y seguridad; las demás APIs no presentan un formato de error uniforme. No se identificó un registro de auditoría de negocio transversal.
- **Autorización:** autorización de propiedad existe para consultar una orden individual. En contraste, Consultas, Reservas, Catálogos y Carrito no muestran controles Spring Security en sus configuraciones revisadas.
