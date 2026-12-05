# Patrón Builder (GoF, creacional)

Separa la **construcción** de un objeto complejo de su **representación**: el objeto se arma paso a paso y solo se crea al final, con `build()`.

---

## 1. ¿Qué problema resuelve?

Un objeto con muchos atributos, algunos obligatorios y otros opcionales.

**Constructor telescópico** (ilegible, fácil equivocar el orden):

```java
new Card("VISA", "0000 0000 0000 1234", "Lucio Chávez", 1020, true);
new Card("AMEX", "0000 0000 0000 1234", null, 0, false);   // ¿qué significan null, 0, false?
```

**Setters** (objeto mutable y a medias entre un `set` y otro):

```java
Card c = new Card();
c.setType("VISA");      // aquí ya existe, pero incompleto
c.setNumber("...");
```

Builder resuelve ambos: **código legible + objeto final inmutable y completo**.

---

## 2. Implementación en este ejercicio

```
builder/
├── Card.java               // Product + CardBuilder (clase anidada estática)
└── MainEjemploBuilder.java // Cliente
```

```java
Card tarjeta = new Card.CardBuilder("VISA", "0000 0000 0000 1234") // obligatorios
        .credit(true)                                              // opcionales
        .expires(1020)
        .name("Lucio Chávez")
        .build();                                                  // crea la Card
```

### Piezas de `Card`

| Pieza | Para qué sirve |
|---|---|
| Campos `private final` en `Card` | Inmutabilidad: se asignan una sola vez |
| Sin setters | Nadie modifica la tarjeta después de creada |
| Constructor `private Card(CardBuilder)` | Solo el builder puede crear una `Card` |
| `CardBuilder` (`static class` anidada) | Acumula los datos paso a paso |
| Constructor del builder `(cardType, number)` | Exige los datos **obligatorios** |
| Métodos `name()`, `expires()`, `credit()` | Datos **opcionales**; devuelven `this` para encadenar |
| `build()` | Entrega el producto final: `new Card(this)` |

### ¿Por qué `Card` puede leer los campos `private` del builder?

En Java, `private` significa "accesible dentro del cuerpo de la clase **top-level**" (JLS §6.6.1), no "solo desde esa clase". Por eso `Card` lee `cardBuilder.name` y `CardBuilder` llama al constructor `private` de `Card`. Desde fuera, ninguno de los dos es accesible.

### Flujo

```
new CardBuilder(tipo, número)  →  .name()  →  .expires()  →  .credit()  →  .build()  →  Card (inmutable)
        obligatorios                         opcionales (en cualquier orden)
```

---

## 3. Roles respecto al GoF

| Rol GoF | En el ejercicio |
|---|---|
| Product | `Card` |
| Builder | `CardBuilder` |
| ConcreteBuilder | `CardBuilder` (no hay interfaz: solo un builder) |
| Director | No existe; el `main` hace de director |
| Client | `MainEjemploBuilder` |

> Es la variante de **Joshua Bloch** (*Effective Java*, Item 2): builder anidado, sin interfaz ni Director. Es la más usada en proyectos reales. La versión GoF clásica separa `Builder`, `ConcreteBuilder` y `Director` para fabricar **representaciones distintas** con el mismo proceso.

---

## 4. Ventajas

- **Legibilidad:** cada valor lleva su nombre (`.expires(1020)`).
- **Obligatorios vs opcionales** explícitos (constructor del builder vs métodos).
- **Inmutabilidad:** `final` + sin setters, lo que lo hace seguro entre hilos.
- **Sin estados a medias:** `build()` es el único punto de creación, y ahí se puede **validar**.
- **Sin sobrecarga de constructores** (adiós al constructor telescópico).
- **Se puede reutilizar** el builder para crear varios objetos parecidos.

## 5. Desventajas

- **Más código** (duplicas los campos en producto y builder). Lombok `@Builder` lo genera por ti (ver sección 9.1).
- **Más objetos:** se crea el builder además del producto.
- **Errores en tiempo de ejecución:** si olvidas un dato obligatorio que no está en el constructor del builder, no falla al compilar.
- **Excesivo** para objetos de 2 o 3 campos: ahí basta un constructor o un `record`.
- **Builder mutable:** no es seguro compartirlo entre hilos.

---

## 6. Cuándo usarlo

| Usar | No usar |
|---|---|
| Muchos parámetros, varios opcionales | Pocos campos, todos obligatorios |
| Objeto inmutable | Objeto mutable simple (DTO de formulario) |
| Validar al construir | Sin reglas de construcción |

---

## 7. Builder vs patrones de fábrica

| | Factory Method / Abstract Factory | Builder |
|---|---|---|
| Responde a | **¿Qué** objeto creo? | **¿Cómo** armo **un** objeto complejo? |
| Resultado | Objeto listo en una llamada | Objeto armado en varios pasos |
| Foco | Variante / familia | Configuración de atributos |

---

## 8. Versiones de Java

| Característica | Java 8 | Java 9+ |
|---|---|---|
| Builder manual (como aquí) | Sí | Sí |
| `"...".formatted(x)` en `toString` | `String.format("...", x)` | `formatted` (15+) |
| `record` para productos inmutables | No existe | 16+ (no trae builder propio) |
| Lombok `@Builder` | Sí | Sí |
| `HttpRequest.newBuilder()` (ejemplo del JDK) | No existe | 11+ |

Ejemplos del JDK que usan el patrón: `StringBuilder`, `Stream.builder()`, `HttpRequest.newBuilder()`.

---

## 9. Mejoras tipo "Senior" (opcionales)

1. **Validar en `build()`:** que `cardType` y `number` no sean nulos ni vacíos (`Objects.requireNonNull`).
2. **`expires` como `YearMonth`** (o `int` validado), no un `int` con `0` como "sin valor". `1020` es ambiguo (¿MMYY?).
3. **Enmascarar `number`** en `toString` (PCI). Aquí el dato es falso, pero en producción nunca se imprime completo.
4. **`final class Card`** para evitar herencia sobre un objeto inmutable.
5. **`equals` y `hashCode`** por valor, ya que el `hashCode` de identidad del `toString` no dice nada del contenido.
6. **Método fábrica estático** `Card.builder(type, number)` en lugar de `new Card.CardBuilder(...)`: más legible.
7. **Lombok `@Builder` + `@Value`** en proyectos reales, para quitar el código repetido.

### 9.1 Ejemplo con Lombok (Java 8+)

**Lombok** es una librería que genera código repetitivo **en tiempo de compilación** a partir de anotaciones. Requiere la dependencia (`org.projectlombok:lombok`, `scope provided`) y *annotation processing* activo en el IDE.

```java
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

@Value      //-- campos private final + getters + equals/hashCode/toString; sin setters
@Builder    //-- genera CardBuilder, los métodos encadenables y build()
public class Card {
    @NonNull String cardType;   //-- NullPointerException en build() si falta
    @NonNull String number;
    String name;
    int expires;
    boolean credit;
}

// uso
Card c = Card.builder()
        .cardType("VISA")
        .number("0000 0000 0000 1234")
        .credit(true)
        .build();
```

| Aspecto | Builder manual (este ejercicio) | Lombok |
|---|---|---|
| Líneas de `Card` | ~90 | ~10 |
| Obligatorios | En el constructor del builder | Con `@NonNull` (se validan en `build()`) |
| Creación | `new Card.CardBuilder(t, n)` | `Card.builder()` |
| Versión de Java | 8+ (con `String.format`) | 8+ (Lombok 1.18.x funciona hasta Java 21+) |

> Para aprender el patrón conviene el manual: Lombok oculta justo lo que se estudia.

---

## 10. Salida esperada

```
CARD [hash: <varía>]
type: VISA
number: 0000 0000 0000 1234
name: Lucio Chávez
expires: 1020
credit: true

CARD [hash: <varía>]
type: AMEX
number: 0000 0000 0000 1234
name: Lucio Chávez
credit: false
```

El `hash` cambia en cada ejecución, porque es el `hashCode` de identidad del objeto.
