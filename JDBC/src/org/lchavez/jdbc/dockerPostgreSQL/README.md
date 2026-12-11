# PostgreSQL con Docker para la Sección 34 - JDBC

Guía paso a paso para levantar PostgreSQL en un contenedor y conectarlo desde Java (JDBC) y desde una interfaz gráfica.

## ¿DBeaver o un contenedor con interfaz gráfica?

**Sí es viable conectar DBeaver al contenedor, y es la opción recomendada.**

| Opción | Ventajas | Desventajas |
|---|---|---|
| **DBeaver** (instalado en tu equipo) | Mismo cliente para PostgreSQL, MySQL y otros motores. No consume recursos del contenedor. Editor SQL, diagramas ER y exportación de datos. Es lo que se usa en la mayoría de equipos. | Hay que instalarlo una sola vez. |
| **pgAdmin** (en otro contenedor) | Todo queda en Docker y se levanta con un comando. Es la herramienta oficial de PostgreSQL. | Solo sirve para PostgreSQL. Es más pesado y lento. Dentro de Docker, el host del servidor es `postgres`, no `localhost`, lo que suele confundir. |

Esta guía usa **DBeaver como opción principal**. Al final hay un apartado opcional para agregar pgAdmin al mismo `docker-compose.yml`.

---

## Requisitos

- Docker Desktop instalado y en ejecución (comprueba que la ballena aparezca en la barra de menú).
- DBeaver Community: https://dbeaver.io/download/
- Puerto `5432` libre en tu equipo (si tienes PostgreSQL instalado localmente, ver Solución de problemas).

Verifica Docker:

```bash
docker --version
docker compose version
```

---

## Paso 1. Crear el archivo `docker-compose.yml`

Crea este archivo dentro de esta misma carpeta (`dockerPostgreSQL`):

```yaml
services:
  postgres:
    image: postgres:16
    container_name: postgres-jdbc
    restart: unless-stopped
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres123
      POSTGRES_DB: curso_java
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres -d curso_java"]
      interval: 10s
      timeout: 5s
      retries: 5

volumes:
  postgres_data:
```

Qué hace cada parte:

- `image: postgres:16`: versión fija. Evita sorpresas que trae `latest`.
- `POSTGRES_*`: usuario, contraseña y base de datos que se crean la primera vez.
- `ports: "5432:5432"`: expone el puerto del contenedor en tu equipo (`puerto_local:puerto_contenedor`).
- `volumes`: guarda los datos en un volumen de Docker. **Sin esto, perderías todo al borrar el contenedor.**
- `healthcheck`: permite saber cuándo la base está lista para recibir conexiones.

> Las credenciales son solo para desarrollo local. En un proyecto real nunca se versionan: se usan variables de entorno o un archivo `.env` fuera de Git.

---

## Paso 2. Levantar el contenedor

Desde la terminal, dentro de esta carpeta:

```bash
cd ruta/a/JDBC/src/org/lchavez/jdbc/dockerPostgreSQL
docker compose up -d
```

La primera vez descarga la imagen, por lo que puede tardar un poco.

## Paso 3. Verificar que está funcionando

```bash
docker compose ps
```

El estado debe indicar `running` y, pasados unos segundos, `healthy`.

Ver los logs:

```bash
docker compose logs -f postgres
```

Debe aparecer: `database system is ready to accept connections`. Sal de los logs con `Ctrl + C`.

Probar el acceso con `psql` dentro del contenedor:

```bash
docker exec -it postgres-jdbc psql -U postgres -d curso_java
```

Dentro de `psql`:

```sql
SELECT version();
\dt        -- listar tablas
\q         -- salir
```

---

## Paso 4. Conectar DBeaver

1. Abre DBeaver y pulsa **Nueva conexión** (icono del enchufe con `+`).
2. Elige **PostgreSQL** y pulsa **Siguiente**.
3. Rellena los datos:

| Campo | Valor |
|---|---|
| Host | `localhost` |
| Puerto | `5432` |
| Base de datos | `curso_java` |
| Usuario | `postgres` |
| Contraseña | `postgres123` |

4. Pulsa **Probar conexión**. La primera vez DBeaver ofrece descargar el driver de PostgreSQL: acepta.
5. Pulsa **Finalizar**.
6. Abre un editor SQL con `Ctrl + ]` (en Mac `Cmd + ]`) y prueba:

```sql
SELECT current_database(), current_user, version();
```

> Importante: los datos se ven en DBeaver porque el contenedor publica el puerto `5432`. Si cambias el mapeo de puertos, cambia también el puerto en DBeaver.

---

## Paso 5. Crear una tabla de prueba

```sql
CREATE TABLE producto (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre  VARCHAR(100)  NOT NULL,
    precio  NUMERIC(10,2) NOT NULL,
    creado  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO producto (nombre, precio) VALUES ('Laptop', 15999.90), ('Mouse', 299.50);

SELECT * FROM producto;
```

Notas respecto a MySQL:

- `AUTO_INCREMENT` pasa a `GENERATED ALWAYS AS IDENTITY`.
- `DATETIME` pasa a `TIMESTAMP`.
- Usa nombres en minúsculas y `snake_case`, sin comillas.

---

## Paso 6. Conectar desde Java (JDBC)

Datos de conexión:

```
URL:      jdbc:postgresql://localhost:5432/curso_java
Usuario:  postgres
Password: postgres123
Driver:   org.postgresql.Driver
```

Dependencia Maven (compatible con Java 8):

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.4</version>
</dependency>
```

Si tu proyecto IntelliJ no usa Maven ni Gradle, descarga el `.jar` desde https://jdbc.postgresql.org/download/ y agrégalo en `File > Project Structure > Libraries`.

Prueba mínima:

```java
String url = "jdbc:postgresql://localhost:5432/curso_java";
try (Connection conn = DriverManager.getConnection(url, "postgres", "postgres123")) {
    //-> true
    System.out.println(conn.isValid(2));
} catch (SQLException e) {
    e.printStackTrace();
}
```

---

## Comandos del día a día

| Acción | Comando |
|---|---|
| Levantar | `docker compose up -d` |
| Detener (conserva datos) | `docker compose stop` |
| Iniciar de nuevo | `docker compose start` |
| Ver estado | `docker compose ps` |
| Ver logs | `docker compose logs -f postgres` |
| Entrar a psql | `docker exec -it postgres-jdbc psql -U postgres -d curso_java` |
| Apagar y quitar contenedor (conserva datos) | `docker compose down` |
| **Borrar todo, incluidos los datos** | `docker compose down -v` |

Respaldo rápido de la base:

```bash
docker exec postgres-jdbc pg_dump -U postgres curso_java > respaldo_curso_java.sql
```

---

## Opcional: agregar pgAdmin como interfaz web

Si prefieres una GUI dentro de Docker, añade este servicio bajo `services:` en el mismo `docker-compose.yml`:

```yaml
  pgadmin:
    image: dpage/pgadmin4:latest
    container_name: pgadmin-jdbc
    restart: unless-stopped
    environment:
      PGADMIN_DEFAULT_EMAIL: admin@local.dev
      PGADMIN_DEFAULT_PASSWORD: admin123
    ports:
      - "5050:80"
    depends_on:
      postgres:
        condition: service_healthy
```

Aplica los cambios:

```bash
docker compose up -d
```

Entra en http://localhost:5050 con `admin@local.dev` / `admin123` y registra el servidor:

| Campo | Valor |
|---|---|
| Host | **`postgres`** (nombre del servicio, no `localhost`) |
| Puerto | `5432` |
| Base de datos | `curso_java` |
| Usuario | `postgres` |
| Contraseña | `postgres123` |

> Dentro de la red de Docker, un contenedor llega a otro por el nombre de su servicio. `localhost` apuntaría al propio pgAdmin.

---

## Solución de problemas

**El puerto 5432 ya está en uso**

Tienes otro PostgreSQL corriendo. Cambia el mapeo a `"5433:5432"` en el compose, ejecuta `docker compose up -d` y usa el puerto `5433` en DBeaver y en la URL JDBC.

**`Connection refused` desde Java o DBeaver**

- Comprueba que `docker compose ps` muestre el contenedor en `running`.
- Espera a que esté en `healthy`.
- Revisa que el puerto de la URL coincida con el mapeo.

**`password authentication failed`**

Las variables `POSTGRES_*` solo se aplican la **primera vez** que se crea el volumen. Si cambiaste la contraseña después, ejecuta `docker compose down -v` y vuelve a levantar (esto borra los datos).

**`No suitable driver found`**

Falta el `.jar` del driver en el classpath del proyecto (ver Paso 6).

**DBeaver no descarga el driver**

Revisa tu conexión a internet o descarga el `.jar` manualmente desde `Database > Driver Manager > PostgreSQL > Download`.

---

## Recomendaciones para proyectos reales

- No guardar credenciales en el código ni en el repositorio: usar `.env` y añadirlo a `.gitignore`.
- Usar un usuario propio de la aplicación con permisos limitados, no `postgres`.
- Usar un pool de conexiones (HikariCP) en lugar de `DriverManager`.
- Versionar el esquema con migraciones (Flyway o Liquibase) en vez de ejecutar SQL a mano.
