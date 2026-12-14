# Microservicios Veterinaria

## Requisitos

- JDK 21 (no solo JRE). Instala un JDK y configura `JAVA_HOME` y `PATH` para que apunten a esa instalacion; selecciona el mismo JDK en VS Code.
- Acceso a Maven Central la primera vez que se use el Maven Wrapper, para descargar Maven y las dependencias.
- MySQL y las variables de entorno requeridas por los servicios para ejecutar la aplicacion completa.

Cada microservicio valida que Maven se ejecute con JDK 21 y compila para Java 21. Comprueba el JDK activo con:

```powershell
.\mvnw.cmd -version
```

La salida debe indicar Java 21.

## Compilar y probar todos los servicios

Desde la raiz del repositorio:

```powershell
.\mvnw.cmd verify
```

En Linux o macOS:

```bash
sh ./mvnw verify
```

El POM raiz agrega los diez proyectos Maven para que el mismo comando compile y pruebe todos.
Los POM de cada servicio conservan sus propios parents y dependencias.

Para compilar un servicio individual desde la raiz, usa el mismo wrapper:

```powershell
.\mvnw.cmd -pl ms-servicios verify
```

## Ejecutar desde VS Code

1. Abrir la raiz del repositorio y esperar a que Java/Maven importen los proyectos.
2. Configurar el JDK 21 en VS Code.
3. Asegurarse de que MySQL y las variables locales de entorno esten disponibles.
4. En **Run and Debug**, seleccionar **Veterinaria: todos los microservicios**.

El compound inicia los microservicios, pero no inicia MySQL. Para ejecutar un servicio individual,
seleccionar su configuracion **Spring Boot-...** en Run and Debug.

## Desarrollo con Docker Compose

Se requiere Docker Desktop con Docker Compose v2. Crea el archivo local de variables desde la
plantilla y cambia las contrasenas de desarrollo antes de iniciar:

```powershell
Copy-Item docker/.env.example docker/.env
Copy-Item docker/app.env.example docker/app.env
```

Edita `docker/.env` para la contraseña de MySQL, los orígenes permitidos en
`CORS_ALLOWED_ORIGINS` (separados por comas) y `docker/app.env` para las claves JWT e interna.
Para acceso desde la red local, agrega el origen exacto del equipo que sirve el frontend, por ejemplo
`http://192.168.1.20:3000` para Nginx o `http://192.168.1.20:5173` para Vite.

En Windows también puedes ejecutar `iniciar-veterinaria.bat` desde el Explorador. La primera vez
crea y abre los archivos de configuración locales; guárdalos y vuelve a ejecutar el archivo para
validar Compose, iniciar los servicios y abrir React en el navegador. El lanzador reutiliza las
imágenes Docker ya instaladas; si falta alguna, construye las necesarias.

Para llevar el proyecto a otro equipo, conserva este repositorio y el repositorio del frontend como
carpetas hermanas. No copies `docker/.env` ni `docker/app.env`: contienen configuración local y el
lanzador los crea desde sus plantillas en el equipo nuevo. La primera ejecución sin imágenes
preparadas puede tardar mientras Docker descarga y construye los servicios.

Si quieres evitar esa construcción en el otro equipo, guarda las imágenes después de haberlas
construido en este equipo:

```powershell
$images = docker compose --env-file docker/.env -f docker-compose.yml -f docker-compose.frontend.yml config --images
docker save --output ..\veterinaria-imagenes.tar $images
```

Transfiere ese archivo junto con el ZIP de las carpetas del proyecto. En el equipo nuevo, abre
PowerShell en la carpeta donde guardaste el TAR y carga las imágenes antes de ejecutar el lanzador:

```powershell
docker load --input .\veterinaria-imagenes.tar
```

El archivo de imágenes no incluye los datos del volumen MySQL; el otro equipo iniciará con una base
de datos nueva. Se requiere Docker Desktop con contenedores Linux y arquitectura x64.

La contraseña de la base se define una sola vez en `MYSQL_ROOT_PASSWORD` y Compose la comparte
con los servicios como `DB_PASSWORD`. Desde la raíz de este repositorio, valida e inicia MySQL,
Eureka, Gateway y los servicios usados por React:

```powershell
docker compose --env-file docker/.env config --quiet
docker compose --env-file docker/.env up --build
```

Para incluir el frontend, clona `Proyecto-Veterinaria-San-Marcos` como repositorio hermano de este
directorio y ejecuta el modo de desarrollo con Vite y recarga de cambios:

```powershell
docker compose --env-file docker/.env -f docker-compose.yml -f docker-compose.frontend-dev.yml up --build
```

Para servir el build estático de React mediante Nginx en lugar de Vite, reemplaza
`docker-compose.frontend-dev.yml` por `docker-compose.frontend.yml` en ese comando.

El Gateway queda por defecto en `http://localhost:18090`, Eureka en `http://localhost:18761` y Vite
en `http://localhost:5173` (Nginx estático usa `http://localhost:3000`). Los puertos de host se
pueden cambiar en `docker/.env`. Si ejecutas Vite en el host mientras el backend está en Compose, configura
`API_PROXY_TARGET=http://localhost:18090`. Las bases MySQL y los microservicios no publican puertos
al host. Compose espera healthchecks exitosos de MySQL, Eureka y los microservicios antes de iniciar
Auth, Órdenes y el frontend. Los servicios Java verifican que responda su documentación OpenAPI y el
Gateway expone su healthcheck de Actuator. El volumen `mysql-data` conserva los datos al ejecutar
`docker compose down`; no uses
`docker compose down -v` salvo que quieras eliminar intencionalmente esa base local.

<<<<<<< HEAD
Swagger anuncia el Gateway como una URL relativa (`/`) para que **Try it out** use el mismo host y
puerto desde el que se abrió Swagger, tanto en localhost como desde otro equipo de la red. Esta
configuración requiere reconstruir las imágenes de los microservicios para que Docker la aplique.
En Windows, después de actualizar el código, ejecuta `actualizar-swagger.bat` una vez con Docker
Desktop abierto. Reconstruye solamente los siete microservicios con Swagger, conserva la base de
datos y vuelve a iniciar el stack. Requiere internet para Maven en la primera reconstrucción.

Los valores de `docker/.env.example` y `docker/app.env.example` son solo marcadores de desarrollo.
No uses este Compose como configuración de producción: los servicios usan una cuenta MySQL de
desarrollo compartida y requieren secretos, permisos, TLS y monitoreo apropiados para producción.
=======
Este Compose está pensado para ejecutar y presentar el proyecto estudiantil. Las plantillas incluyen
valores de ejemplo para facilitar el inicio; puedes cambiarlos en los archivos locales si lo necesitas.
No se requiere configurar perfiles distintos para usar los servicios.

Con Docker Compose, el Swagger de cada servicio se abre desde el Gateway en:

- `http://localhost:18090/swagger/auth/swagger-ui/index.html`
- `http://localhost:18090/swagger/usuarios/swagger-ui/index.html`
- `http://localhost:18090/swagger/productos/swagger-ui/index.html`
- `http://localhost:18090/swagger/servicios/swagger-ui/index.html`
- `http://localhost:18090/swagger/consultas/swagger-ui/index.html`
- `http://localhost:18090/swagger/ordenes/swagger-ui/index.html`
- `http://localhost:18090/swagger/reservas/swagger-ui/index.html`
- `http://localhost:18090/swagger/carrito/swagger-ui/index.html`

En Auth, login es `POST /api/aute/login` con JSON `email` y `password`; no requiere Bearer.
Las demás operaciones protegidas muestran **Authorize** y aceptan el token como `Bearer`.
El documento OpenAPI usa el origen actual para que **Try it out** envíe las llamadas al Gateway.
>>>>>>> 2570680c3ec26c9e90600f3eda85bdd1f74addfb

## Redes restringidas

El wrapper fija la version de Maven, pero la primera ejecucion tambien necesita descargar esa
distribucion y los artefactos declarados en los POM. Si Maven Central esta bloqueado, se requiere
un mirror Maven aprobado por la organizacion o una cache local previamente preparada. El modo
offline solo funciona cuando todos los artefactos necesarios ya estan en la cache.

No guardar credenciales ni secretos en los POM o en este README.

## Migraciones de base de datos

Los servicios con persistencia (`Autenticacion`, `ms-usuarios`, `ms-productos`,
`ms-servicios`, `ms-consulta`, `ms-ordenes`, `ms-reserva` y `ms-carrito/carrito`)
usan Flyway con una base de datos independiente por servicio. Cada uno mantiene sus
migraciones SQL en `src/main/resources/db/migration/`, con nombres versionados como
`V1__crear_tabla_productos.sql`. Al iniciar, Flyway aplica las migraciones pendientes;
Hibernate usa `ddl-auto=validate` para comprobar el esquema sin modificarlo.

Para cambiar el esquema, agrega una nueva migración (`V2__...sql`, `V3__...sql`, etc.);
no edites una migración que ya se aplicó en alguna base.
`api-gateway` y `eureka-server` no tienen persistencia propia y no usan Flyway.

En una base vacía, Flyway crea las tablas desde `V1`. La configuración actual habilita
`baseline-on-migrate` con versión base `0` para bases existentes sin historial: Flyway registra
la base y luego ejecuta `V1`. Las migraciones iniciales usan `CREATE TABLE IF NOT EXISTS` para
no reemplazar tablas existentes, pero eso no corrige diferencias de columnas o restricciones.
Haz una copia de seguridad y comprueba el esquema con `ddl-auto=validate` antes de usar una base
existente; reconcilia cualquier diferencia sin borrar ni recrear datos.
