# Manual de comandos de Maven (nivel medio)

Los comandos se corren donde está el `pom.xml`. Si el proyecto trae wrapper, usa `./mvnw` en lugar de `mvn`.

## 1. Sintaxis

```bash
mvn [opciones] [fases] [plugin:goal]
```

- **Fase**: una etapa del ciclo de vida (`compile`, `package`)
- **Goal**: una tarea concreta de un plugin (`dependency:tree`)
- **Opción**: modifica la ejecución (`-X`, `-DskipTests`)

## 2. Ciclo de vida

```
validate → compile → test → package → verify → install → deploy
```

Pedir una fase ejecuta todas las anteriores. `clean` pertenece a otro ciclo.

| Comando | Qué hace |
|---|---|
| `mvn clean` | borra `target/` |
| `mvn validate` | valida que el proyecto esté bien definido |
| `mvn compile` | compila `src/main` |
| `mvn test-compile` | compila también `src/test` |
| `mvn test` | corre las pruebas unitarias |
| `mvn package` | genera el .jar o .war |
| `mvn verify` | corre verificaciones e integración, si están configuradas |
| `mvn install` | instala el artefacto en `~/.m2` |
| `mvn deploy` | lo publica en un repositorio remoto |

## 3. Combinaciones del día a día

| Quiero | Comando |
|---|---|
| Compilar desde cero | `mvn clean compile` |
| Probar desde cero | `mvn clean test` |
| Empaquetar desde cero | `mvn clean package` |
| Empaquetar sin correr pruebas | `mvn clean package -DskipTests` |
| Instalar en local desde cero | `mvn clean install` |

## 4. Crear un proyecto

```bash
mvn archetype:generate \
  -DgroupId=com.ejemplo \
  -DartifactId=mi-app \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DinteractiveMode=false
```

## 5. Ejecutar

| Quiero | Comando |
|---|---|
| Correr una clase con `main` | `mvn compile exec:java -Dexec.mainClass=com.ejemplo.App` |
| Pasarle argumentos | agrega `-Dexec.args="uno dos"` |
| Correr Spring Boot | `mvn spring-boot:run` |

## 6. Pruebas

| Quiero | Comando |
|---|---|
| Una clase | `mvn test -Dtest=UsuarioTest` |
| Un método | `mvn test -Dtest=UsuarioTest#debeGuardar` |
| Por patrón | `mvn test -Dtest='Usuario*'` |
| No correrlas | `-DskipTests` |
| Ni compilarlas ni correrlas | `-Dmaven.test.skip=true` |

## 7. Dependencias

| Quiero | Comando |
|---|---|
| Ver el árbol | `mvn dependency:tree` |
| Filtrar el árbol | `mvn dependency:tree -Dincludes=org.slf4j` |
| Detectar sin usar o sin declarar | `mvn dependency:analyze` |
| Descargarlas | `mvn dependency:resolve` |
| Copiarlas a `target/dependency` | `mvn dependency:copy-dependencies` |
| Forzar revisión de snapshots y descargas fallidas | `mvn clean compile -U` |
| Ver actualizaciones disponibles | `mvn versions:display-dependency-updates` |

## 8. Diagnóstico

| Quiero | Comando |
|---|---|
| Versión de Maven y del JDK que usa | `mvn -version` |
| Ver el pom final, con herencia | `mvn help:effective-pom` |
| Ver la configuración efectiva | `mvn help:effective-settings` |
| Ver perfiles activos | `mvn help:active-profiles` |
| Info de un plugin | `mvn help:describe -Dplugin=compiler` |
| Valor de una propiedad | `mvn help:evaluate -Dexpression=project.version -q -DforceStdout` |

## 9. Opciones útiles

| Opción | Efecto |
|---|---|
| `-q` | menos salida |
| `-e` | stack trace de los errores |
| `-X` | modo debug |
| `-o` | modo offline |
| `-U` | fuerza actualización de snapshots |
| `-P dev` | activa el perfil `dev` |
| `-D clave=valor` | define una propiedad |
| `-f ruta/pom.xml` | usa otro pom |
| `-T 1C` | build en paralelo, un hilo por núcleo |

## 10. Proyectos multimódulo

| Quiero | Comando |
|---|---|
| Construir un solo módulo | `mvn package -pl api` |
| Ese módulo y de los que depende | `mvn package -pl api -am` |
| Ese módulo y los que dependen de él | `mvn package -pl api -amd` |
| Retomar desde el que falló | `mvn package -rf :api` |

## 11. Errores comunes

| Error | Qué revisar |
|---|---|
| `mvn: command not found` | instalación de Maven y `PATH` |
| `No POM in this directory` / `there is no POM` | no estás en la carpeta del `pom.xml` |
| `release version X not supported` | JDK viejo; revisa `mvn -version` y `JAVA_HOME` |
| `package ... does not exist` | falta una dependencia |
| `Could not resolve dependencies` | internet, coordenadas o versión; prueba `-U` |
| `There are test failures` | revisa `target/surefire-reports/` |
