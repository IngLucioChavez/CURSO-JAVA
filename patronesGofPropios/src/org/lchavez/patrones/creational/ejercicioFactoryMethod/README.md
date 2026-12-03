# Ejercicio Factory Method: sistema de notificaciones multicanal

Sección 32 del curso (Patrones de diseño). Java 8.
Objetivo: aplicar **Factory Method** correctamente y diferenciarlo de **Simple Factory**
(un idioma de programación, no un patrón GoF). Además: inicializar un `Map` estático.

**Estado:** concluido (2026-12-03). Compila con `--release 8`. Queda un refactor opcional (ver al final).

## Estructura (package-by-feature)

```
ejercicioFactoryMethod/
├── EjercicioFactoryMethod.java   main + registro (Simple Factory) + pruebas
├── core/                         NotificationService, NotificationChannel, Message
├── email/ sms/ push/ whatsapp/   XChannelCreator (public) + XChannel (package-private)
├── exceptions/                   NotificationFail, CanalNoIdentificadoException, ParametrosInvalidosException
├── tasks/                        TareaEnviarMensaje (Runnable de la prueba de concurrencia)
└── utilities/                    Utilities (convertirMapAString, enmascarar)
```

Los canales son package-private: solo su creador (mismo paquete) puede instanciarlos.

## Roles GoF

| Rol | Clase                                                                                      |
|---|--------------------------------------------------------------------------------------------|
| Product | `NotificationChannel`                                                                      |
| ConcreteProduct | `EmailChannel`, `SmsChannel`, `PushChannel`, `WhatsappChannel`                             |
| Creator | `NotificationService` (abstracta)                                                          |
| Factory Method | `protected abstract NotificationChannel createChannel()`                                   |
| ConcreteCreator | `EmailChannelCreator`, `SmsChannelCreator`, `PushChannelCreator`, `WhatsappChannelCreator` |
| Hook | `maximoDeIntentos()` (Push lo sobrescribe a 5) y `esperaMs(int intento)` (Push: backoff exponencial) |

`notificar()` es `public final`: es el método plantilla (valida, crea el canal, reintenta, registra tiempos).
Ninguna subclase puede alterar ese flujo.

## Simple Factory vs Factory Method

- **Simple Factory:** un método recibe un parámetro y decide qué crear. El `Map<String, Registro>` del main
  es esto: elige por texto.
- **Factory Method:** se elige una subclase (el creador) y ella decide qué crear.
  Además comparte la lógica común (validar, reintentar, registrar) y deja que cada canal decida su
  configuración y su máximo de intentos.
- **Open/Closed:** agregar un canal (whatsapp) no toca `core/` ni los demás paquetes.
  El costo del mapa es una línea de registro en el main.

## Registro estático en el main

- `private static final Map<String, Registro> REGISTROS` se llena en un bloque `static { }`
  (se ejecuta una vez al cargar la clase, antes de `main`).
- `Collections.unmodifiableMap`: cualquier `put/remove` posterior lanza `UnsupportedOperationException`.
- `final` protege la referencia, no el contenido.
- Se valida primero con `faltanConfiguraciones(llaves, cfg)` y después se construye el creador;
  al revés, `cfg.get("X").toString()` lanzaría `NullPointerException`.
- `Function<Map, NotificationService>` en lugar de `Supplier`: la configuración llega como parámetro, no capturada.

## Decisiones de diseño

- **Idempotencia:** `Set<Integer> entregados = ConcurrentHashMap.newKeySet()`.
  `add(id)` devuelve `false` si el id ya estaba; comprobar y guardar es **un solo paso atómico**.
  Si el envío falla, el `finally` libera el id para poder reintentar.
  Solo funciona con la misma instancia del servicio; en producción el registro es compartido y con
  expiración (Redis, o una base de datos con `UNIQUE` sobre el id).
  Límite: no evita un duplicado por timeout *después* de enviar; eso requiere que el proveedor reciba
  `message.getId()` como clave de idempotencia.
- **Concurrencia:** el único estado mutable del servicio es `entregados` (Set concurrente); el canal se crea
  por llamada. `Message.nextId` es un `AtomicInteger` (`getAndIncrement` atómico).
- **Complejidad:** tiempo O(k) intentos (k = `maximoDeIntentos()`), peor caso k × latencia del canal;
  más la suma de las esperas del backoff; espacio O(1) por llamada, O(n) el Set de ids.
- **Backoff:** hook `esperaMs(int intento)` con valor por defecto 0 (no frena nada). Push lo sobrescribe con
  `500L << (intento - 1)` (0,5 s, 1 s, 2 s, 4 s: `<< 1` duplica el valor). El `Thread.sleep` está en el Creator,
  no en los creadores concretos; no se espera después del último intento; si interrumpen el hilo, se restaura
  la bandera y se deja de reintentar. Sin espera entre reintentos se satura al proveedor.
- **Llaves de configuración:** `LLAVES` es `List<String>` inmutable (`Collections.unmodifiableList(Arrays.asList(...))`).
  Un array `public static final` es mutable (`LLAVES[0] = "otro"` compila y cambia todo el programa): `final`
  protege la referencia, no el contenido. En Java 9+ basta `List.of(...)`.
- **serialVersionUID:** toda excepción es serializable (`Throwable` lo implementa). El número es la versión
  de la clase al convertir el objeto en bytes; sin declararlo, Java lo calcula y cualquier cambio en la clase lo modifica.
  Se declara `private static final long serialVersionUID = 1L;` (sin `@Serial`, que es Java 14+).
- **Excepciones:** `NotificationFail` es comprobada (fallo esperable, el llamador puede reintentar).
  `ParametrosInvalidosException` es no comprobada (configuración inválida = error del programador).
  Comprobada o no solo cambia si el compilador obliga a manejarla; ambas se lanzan en ejecución.
  El último error se conserva como causa (`ultimoError`).
- **Secretos:** nunca se registran. `API_KEY` y `TOKEN` se imprimen enmascarados (`****45`).
  En producción: variables de entorno inyectadas por CI en el contenedor.
- **Interrupciones:** al capturar `InterruptedException` se restaura la bandera
  (`Thread.currentThread().interrupt()`).

## Prueba de concurrencia

```java
CountDownLatch salida = new CountDownLatch(1);
ExecutorService pool = Executors.newFixedThreadPool(2);
try {
    pool.execute(new TareaEnviarMensaje(servicio, m, salida));
    pool.execute(new TareaEnviarMensaje(servicio, m, salida));
    salida.countDown();   // abre la barrera: ambos llaman a notificar casi a la vez
} finally {
    pool.shutdown();      // sin shutdown() el programa no termina
}
```

- `CountDownLatch(n)`: `n` es cuántos `countDown()` hacen falta para abrir la barrera.
  Con `(2)` y un solo `countDown()` los hilos esperan para siempre.
- En la tarea es `salida.await()`, no `wait()` (ese es de `Object` y lanza `IllegalMonitorStateException`).
- `execute` y no `submit`: una excepción inesperada se ve en consola; con `submit` quedaría oculta en el `Future`.
- Resultado esperado: un solo envío y el otro hilo imprime `mensaje [n] ya procesado, se ignora`.

## Versiones de Java

| Versión | Qué cambiaría |
|---|---|
| 9+ | `Map.of` / `Map.ofEntries` (`Map.of` hasta 10 pares, sin nulos) en lugar del bloque `static` |
| 11+ | `String.isBlank()` en las validaciones |
| 14+ | `switch` con flecha (no se usa aquí: está prohibido elegir con switch); `@Serial` para marcar `serialVersionUID` |
| 16+ | `record Message(int id, String destinatario, String texto)` |
| 17+ | `sealed`: no conviene en `NotificationChannel` (obligaría a editar `permits`, rompe la O, y los permitidos tendrían que estar en el mismo paquete) |
| 21 | etiquetas `case` calificadas de enum |

## Errores que me enseñaron algo

- `switch` sin `break` (fall-through) hacía fallar canales con configuración válida.
- `()-> CardPayment::new` compila pero no hace nada útil; era `CardPayment::new`.
- `List.of` no existe en `--release 8`.
- `static int` con `++` no es seguro entre hilos: ids duplicados; se usa `AtomicInteger`.
- `super(message)` en el constructor con causa descartaba el error original.
- Reservar el id *antes* de validar `maximoDeIntentos()` lo dejaba bloqueado para siempre.
- `intento++` dentro del `println` **y** al final del bloque: cada fallo sumaba 2 y `deliver()` se llamaba
  menos veces que `maximoDeIntentos()` (con 3, solo 2).
- `@Serial` no existe en `--release 8` (aparece en Java 14); el IDE con un JDK nuevo no avisa.
- `LLAVES` como array público: mutable aunque sea `final`.
- `wait()` en lugar de `await()` compila (ambos lanzan `InterruptedException`) pero falla en ejecución.

## Convención de notas

`//` o `//-` funcionalidad · `// NOTESE!` + `//--` lo difícil de ver · `//--` concepto didáctico ·
`//->` lo que devuelve o imprime una línea · `/* */` explicaciones largas.

## Mejoras aplicadas

`LLAVES` como lista inmutable · `nextId` `final` · imports explícitos · `serialVersionUID` en las excepciones ·
`Pushchannel` renombrado a `PushChannel` · backoff con el hook `esperaMs`.

## Pendiente (opcional)

Extraer el `deliver` repetido de Email, SMS y WhatsApp a `core/` (Template Method en el producto):
1. Clase `public abstract SimulatedChannel implements NotificationChannel` con `deliver` `final`
   (sortear número, dormir o fallar, imprimir configuración enmascarada y mensaje).
2. Hooks: `tipo()`, `configuraciones()`, `debeFallar(int)` y `debeTardar(int)`; Push solo cambia `debeFallar` (1 a 9).
3. Los canales siguen package-private y con constructor package-private: solo su creador los instancia.
4. Comprobar con varias corridas: Email/SMS/WhatsApp fallan con 2, 4 y 6 y duermen con 1, 3 y 5; Push envía solo con 10.
