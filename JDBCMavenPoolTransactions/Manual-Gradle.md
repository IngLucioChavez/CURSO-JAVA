# Manual de Gradle (equivalente al pom.xml de este proyecto)

Proyecto de referencia: `JDBCMavenPoolTransactions` (JDBC + pool DBCP2 + transacciones, Java 21).
Este manual muestra cómo se escribiría **el mismo proyecto en Gradle** y qué equivale a qué respecto a Maven.

> Convención de notas del manual
> - `// NOTESE! ...` y debajo `//-- ...` = algo difícil de percibir a simple vista
> - `//-- ...` solo = explicación didáctica de un concepto
> - `//->` = lo que muestra o retorna
>
> A diferencia del `pom.xml` (XML no admite `--` dentro de un comentario), `build.gradle` usa `//` y `/* */`, así que tu convención se escribe **tal cual**.

---

## 1. Maven vs. Gradle de un vistazo

| Concepto | Maven | Gradle |
|---|---|---|
| Archivo de construcción | `pom.xml` (XML) | `build.gradle` (Groovy) o `build.gradle.kts` (Kotlin) |
| Nombre del proyecto | `<artifactId>` | `rootProject.name` en `settings.gradle` |
| Grupo y versión | `<groupId>`, `<version>` | `group`, `version` en `build.gradle` |
| Carpeta de salida | `target/` | `build/` |
| Estructura de código | `src/main/java`, `src/main/resources` | **Igual** |
| Ejecutor | `mvn` | `./gradlew` (wrapper) |
| Scope `compile` | `<scope>compile</scope>` (default) | `implementation` |
| Scope `runtime` | `<scope>runtime</scope>` | `runtimeOnly` |
| Scope `provided` | `<scope>provided</scope>` | `compileOnly` |
| Scope `test` | `<scope>test</scope>` | `testImplementation` |
| Ciclo de vida | `clean`, `compile`, `test`, `package` | Tareas: `clean`, `compileJava`, `test`, `build` |
| Ver dependencias | `mvn dependency:tree` | `./gradlew dependencies` |
| Ejecutar la app | plugin exec / IntelliJ | `./gradlew run` (plugin `application`) |

---

## 2. Archivos de un proyecto Gradle

```text
JDBCMavenPoolTransactions/
├─ settings.gradle            <- nombre del proyecto
├─ build.gradle               <- plugins, dependencias, configuración
├─ gradlew / gradlew.bat      <- wrapper: ejecuta Gradle sin instalarlo
├─ gradle/wrapper/
│  └─ gradle-wrapper.properties  <- versión de Gradle que usa el proyecto
├─ .gitignore                 <- agregar .gradle/ y build/
└─ src/main/{java,resources}  <- igual que en Maven
```

```text
//-- NOTESE! se usa ./gradlew y no gradle
//-- el wrapper descarga la versión exacta que pide el proyecto
//-- así todos compilan con la misma versión sin instalar nada
```

---

## 3. `settings.gradle`

```groovy
//-- equivale al <artifactId> del pom.xml
rootProject.name = 'JDBCMavenPoolTransactions'
```

---

## 4. `build.gradle` (Groovy DSL)

Dependencias tomadas de tu `pom.xml`: `postgresql 42.7.15`, `logback-classic 1.6.6`, `commons-dbcp2 2.14.0`.

```groovy
plugins {
    //-- 'java' agrega las tareas compileJava, test, jar y las carpetas src/main/java
    id 'java'
    //-- 'application' agrega la tarea run y permite indicar la clase main
    id 'application'
}

//-- coordenadas del proyecto: equivalen a groupId y version del pom.xml
group = 'org.lchavez.jdbcMaven'
version = '1.0-SNAPSHOT'

java {
    toolchain {
        // NOTESE! el curso es Java 8 pero este proyecto compila con 21
        //-- en Java 8 sería JavaLanguageVersion.of(8)
        //-- el toolchain descarga o localiza ese JDK, no depende del JAVA_HOME del equipo
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType(JavaCompile).configureEach {
    // NOTESE! sin esto se usa la codificación del sistema operativo
    //-- los acentos y la ñ pueden salir mal en otra computadora
    //-- equivale a project.build.sourceEncoding
    options.encoding = 'UTF-8'
}

repositories {
    //-- de dónde se descargan las dependencias (equivale al repositorio central de Maven)
    mavenCentral()
}

dependencies {
    //-- driver JDBC de PostgreSQL: traduce las llamadas JDBC al protocolo de PostgreSQL
    // NOTESE! runtimeOnly porque el código no importa clases de org.postgresql
    //-- solo se necesita al ejecutar, no al compilar
    runtimeOnly 'org.postgresql:postgresql:42.7.15'

    //-- logback-classic: implementación de logging, lee logback.xml de resources
    //-- trae transitivamente slf4j-api, la interfaz que usa el código (Logger, LoggerFactory)
    // NOTESE! el código depende de SLF4J y no de logback, así se puede cambiar de implementación
    implementation 'ch.qos.logback:logback-classic:1.6.6'

    //-- commons-dbcp2: pool de conexiones (BasicDataSource)
    //-- trae transitivamente commons-pool2, que administra el pool de objetos
    //-- en proyectos reales se suele usar HikariCP, es más rápido y es el default de Spring Boot
    implementation 'org.apache.commons:commons-dbcp2:2.14.0'
}

application {
    //-- clase con el método main, la usa ./gradlew run
    mainClass = 'org.lchavez.jdbcMaven.EjemploJDBC'
}
```

### Formato de una dependencia
```text
'org.apache.commons:commons-dbcp2:2.14.0'
   groupId          : artifactId   : version
```

---

## 5. Configuraciones de dependencias (el equivalente de `<scope>`)

| Configuración | ¿En compilación? | ¿En ejecución? | Cuándo usarla |
|---|---|---|---|
| `implementation` | Sí | Sí | La mayoría de las librerías que usa tu código |
| `runtimeOnly` | No | Sí | Drivers, como `postgresql` |
| `compileOnly` | Sí | No | APIs que ya provee el servidor, como `servlet-api` |
| `testImplementation` | Solo tests | Solo tests | JUnit, Mockito |
| `api` | Sí | Sí | Solo con el plugin `java-library`: expone la dependencia a quien use tu librería |

```text
// NOTESE! implementation NO expone la dependencia a los proyectos que dependan del tuyo
//-- api sí la expone
//-- por eso Gradle recompila menos cuando algo cambia
```

---

## 6. Comandos esenciales

| Comando | Qué hace |
|---|---|
| `./gradlew build` | Compila, ejecuta las pruebas y genera el `.jar` en `build/libs/` |
| `./gradlew clean` | Borra la carpeta `build/` |
| `./gradlew clean build` | Construcción desde cero |
| `./gradlew run` | Ejecuta la clase main definida en `application` |
| `./gradlew test` | Ejecuta las pruebas |
| `./gradlew dependencies` | Árbol de dependencias de todas las configuraciones |
| `./gradlew dependencies --configuration runtimeClasspath` | Árbol de lo que realmente hay al ejecutar |
| `./gradlew dependencyInsight --dependency slf4j-api` | Por qué está una dependencia y quién la trajo |
| `./gradlew build --refresh-dependencies` | Vuelve a descargar las dependencias |
| `./gradlew tasks` | Lista las tareas disponibles |

En Windows: `gradlew.bat` en lugar de `./gradlew`.

---

## 7. Diferencias que sorprenden viniendo de Maven

1. **`jar` no incluye las dependencias.** El `.jar` de `build/libs/` solo trae tu código. Para un *fat jar* se usa el plugin **Shadow** (`com.gradleup.shadow`); consulta su versión actual en plugins.gradle.org.
2. **El archivo de construcción es código.** `build.gradle` es un script Groovy: se pueden usar variables, `if` y funciones. Más flexible, pero más fácil de complicar que un `pom.xml`.
3. **Compila solo lo necesario.** Gradle es incremental y usa caché: la segunda ejecución suele ser mucho más rápida.
4. **Hay dos formatos.** `build.gradle` (Groovy) y `build.gradle.kts` (Kotlin DSL). Es el mismo concepto; el Kotlin da mejor autocompletado en IntelliJ.
5. **Comillas.** En Groovy valen simples y dobles. Con doble se pueden interpolar variables: `"org.postgresql:postgresql:$pgVersion"`.

---

## 8. Mismo `build.gradle.kts` en Kotlin DSL (referencia)

```kotlin
plugins {
    java
    application
}

group = "org.lchavez.jdbcMaven"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

repositories {
    mavenCentral()
}

dependencies {
    runtimeOnly("org.postgresql:postgresql:42.7.15")
    implementation("ch.qos.logback:logback-classic:1.6.6")
    implementation("org.apache.commons:commons-dbcp2:2.14.0")
}

application {
    mainClass = "org.lchavez.jdbcMaven.EjemploJDBC"
}
```

---

## 9. Versiones en un solo lugar (buena práctica)

Cuando crezca el proyecto, las versiones se centralizan en un *version catalog*: `gradle/libs.versions.toml`.

```toml
[versions]
postgresql = "42.7.15"
logback    = "1.6.6"
dbcp2      = "2.14.0"

[libraries]
postgresql = { module = "org.postgresql:postgresql", version.ref = "postgresql" }
logback    = { module = "ch.qos.logback:logback-classic", version.ref = "logback" }
dbcp2      = { module = "org.apache.commons:commons-dbcp2", version.ref = "dbcp2" }
```

```groovy
dependencies {
    runtimeOnly libs.postgresql
    implementation libs.logback
    implementation libs.dbcp2
}
```

---

## 10. Migrar este proyecto de Maven a Gradle

1. Instala Gradle, o usa el que trae IntelliJ.
2. En la carpeta del proyecto (donde está el `pom.xml`) ejecuta:
   ```text
   gradle init
   ```
   Detecta el `pom.xml` y ofrece convertirlo. Revisa el resultado: conviene dejar `runtimeOnly` en el driver y agregar el plugin `application`.
3. Agrega `.gradle/` y `build/` al `.gitignore`.
4. En IntelliJ: **View → Tool Windows → Gradle**. Tras cada cambio en `build.gradle`, pulsa **Load Gradle Changes** (el ícono del elefante con la flecha).
5. Prueba con `./gradlew run`.

---

## 11. Checklist para consultar después

- [ ] ¿Existe `settings.gradle` con `rootProject.name`?
- [ ] ¿Está `mavenCentral()` en `repositories`?
- [ ] ¿El driver JDBC va como `runtimeOnly`?
- [ ] ¿Se declaró `mainClass` en `application`?
- [ ] ¿`options.encoding` está en `UTF-8`?
- [ ] ¿`.gradle/` y `build/` están en el `.gitignore`?
- [ ] ¿Se usa `./gradlew` (wrapper) y no `gradle` instalado en el equipo?
