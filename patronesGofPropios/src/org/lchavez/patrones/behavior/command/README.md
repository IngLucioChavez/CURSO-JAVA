# Patrón Command (GoF, comportamiento)

Convierte una **petición (una acción) en un objeto**. Así se puede guardar, pasar como parámetro, encolar, registrar, **deshacer y rehacer**, sin que quien la pide conozca a quien la ejecuta.

---

## 1. ¿Qué problema resuelve?

Quien **pide** una acción (botón, menú, API, controlador) queda acoplado a quien la **ejecuta** (la lógica de negocio). Sin el patrón, el invocador acumula `if/else` por cada acción y no hay forma de deshacerla ni de guardarla.

```java
// Sin Command: el invocador conoce al receptor y a cada acción
if (accion.equals("ACTIVAR"))   tarjeta.activate();
else if (accion.equals("DESACTIVAR")) tarjeta.deactivate();
```

Con Command, el invocador solo llama a `command.execute()`.

---

## 2. Estructura del ejercicio

```
command/
├── EjemploCommand.java                  // Client
├── CreditCardInvoker.java               // Invoker (historial + deshacer/rehacer)
├── core/
│   ├── Command.java                     // Command: execute() / undo()
│   └── CreditCard.java                  // Receiver (guarda el estado active)
├── commands/
│   ├── CreditCardActivateCommand.java   // ConcreteCommand
│   ├── CreditCardDeactivateCommand.java // ConcreteCommand
│   └── MacroCommand.java                // Composite de comandos
└── exceptions/
    └── EstatusTarjetaException.java     // Estado inválido (comprobada)
```

| Rol GoF | Clase |
|---|---|
| Command | `Command` |
| ConcreteCommand | `CreditCardActivateCommand`, `CreditCardDeactivateCommand` |
| Receiver | `CreditCard` |
| Invoker | `CreditCardInvoker` |
| Client | `EjemploCommand` |
| Composite de comandos | `MacroCommand` |

Dependencias: todo apunta a `core/`. `core/` no conoce a los comandos concretos.

---

## 3. Implementación

**Command:** dos operaciones.

```java
public interface Command {
    void execute() throws EstatusTarjetaException;   //-- ejecutar
    void undo();                                     //-- restaurar el estado
}
```

**ConcreteCommand:** une el receptor con una acción, valida la precondición y sabe revertirla.

```java
public class CreditCardActivateCommand implements Command {
    private final CreditCard creditCard;

    public void execute() throws EstatusTarjetaException {
        if (creditCard.isActive())
            throw new EstatusTarjetaException("tarjeta actualmente activa");
        creditCard.sendPinNumberToCustomer();
        creditCard.activate();
        creditCard.sendSmsToCustomerActivate();      //-- varios pasos del receptor en un solo comando
    }

    public void undo() { creditCard.deactivate(); }  //-- solo revierte el ESTADO
}
```

**Invoker:** ejecuta, guarda en el historial y permite deshacer y rehacer.

```java
invoker.setCommand(new CreditCardActivateCommand(tarjeta));
invoker.run();     //-- ejecuta y guarda en historial
invoker.undo();    //-- deshace el último y lo pasa a rehacer
invoker.redo();    //-- vuelve a ejecutarlo y lo pasa a historial
```

---

## 4. Historial: deshacer y rehacer

Dos pilas (`Deque` usado con `push/pop`):

| Operación | `historial` | `rehacer` |
|---|---|---|
| `run(c)` | agrega `c` | **se vacía** |
| `undo()` | quita el último | lo agrega |
| `redo()` | lo agrega | quita el último |

Ejemplo (el tope es el primero de la lista):

| Acción | historial | rehacer |
|---|---|---|
| `run(A)` | [A] | [] |
| `run(B)` | [B, A] | [] |
| `undo()` | [A] | [B] |
| `redo()` | [B, A] | [] |
| `undo()` y luego `run(C)` | [C, A] | **[]** |

`run()` vacía `rehacer` porque `B` se ejecutó sobre un estado que dejó de existir al ejecutar `C` (nueva línea de tiempo). El `historial` no se borra solo; en una aplicación real conviene limitar su tamaño.

---

## 5. Efectos externos: lo que `undo()` no puede deshacer

| Acción | `execute()` | `undo()` |
|---|---|---|
| Activar | PIN + activa + SMS | Solo desactiva (no "des-envía" PIN ni SMS) |
| Desactivar | Desactiva + SMS | Solo reactiva (no envía nada) |

- `undo()` revierte el **estado**, no repite notificaciones.
- `redo()` vuelve a llamar a `execute()`, así que **repite** PIN y SMS.
- Un efecto real que se debe corregir (un SMS enviado) necesita un **comando compensatorio**, no un `undo()`.

---

## 6. Macro (Composite de comandos)

`MacroCommand` agrupa varios comandos y se trata como uno solo:

```java
new MacroCommand(Arrays.asList(activar, desactivar));
```

- `execute()` los ejecuta en orden.
- `undo()` los deshace en **orden inverso** (primero se deshace lo último que se hizo).
- Pasa por el invocador: `run`, `undo` y `redo` lo manejan como un único comando.
- Limitación: si un comando falla a mitad, los anteriores ya se ejecutaron. Para que fuera atómico, `execute()` tendría que deshacer lo ya hecho antes de relanzar.

---

## 7. Decisión de diseño: excepción comprobada

`EstatusTarjetaException extends Exception` (comprobada):

| A favor | En contra |
|---|---|
| Es un error de **negocio** que el llamador puede esperar y manejar | `Command.execute()`, `MacroCommand`, `run()` y `redo()` deben declarar `throws` |
| El compilador obliga a tratarlo | Todo implementador futuro de `Command` hereda la obligación |

La alternativa es extender `IllegalStateException` (no comprobada). Elige una y documenta la razón. Si es comprobada, añade `serialVersionUID`.

---

## 8. Ventajas

| Ventaja | Por qué |
|---|---|
| **Desacopla** invocador y receptor | El invocador solo conoce `Command` |
| **Deshacer / rehacer** | Cada comando sabe revertirse y el invocador guarda el historial |
| **Open/Closed** | Una acción nueva = una clase nueva; no se toca el invocador |
| **Macros y composición** | Varios comandos se tratan como uno |
| **Encolar, programar y registrar** | El comando es un objeto: se guarda, se envía a otro hilo o se audita |
| **Varios disparadores** | Botón, atajo o API pueden usar el mismo comando |
| **Pasos agrupados** | Un comando encapsula varios pasos del receptor (PIN + activar + SMS) |

## 9. Desventajas

| Desventaja | Por qué |
|---|---|
| **Más clases** | Una por cada acción |
| **Más indirección** | Más difícil de seguir que llamar al método directo |
| **`undo()` es delicado** | Hay que guardar o conocer el estado previo; se vuelve difícil con efectos externos |
| **Efectos externos no reversibles** | Un SMS o un cobro no se "deshacen" con un `undo()` |
| **Estado en el comando** | Si guarda estado, no debe reutilizarse la misma instancia en varias ejecuciones |
| **Historial crece** | Consume memoria si no se limita |
| **Sobreingeniería** | Innecesario si solo necesitas ejecutar una acción sin deshacer ni encolar |

---

## 10. Cuándo usarlo

| Usar | No usar |
|---|---|
| Necesitas deshacer, rehacer o auditar | Una llamada directa al método es suficiente |
| Varios disparadores para la misma acción | Solo hay una acción y un receptor |
| Quieres encolar, programar o ejecutar en otro hilo | La indirección no aporta nada |
| Macros y transacciones de varios pasos | |

---

## 11. Relación con otros patrones

| Patrón | Diferencia |
|---|---|
| **Strategy** | Encapsula un **algoritmo intercambiable**; Command encapsula una **petición** con su receptor, historial y deshacer |
| **Memento** | Suele acompañar a Command para guardar el estado y poder deshacer |
| **Composite** | Base de `MacroCommand` |
| **Chain of Responsibility** | Varios manejadores intentan atender una petición; Command la ejecuta |

---

## 12. Versiones de Java

| Característica | Java 8 | Java 9+ |
|---|---|---|
| Command como clases (este ejercicio) | Sí | Sí |
| Lambda para un Command de un solo método | Sí (`() -> tarjeta.activate()`) | Sí |
| Con `undo()` (2 métodos) | Ya no es interfaz funcional | Igual |
| `Runnable` / `Callable` como Command en un `ExecutorService` | Sí | Sí |
| `record` para comandos inmutables (`record ActivarTarjeta(String id) {}`) | No existe | 16+ |
| `Deque` / `ArrayDeque` | Sí (Java 6+) | Sí |

En el JDK, `Runnable` y `Callable` ejecutados por un pool son comandos en la práctica. `Callable` es un Command con resultado.

---

## 13. En proyectos reales

- **Editores:** deshacer y rehacer.
- **Colas de trabajos:** comandos que se ejecutan después o en otro hilo.
- **CQRS / *event sourcing*:** un comando (`ActivarTarjeta`, `CancelarPago`) es un objeto que representa la intención del usuario.
- **Spring:** manejadores de comandos y mensajes.

---

## 14. Mejoras tipo "Senior" (opcionales)

1. **Limitar el historial** (`removeLast()` al superar un máximo).
2. **`undo()` seguro:** `peek()`, deshacer y luego `pop()`, para no perder el comando si `undo()` falla.
3. **Macro atómico:** deshacer lo ejecutado si un comando intermedio falla.
4. **Comando compensatorio** para efectos externos (por ejemplo, un SMS de corrección).
5. **`LoggingCommand`** como decorador para auditar cada ejecución.
6. **Ejecución asíncrona** de comandos con un `ExecutorService`.
7. **Comandos inmutables** y sin estado propio; el estado viaja en el receptor.

---

## 15. Salida esperada

```
-- run
el pin number ha sido enviado al cliente.
la tarjeta ha sido activada
sms informando a cliente que tarjeta ha sido activada
-- undo -- deshacer
la tarjeta ha sido desactivada
-- redo -- rehacer
el pin number ha sido enviado al cliente.
la tarjeta ha sido activada
sms informando a cliente que tarjeta ha sido activada
-- run
la tarjeta ha sido desactivada
el sms ha sido enviado al cliente que su tarjeta ha sido desactivada
-- undo -- deshacer
la tarjeta ha sido activada
-- redo -- rehacer
la tarjeta ha sido desactivada
el sms ha sido enviado al cliente que su tarjeta ha sido desactivada

======================== macro

el pin number ha sido enviado al cliente.          (run)
la tarjeta ha sido activada
sms informando a cliente que tarjeta ha sido activada
la tarjeta ha sido desactivada
el sms ha sido enviado al cliente que su tarjeta ha sido desactivada
la tarjeta ha sido activada                        (undo: orden inverso, sin PIN ni SMS)
la tarjeta ha sido desactivada
el pin number ha sido enviado al cliente.          (redo: los efectos se repiten)
la tarjeta ha sido activada
sms informando a cliente que tarjeta ha sido activada
la tarjeta ha sido desactivada
el sms ha sido enviado al cliente que su tarjeta ha sido desactivada
```
