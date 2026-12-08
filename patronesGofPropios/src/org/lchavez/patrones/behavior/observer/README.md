# Patrón Observer (GoF, comportamiento)

Define una dependencia **uno a muchos**: cuando algo cambia, **todos los observadores registrados son avisados** y reaccionan, sin que quien avisa sepa quiénes son ni qué hacen.

---

## 1. ¿Qué problema resuelve?

Un objeto cambia y otros necesitan reaccionar. Sin el patrón hay dos caminos malos:

- **Llamar a cada interesado directamente:** el emisor queda acoplado a todos y hay que editarlo cada vez que aparece uno nuevo.
- **Consultar constantemente (*polling*):** desperdicia recursos y llega tarde.

---

## 2. Estructura del ejercicio

Un semáforo cambia de estado y un **coche** y un **peatón** reaccionan.

```
observer/
├── EjemploObserver.java     // Client
├── Observer.java            // Observer<T>
├── Subject.java             // Subject<T>
├── MessagePublisher.java    // ConcreteSubject (intermediario genérico)
├── Coche.java               // ConcreteObserver
├── Peaton.java              // ConcreteObserver
├── Semaforo.java            // Dato observado (lo que se envía en cada aviso)
└── EstatusSemaforo.java     // enum: ROJO, VERDE
```

| Rol GoF | Clase |
|---|---|
| Subject | `Subject<T>` |
| ConcreteSubject | `MessagePublisher<T>` |
| Observer | `Observer<T>` |
| ConcreteObserver | `Coche`, `Peaton` |
| Dato observado | `Semaforo` |
| Client | `EjemploObserver` |

**Vocabulario importante:** `Coche` y `Peaton` son los **observadores**; `MessagePublisher` es el **sujeto** (mantiene la lista y avisa); `Semaforo` es **lo que se observa**, el dato que viaja en el aviso.

---

## 3. Implementación

```java
public interface Observer<T> {
    void update(T obj);                         //-- el publicador llama a este método
}

public interface Subject<T> {
    void attach(Observer<T> o);                 //-- adjuntar
    void detach(Observer<T> o);                 //-- separar
    void notifyUpdate(T obj);                   //-- avisar a todos
}
```

```java
public class MessagePublisher<T> implements Subject<T> {

    private final List<Observer<T>> observers = new ArrayList<>();

    public void attach(Observer<T> o) {
        if (!observers.contains(o)) observers.add(o);     //-- sin duplicados
    }

    public void notifyUpdate(T obj) {
        RuntimeException falla = null;
        for (Observer<T> o : new ArrayList<>(observers)) {   //-- itera sobre una COPIA
            try { o.update(obj); }
            catch (RuntimeException e) {                     //-- un fallo no corta a los demás
                if (falla == null) falla = e; else falla.addSuppressed(e);
            }
        }
        if (falla != null) throw falla;
    }
}
```

Cliente:

```java
MessagePublisher<Semaforo> publicador = new MessagePublisher<>();
publicador.attach(new Coche());
publicador.attach(new Peaton());

Semaforo semaforo = new Semaforo(EstatusSemaforo.ROJO);
publicador.notifyUpdate(semaforo);                  //-- coche y peatón reaccionan

semaforo.setEstatus(EstatusSemaforo.VERDE);
publicador.notifyUpdate(semaforo);                  //-- y reaccionan otra vez
```

---

## 4. Decisiones de diseño del ejercicio

| Decisión | Razón |
|---|---|
| **`MessagePublisher<T>` genérico como intermediario** | Sirve para cualquier mensaje, no solo semáforos |
| **`notifyUpdate` manual** | El cliente decide cuándo avisar; es el estilo de un bus de eventos |
| **Modelo pull** | El observador recibe el `Semaforo` y consulta `getEstatus()` |
| **`enum` para el estatus** | Un `String` permitía errores de escritura silenciosos |
| **`==` con enums** | Es idiomático y seguro ante nulos |
| **Iterar sobre una copia** | Si un observador se desuscribe durante el aviso, no se rompe el recorrido |
| **`attach` sin duplicados** | Adjuntar dos veces notificaría dos veces |
| **Validación de nulos** | Falla pronto y con un mensaje claro |

### Modelos de notificación

| | Push | Pull (este ejercicio) |
|---|---|---|
| El aviso lleva | Los datos del cambio | El objeto o una referencia |
| El observador | Recibe lo que el sujeto decide enviar | Consulta lo que necesita |
| Acoplamiento | El sujeto decide qué datos mandar | El observador conoce al dato |

---

## 5. Manejo de fallos de los observadores

Si un observador lanza una excepción dentro del `for`, **los siguientes no se avisan** (lo comprobé con un observador que fallaba antes de `Coche`). Por eso cada uno se avisa dentro de su propio `try/catch`:

| Opción | Qué hace | Cuándo |
|---|---|---|
| **A. Continuar y relanzar al final** (este ejercicio) | Todos reciben el aviso; se relanza la primera excepción y las demás quedan como *suprimidas* | Todos deben enterarse y el cliente debe saber que hubo fallos |
| **B. Registrar y continuar** | Se anota el error y no se relanza | Observadores secundarios (logs, métricas) |
| **C. No capturar** | Un fallo corta el recorrido | Ejercicio mínimo, con la limitación documentada |

### ¿Qué es `addSuppressed`? (Java 7+)

Solo se puede lanzar **una** excepción al final, pero pudieron fallar varias. `addSuppressed` adjunta las demás a la principal **sin perderlas**:

```
java.lang.RuntimeException: falla A                ← principal (la primera)
	at ...MessagePublisher.notifyUpdate(...)
	Suppressed: java.lang.RuntimeException: falla C   ← adjunta, con su propio stack trace
```

Se leen con `e.getSuppressed()`. Es el mismo mecanismo que usa *try-with-resources* cuando falla `close()`.

---

## 6. Ventajas

| Ventaja | Por qué |
|---|---|
| **Desacopla** emisor y receptores | El publicador solo conoce `Observer<T>` |
| **Open/Closed** | Un observador nuevo = una clase nueva; no se toca el publicador |
| **Relación dinámica** | Se registran y retiran en tiempo de ejecución |
| **Un cambio llega a muchos** | Una sola notificación avisa a todos |
| **Reutilizable** | El publicador genérico sirve para cualquier tipo de mensaje |
| **Base de la programación orientada a eventos** | Interfaces, eventos de dominio, mensajería |

## 7. Desventajas

| Desventaja | Por qué |
|---|---|
| **Orden no garantizado** | Depende del orden de registro; el patrón no lo promete |
| **Un observador que falla** | Puede cortar el aviso a los demás si no se captura |
| **Fugas de memoria** | Si no se hace `detach`, el publicador retiene al observador |
| **Difícil de depurar** | El flujo "salta" entre objetos sin una llamada visible |
| **Cascadas y ciclos** | Un observador que modifica al sujeto puede provocar avisos en cadena |
| **Notificación manual** | Si el cliente olvida `notifyUpdate`, el estado cambia sin avisar |
| **No es segura entre hilos** | `ArrayList` requiere sincronización (o `CopyOnWriteArrayList`) |
| **Complejidad** | `attach` con `contains` es O(n) y cada aviso copia la lista, O(n) |

---

## 7.1 Complejidad y concurrencia

| Operación | Costo | Alternativa |
|---|---|---|
| `attach` (con `contains`) | O(n) | `LinkedHashSet`: O(1) y conserva el orden |
| `detach` | O(n) | `LinkedHashSet`: O(1) |
| `notifyUpdate` (con copia) | O(n) tiempo y O(n) memoria por aviso | `CopyOnWriteArrayList`, que ya itera sobre una copia |

Con pocos observadores no importa. `CopyOnWriteArrayList` además es segura entre hilos y resuelve a la vez la copia y la concurrencia, a costa de copiar en cada alta o baja.

---

## 8. Cuándo usarlo

| Usar | No usar |
|---|---|
| Un cambio debe provocar reacciones en objetos que no conoces de antemano | Solo hay un interesado fijo |
| Interfaces gráficas, eventos de dominio, notificaciones | La notificación debe ser transaccional y estrictamente ordenada |
| Varios módulos reaccionan al mismo evento | Una llamada directa es suficiente |

---

## 9. Observer vs otros patrones

| Patrón | Diferencia |
|---|---|
| **Pub/Sub** | Observer con un **intermediario** (broker o bus) entre quien publica y quien recibe; totalmente independientes |
| **Mediator** | Centraliza la comunicación en un mediador; Observer la distribuye entre sujeto y suscriptores |
| **Command** | Un evento puede convertirse en comando para ejecutarlo o encolarlo |
| **Strategy** | Cambia un algoritmo; Observer reacciona a un cambio de estado |

---

## 10. Versiones de Java

| Característica | Java 8 | Java 9+ |
|---|---|---|
| Observer propio (este ejercicio) | Sí | Sí |
| Lambda en `Observer` (un solo método) | Sí | Sí |
| `java.util.Observable` / `java.util.Observer` | Existen | **Obsoletos desde Java 9** |
| `java.beans.PropertyChangeListener` | Sí | Sí |
| `java.util.concurrent.Flow` (Publisher / Subscriber) | No existe | 9+ |
| `addSuppressed` | Sí (Java 7+) | Sí |
| `var` en bucles | No existe | 10+ |

### ¿Por qué `java.util.Observable` está obsoleto?

- Es una **clase**, no una interfaz: no puedes extenderla si ya heredas de otra.
- `setChanged()` es `protected`, lo que obliga a heredar.
- Eventos poco tipados (`Object`), sin genéricos.
- Sin garantías de seguridad entre hilos.
- No separa claramente lo que cambió.

### Alternativas modernas

- `PropertyChangeSupport` para cambios de propiedades.
- `Flow` (Java 9+) y librerías reactivas (RxJava, Reactor).
- Spring: `ApplicationEventPublisher` y `@EventListener`.

---

## 11. En proyectos reales

- **Interfaces gráficas:** eventos de clic y de cambio de valor.
- **Eventos de dominio:** `PedidoCreado`, `PagoAprobado`.
- **Caché:** invalidación al cambiar los datos.
- **Mensajería:** Kafka y RabbitMQ aplican la misma idea a gran escala.

---

## 12. Mejoras tipo "Senior" (opcionales)

1. **`switch` explícito** en `Coche` y `Peaton` en lugar de `if/else`, para que un estado nuevo (`AMARILLO`) no caiga por defecto en "verde".
2. **`CopyOnWriteArrayList`** si habrá varios hilos.
3. **Que `Semaforo` notifique en `setEstatus`**, para que el estado no cambie sin avisar.
4. **Eventos tipados** (`SemaforoCambiado(estado, instante)`) en lugar de enviar el objeto completo.
5. **Desuscripción automática** con referencias débiles (`WeakReference`) para evitar fugas.
6. **Notificación asíncrona** con un `ExecutorService`.
7. **Logger** en lugar de `System.out` y un registro de los fallos de los observadores.

---

## 13. Salida esperada

```
semáforo rojo para coche -> COCHE NO puede pasar
semáforo verde para peatón -> PEATÓN SI puede pasar
(pausa de 2 segundos)
semáforo verde para coche -> COCHE SI puede pasar
semáforo rojo para peatón -> PEATÓN NO puede pasar
```
