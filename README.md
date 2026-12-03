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

En una base vacía, Flyway crea las tablas desde `V1`. Si una base ya tiene tablas
creadas por Hibernate, haz primero una copia de seguridad y verifica que su esquema
coincida con `V1`. Después, realiza un baseline de esa base existente una sola vez
con `--spring.flyway.baseline-on-migrate=true` al arrancar el servicio; no dejes esa
opción activada de forma permanente. Flyway registrará la versión inicial existente
sin volver a crear sus tablas. Si el esquema no coincide, respalda los datos y
reconcilia el esquema antes de activar el baseline; no elimines ni recrees la base.
