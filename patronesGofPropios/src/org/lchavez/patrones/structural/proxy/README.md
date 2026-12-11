# Patrón Proxy (GoF – Estructural)

## 1. ¿Qué es?

**Proxy** es un objeto que **representa a otro** y tiene **la misma interfaz**. El cliente cree que habla con el objeto real, pero el proxy **controla el acceso**: decide cuándo y cómo se llega al objeto real, y puede hacer algo antes o después.

> Analogía: una tarjeta de crédito. Representa a tu cuenta bancaria y se usa igual que el efectivo, pero controla el acceso: valida el límite, registra el movimiento y autoriza o rechaza el pago.

## 2. Tipos de proxy más comunes

| Tipo | Qué hace | En este ejercicio |
|---|---|---|
| **Virtual (carga perezosa)** | Crea el objeto costoso solo cuando se necesita por primera vez | `LazyReportProxy` |
| **De protección** | Comprueba permisos antes de dejar pasar la llamada | `SecureReportProxy` |
| **Remoto** | Representa a un objeto que vive en otro servidor (RMI, clientes de APIs) | — |
| **De caché** | Guarda resultados para no repetir una operación costosa | — |
| **De registro / auditoría** | Anota cada acceso | — |

## 3. Qué problema resuelve este ejercicio

Un **servicio de reportes** (`RealReportService`) tiene dos problemas:

1. **Es costoso de crear:** su constructor conecta a una base de datos.
2. **No todos pueden pedir todos los reportes:** algunos (`NOMINAS`, `FACTURAS`) solo son para administradores.

Meter esas reglas dentro del servicio real lo mezclaría con el trabajo de generar reportes. Con proxies, cada responsabilidad queda separada y el servicio real no cambia.

## 4. Participantes

| Rol | Clase | Paquete | Responsabilidad |
|---|---|---|---|
| **Subject** | `ReportService` | `core` | Interfaz común: `generate(reportId)` |
| **RealSubject** | `RealReportService` | `service` | Genera el reporte (costoso de crear) |
| **Proxy virtual** | `LazyReportProxy` | `proxies` | Crea el servicio real solo en la primera llamada |
| **Proxy de protección** | `SecureReportProxy` | `proxies` | Bloquea los reportes restringidos a quien no es `ADMIN` |
| **Datos de apoyo** | `Role`, `User` | `core` | Rol y usuario (inmutables) |
| **Cliente** | `EjemploProxy` | raíz | Arma la cadena de proxies y la usa |

### Estructura de carpetas

```
structural/proxy/
├── core/
│   ├── ReportService.java        (Subject)
│   ├── Role.java
│   └── User.java
├── service/
│   └── RealReportService.java    (RealSubject)
├── proxies/
│   ├── LazyReportProxy.java      (Proxy virtual)
│   └── SecureReportProxy.java    (Proxy de protección)
├── EjemploProxy.java
└── README.md
```

Dependencias: `proxies → core`, `service → core`, `EjemploProxy → todos`. `core` no depende de nadie.

## 5. Cómo opera

Los proxies se **encadenan**, porque cada uno es un `ReportService` y guarda otro `ReportService`:

```java
ReportService lazy    = new LazyReportProxy(RealReportService::new);   // aún no crea nada
ReportService service = new SecureReportProxy(lazy, usuario);          // Secure( Lazy( Real ) )
service.generate("FACTURAS");
```

```
cliente
  │ service.generate("FACTURAS")
  ▼
SecureReportProxy     → ¿es restringido y el usuario no es ADMIN?
  │                         sí → lanza SecurityException (el real NUNCA se crea)
  │                         no ↓
  ▼
LazyReportProxy       → ¿ya existe el real?
  │                         no → lo crea (aparece "conectado a la base de datos...")
  │                         sí → lo reutiliza
  ▼
RealReportService     → genera el reporte
```

**Paso a paso:**

1. El cliente llama a `generate` sobre un `ReportService`; no sabe qué cadena hay detrás.
2. `SecureReportProxy` valida `reportId` (no nulo ni vacío) y comprueba el permiso.
3. Si no hay permiso, lanza `SecurityException`. El servicio real **ni siquiera se crea**: no se paga la conexión.
4. Si hay permiso, delega en `LazyReportProxy`.
5. `LazyReportProxy` crea el servicio real **solo si todavía no existe** (con `synchronized`, para que dos hilos no creen dos).
6. `RealReportService` genera el reporte.

## 6. Salida esperada

```
tipo de usuario no permitido
---------------------------
conectado a la base de datos... [operación costosa]
generando reporte [FACTURAS]
reporte <FACTURAS>
---------------------------
generando reporte [FACTURAS]
reporte <FACTURAS>
```

- **Primer bloque (`VIEWER` pide `FACTURAS`):** se deniega y **no hay conexión**; el real no llegó a crearse.
- **Segundo bloque (`ADMIN` pide `FACTURAS`):** pasa la protección; el proxy virtual crea el real (aparece la conexión) y se genera el reporte.
- **Tercer bloque (otro `ADMIN` pide `FACTURAS`):** **ya no aparece `conectado a la base de datos...`**. El proxy virtual compartido reutiliza el servicio real que se creó en el bloque anterior, así que la conexión costosa se paga **una sola vez**. Solo se imprime `generando reporte`.

> Este tercer bloque es el que demuestra el valor del proxy virtual: aunque haya un `SecureReportProxy` nuevo por cada usuario, todos comparten el mismo `LazyReportProxy`, y por tanto el mismo servicio real.

## 7. Detalles importantes

- **El proxy controla el acceso y el ciclo de vida**; no añade comportamiento nuevo al resultado. Esa es la diferencia con Decorator.
- **`RealReportService` no contiene permisos ni carga perezosa:** esas reglas viven en los proxies.
- **Un solo proxy virtual compartido** entre dos usuarios: el real se crea una vez, no una por usuario.
- **`synchronized` en `LazyReportProxy`:** sin él, dos hilos podrían ejecutar a la vez `service == null` y crear dos servicios reales.
- **Validación del `Supplier`:** si devuelve `null`, el proxy lanza una excepción clara en vez de fallar después con un `NullPointerException`.
- **Orden de la cadena:** `Secure( Lazy( Real ) )`. Si se invirtiera (`Lazy( Secure( Real ) )`), el real se crearía antes de comprobar el permiso y se pagaría la conexión aunque el acceso se deniegue.
- **`Thread.currentThread().interrupt()`** en el `catch` de `InterruptedException`: restablece la bandera para no perder la señal de interrupción.
- **Datos inmutables:** `User` es `final` y sus campos son `final`, así que el proxy confía en que su rol no cambia.
- **Mensajes de error:** un buen mensaje de seguridad dice quién y qué (`"ana no tiene permiso para FACTURAS"`), sin revelar detalles internos.

## 8. Ventajas

- **Controlas el acceso** sin cambiar el objeto real ni el cliente (Open/Closed).
- **Retrasas la creación** de objetos costosos hasta que hacen falta.
- **Separas responsabilidades:** el objeto real solo hace su trabajo.
- **Añades seguridad, caché o registro** de forma transparente.
- **El cliente no necesita saber** que usa un proxy.

## 9. Desventajas

- **Más clases e indirección.**
- **La respuesta puede retrasarse** (por la carga o por la comprobación).
- **Un proxy con estado** (como la caché o el real creado) exige cuidar la **concurrencia**.
- **Las cadenas de proxies** son más difíciles de depurar, igual que las de decoradores.
- Si el proxy replica la interfaz completa, cada método nuevo exige actualizarlo.

## 10. Diferencias con patrones parecidos

| Patrón | Diferencia |
|---|---|
| **Decorator** | Misma interfaz, pero **añade** funcionalidad y se apila. Proxy **controla el acceso** y suele administrar el ciclo de vida del real. |
| **Adapter** | **Cambia** la interfaz. Proxy la conserva. |
| **Facade** | Simplifica varias clases con una interfaz nueva. Proxy representa a **un** objeto con su misma interfaz. |
| **Command** | Convierte la llamada en un objeto que se puede guardar y deshacer. Proxy solo la intercepta. |
| **Singleton** | Garantiza una única instancia. El proxy virtual crea el real una vez, pero no impide otras instancias. |

La diferencia con Decorator es sutil: ambos conservan la interfaz. La clave está en la **intención**: Decorator añade capacidades; Proxy controla si, cuándo y cómo se llega al objeto real.

## 11. Variaciones por versión de Java

| Versión | Qué cambia |
|---|---|
| **Java 8** | Lo del ejercicio: `Supplier`, referencia a constructor (`RealReportService::new`), `String.format(Locale.ROOT, ...)`. |
| **Java 8+** | **`java.lang.reflect.Proxy`** crea proxies dinámicos para cualquier interfaz con un `InvocationHandler`. Es la base de Spring y Hibernate. |
| **Java 9+** | `Set.of(...)` (inmutable, no admite `null`, ni siquiera en `contains`). |
| **Java 15+** | `"...".formatted(x)`. |
| **Java 16+** | `record User(String name, Role role) {}` sustituye a la clase `User`. |

Ejemplo Java 8 con proxy dinámico (sin escribir una clase por proxy):

```java
ReportService real = new RealReportService();
ReportService proxy = (ReportService) java.lang.reflect.Proxy.newProxyInstance(
        ReportService.class.getClassLoader(),
        new Class<?>[]{ ReportService.class },
        (obj, method, args) -> {
            System.out.println("[LOG] llamando a " + method.getName());
            return method.invoke(real, args);
        });
proxy.generate("VENTAS");
```

## 12. Mejoras "Senior"

- **Proxy de caché** (`Map<String,String>` o Caffeine) para no regenerar el mismo reporte; con política de expiración.
- **Proxy de registro / auditoría**: quién pidió qué y cuándo (cuidando no guardar datos sensibles).
- **Permisos por configuración o base de datos**, no un `Set` fijo en el código.
- **`enum ReportType`** en lugar de `String` para los identificadores de reporte: evita errores de escritura.
- **Doble comprobación (*double-checked locking*)** con `volatile` en el proxy virtual si el rendimiento del `synchronized` importa.
- **Proxies dinámicos o AOP** (Spring `@PreAuthorize`, `@Transactional`, `@Cacheable`) en lugar de clases manuales cuando hay muchas interfaces.
- **Excepciones propias** (`AccessDeniedException`) en lugar de `SecurityException` genérica.
- **Arquitectura hexagonal:** `ReportService` sería el **puerto**; los proxies, adaptadores transversales de seguridad y rendimiento.

## 13. Complejidad

| Operación | Tiempo | Espacio |
|---|---|---|
| `generate` (proxy de protección) | O(1) (consulta en un `HashSet`) | O(r) para los r reportes restringidos |
| `generate` (proxy virtual) | O(1) más el coste de crear el real la primera vez | O(1) |

## 14. Dónde aparece en proyectos reales

- **Spring / Hibernate:** `@Transactional`, `@Cacheable`, `@Async`, carga perezosa de entidades (`LAZY`).
- **Clientes remotos** (Feign, Retrofit, RMI): representan un servicio remoto como un objeto local.
- **`Collections.unmodifiableList(...)`**: bloquea modificaciones.
- **Seguridad y control de acceso** delante de servicios de aplicación.
- **Proxies inversos y *API gateways***, a nivel de red, con la misma idea.

## 15. Orden sugerido para documentar en el Word

`ReportService` → `Role` → `User` → `RealReportService` → `LazyReportProxy` → `SecureReportProxy` → `EjemploProxy`.

Cada captura depende solo de las anteriores: el contrato, los datos, el objeto real, los proxies y al final el cliente que arma la cadena.
