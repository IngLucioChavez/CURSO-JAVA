# Patrón Decorator (GoF – Estructural)

## 1. ¿Qué es?

**Decorator** añade responsabilidades a un objeto **de forma dinámica**, envolviéndolo en otro objeto que tiene **la misma interfaz**. Es una alternativa flexible a la herencia para extender comportamiento.

> Analogía: un café al que le añades leche, azúcar y crema. Cada complemento "envuelve" al anterior y suma algo, sin crear una clase por cada combinación (`CafeConLecheYAzucar`...).

## 2. Qué problema resuelve este ejercicio

Un servicio de notificaciones (`EmailSender`) necesita capacidades opcionales que se combinan de formas distintas:

- **Validar** destinatario y mensaje.
- **Firmar** el mensaje.
- **Registrar (log)** el envío, el éxito y el fallo.

Con herencia habría que crear una subclase por cada combinación (`ValidatedLoggedEmailSender`, `SignedLoggedEmailSender`...) y el número de clases crece de forma exponencial. Con Decorator, cada capacidad es **una clase pequeña** que se apila en el orden que se necesite.

## 3. Participantes

| Rol | Clase | Paquete | Responsabilidad |
|---|---|---|---|
| **Component** | `NotificationSender` | `core` | Interfaz común: `send(to, message)` |
| **ConcreteComponent** | `EmailSender` | `sender` | Objeto base "desnudo": imprime el correo |
| **Decorator** (abstracto) | `SenderDecorator` | `decorators` | Implementa `NotificationSender`, guarda el objeto envuelto y delega |
| **ConcreteDecorator** | `ValidationSender` | `decorators` | Valida entradas antes de delegar |
| **ConcreteDecorator** | `SignatureSender` | `decorators` | Modifica el mensaje añadiendo una firma |
| **ConcreteDecorator** | `LoggingSender` | `decorators` | Registra antes y después de delegar |
| **Cliente** | `EjemploDecorator` | raíz | Arma la pila de decoradores |

### Estructura de carpetas

```
structural/decorator/
├── core/
│   └── NotificationSender.java
├── sender/
│   └── EmailSender.java
├── decorators/
│   ├── SenderDecorator.java
│   ├── ValidationSender.java
│   ├── SignatureSender.java
│   └── LoggingSender.java
├── EjemploDecorator.java
└── README.md
```

Dependencias: `EjemploDecorator → decorators → core` y `sender → core`. `core` no depende de nadie.

## 4. Cómo opera

Un decorador **es un** `NotificationSender` y **tiene un** `NotificationSender`. Al construir la pila, cada objeto envuelve al anterior; al llamar a `send`, la llamada atraviesa las capas de afuera hacia adentro y vuelve de adentro hacia afuera.

```java
NotificationSender sender =
    new LoggingSender(                       // capa 3 (la más externa)
        new ValidationSender(                // capa 2
            new SignatureSender(             // capa 1
                new EmailSender(),           // objeto base
                "Lucho fran")));
sender.send("lucio", "hola");
```

```
cliente
  │ send("lucio","hola")
  ▼
LoggingSender        → imprime "[LOG] enviando a lucio"
  │ super.send(...)
  ▼
ValidationSender     → valida (si falla: lanza y NO sigue)
  │ super.send(...)
  ▼
SignatureSender      → cambia el mensaje: "hola\n----- Lucho fran -----"
  │ super.send(...)
  ▼
EmailSender          → imprime "[Email] to: lucio - message: ..."
  │ (regresa)
  ▲
LoggingSender        → imprime "[LOG] enviado OK"
```

Cada decorador puede actuar **antes** de delegar, **después**, **modificar los datos** o **cortar la cadena** lanzando una excepción.

### Fragmento clave

```java
public abstract class SenderDecorator implements NotificationSender {
    protected final NotificationSender delegate;           // el objeto envuelto

    protected SenderDecorator(NotificationSender delegate) {
        Objects.requireNonNull(delegate, "objeto delegate nulo");
        this.delegate = delegate;
    }

    @Override
    public void send(String to, String message) {
        delegate.send(to, message);                        // por defecto, solo delega
    }
}
```

## 5. Salida esperada

```
----------------- sec1
[Email] to: lucio - message: hola

----------------- sec2
[LOG] - enviando a [lucio]
[Email] to: lucio - message: hellow
----- Lucho fran -----
[LOG] - enviado OK

----------------- sec3
[LOG] - enviando a [lucio]
[LOG] - envío FAIL
mensaje vacío
...ValidationSender.send(ValidationSender.java:20)
...SenderDecorator.send(SenderDecorator.java:17)
...LoggingSender.send(LoggingSender.java:15)
...EjemploDecorator.main(EjemploDecorator.java:25)

----------------- sec4
[LOG] - enviando a [lucio]
[Email] to: lucio - message: hello
----- xXx -----
[LOG] - enviado OK
```

- **sec1:** sin decoradores.
- **sec2:** la pila completa en funcionamiento.
- **sec3:** el mensaje vacío corta la cadena en `ValidationSender`; `EmailSender` nunca se ejecuta. El *stack trace* muestra las capas apiladas.
- **sec4:** otro orden de la pila (`Validation( Signature( Logging( Email ) ) )`).

## 6. Detalles importantes

- **El orden de los decoradores importa.** Validar antes de firmar (como en sec2) valida el mensaje original; firmar antes de validar haría que un mensaje vacío ya no lo parezca, porque la firma lo llenaría.
- **El log en la capa externa** registra también los fallos de validación; puesto dentro, no los vería.
- **Un decorador no debe tragarse excepciones:** `LoggingSender` registra y vuelve a lanzar con `throw e`.
- **`super.send(...)` es la delegación.** Si un decorador la omite, el objeto real nunca recibe la llamada.
- **`protected` en el constructor** de la clase abstracta: solo sus subclases lo usan.
- **`super(delegate)` en la primera línea:** en Java 8 a 21, el `super(...)` debe ser la primera instrucción del constructor; valida los demás parámetros después de él. Desde Java 25 se permiten instrucciones antes del `super(...)`, siempre que no usen `this`.
- **Campos `final`:** el objeto envuelto y la firma no cambian después de construir el decorador.
- **Decorator no cambia la interfaz:** el cliente trata a un `LoggingSender` igual que a un `EmailSender`.

## 7. Ventajas

- **Open/Closed:** añades comportamiento sin modificar `EmailSender` ni los demás decoradores.
- **Sin explosión de subclases:** una clase por capacidad, no por combinación.
- **Combinación en tiempo de ejecución:** cada cliente arma la pila que necesita.
- **Responsabilidad única:** cada decorador hace una sola cosa (validar, firmar, registrar).
- **Reutilizable y fácil de probar** de forma aislada.

## 8. Desventajas

- **Muchos objetos pequeños:** una pila de cuatro capas son cuatro objetos y una cadena de llamadas.
- **Depuración más difícil:** el *stack trace* atraviesa todas las capas.
- **El orden importa** y no siempre es evidente; hay que documentarlo.
- **No se puede quitar** fácilmente un decorador del medio de la pila.
- **Interfaces grandes** obligan a cada decorador a delegar todos los métodos.
- **Identidad:** un decorador no es igual al objeto que envuelve (`instanceof` y `equals` se comportan distinto).

## 9. Diferencias con patrones parecidos

| Patrón | Diferencia |
|---|---|
| **Adapter** | **Cambia** la interfaz para hacerla compatible. Decorator mantiene la misma interfaz y añade comportamiento. |
| **Proxy** | Misma interfaz, pero **controla el acceso** (carga perezosa, seguridad, caché remota). Decorator añade funcionalidad. |
| **Composite** | Estructura en árbol para tratar uno y muchos por igual. Decorator envuelve **un** solo objeto. |
| **Strategy** | Cambia el algoritmo **desde dentro** y se elige uno. Decorator envuelve desde fuera y se **apilan** varios. |
| **Chain of Responsibility** | Cada eslabón decide si procesa o pasa la petición; puede detenerla. En Decorator, **todos** los envoltorios intervienen. |
| **Facade** | Simplifica un subsistema con una interfaz nueva. Decorator conserva la interfaz. |

## 10. Variaciones por versión de Java

| Versión | Qué cambia |
|---|---|
| **Java 8** | Lo del ejercicio. Si la interfaz tiene un solo método, un decorador puede ser una **lambda**: `NotificationSender logged = (to, msg) -> { System.out.println("[LOG]"); base.send(to, msg); };` |
| **Java 8+** | Métodos `default` en la interfaz: los decoradores solo sobrescriben lo que cambia. |
| **Java 16+** | `record` para decoradores simples (campo `final` y constructor canónico automáticos). |
| **Java 22 a 24** | Instrucciones antes de `super(...)` solo con `--enable-preview` (vista previa). |
| **Java 25+** | Instrucciones antes de `super(...)` permitidas sin preview (cuerpos de constructor flexibles, JEP 513). |

Ejemplo Java 8 con lambda (sin crear una clase):

```java
NotificationSender base = new EmailSender();
NotificationSender logged = (to, msg) -> {
    System.out.println("[LOG] enviando a " + to);
    base.send(to, msg);
};
```

## 11. Mejoras "Senior"

- **`RetrySender`:** un decorador que repita la llamada (con espera creciente) si el envío falla; es el caso real más común.
- **Decoradores como cadena configurable:** una fábrica o *builder* que arme la pila según la configuración, para que el cliente no repita `new`.
- **Log con más información:** incluir el mensaje (o un resumen), la duración y el motivo del fallo (`e.getMessage()`), siempre cuidando no registrar datos sensibles.
- **Métricas y trazas:** un decorador que mida tiempos y cuente envíos (Micrometer, OpenTelemetry).
- **Idempotencia:** un decorador que evite enviar dos veces la misma notificación (clave de idempotencia).
- **Evitar efectos de orden con documentación:** dejar en un solo sitio (fábrica) el orden correcto y comentarlo.
- **Interfaz con `default` o genéricos:** `Decorator<T>` reutilizable para otros componentes, no solo para notificaciones.
- **Seguridad:** no registrar contenido sensible (datos personales) en el log de ningún decorador.
- **Arquitectura hexagonal:** `NotificationSender` sería el **puerto de salida**; los decoradores, adaptadores transversales (observabilidad, resiliencia).

## 12. Complejidad

| Aspecto | Valor |
|---|---|
| Tiempo de `send` | O(k), donde k es el número de decoradores apilados (cada uno hace trabajo constante) |
| Espacio | O(k) objetos en la pila |

## 13. Dónde aparece en proyectos reales

- **`java.io`:** `new BufferedReader(new InputStreamReader(new FileInputStream("a.txt")))`; cada capa añade algo (decodificación, buffer).
- **`Collections.unmodifiableList(...)`** y **`Collections.synchronizedList(...)`** decoran una lista.
- **Filtros de peticiones web** (`javax.servlet.Filter`) e **interceptores**: cadenas de decoradores sobre una petición.
- **Resiliencia:** reintentos, *circuit breaker*, *timeout* y *caché* alrededor de un cliente HTTP o de un repositorio.
- **Seguridad y auditoría** alrededor de un servicio de aplicación.

## 14. Orden sugerido para documentar en el Word

`NotificationSender` → `EmailSender` → `SenderDecorator` → `ValidationSender` → `SignatureSender` → `LoggingSender` → `EjemploDecorator`.

Cada captura depende solo de las anteriores: primero el contrato, luego el objeto base, después el decorador abstracto, los concretos y al final el cliente que arma la pila.
