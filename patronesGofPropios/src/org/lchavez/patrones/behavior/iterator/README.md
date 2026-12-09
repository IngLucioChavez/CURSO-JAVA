# Patrón Iterator (GoF – Comportamiento)

## 1. ¿Qué es?

**Iterator** permite **recorrer los elementos de una colección de forma secuencial sin exponer su estructura interna** (arreglo, lista, árbol, base de datos…).
El recorrido se saca de la colección y se mueve a un objeto aparte: el **iterador**.

> Idea clave: el cliente solo conoce `hasNext()` / `next()`. No sabe (ni le importa) si detrás hay un arreglo, una lista enlazada o una consulta paginada.

## 2. Participantes y su equivalente en este ejercicio

| Rol en el patrón | Clase / interfaz del ejercicio | Responsabilidad |
|---|---|---|
| **Iterator** | `Iterator<T>` | Contrato mínimo de recorrido: `hasNext()`, `next()` |
| **Iterator ampliado** | `BidirectionalIterator<T>` | Añade `hasPrevious()`, `previous()` |
| **Aggregate** | `IterableCollection<T>` | Contrato de una colección que crea su iterador (`iterator()`) |
| **Aggregate ampliado** | `BidirectionalIterableCollection<T>` | Además entrega un iterador bidireccional |
| **ConcreteIterator** | `ArrayIterator<T>` | Recorre un arreglo y guarda la posición (`position`) |
| **ConcreteAggregate** | `CardList` | Guarda las `Card` y decide qué iterador entrega |
| **Elemento** | `Card` | Dato que se recorre; no conoce el patrón |
| **Variante estándar de Java** | `CardIterableList` | Mismo patrón con `java.lang.Iterable` (habilita `for-each`) |
| **Cliente** | `EjemploIterator` | Usa solo las interfaces |

```
IterableCollection<T>  <---------  BidirectionalIterableCollection<T>
        ^                                      ^
        |                                      |
        +-------------- CardList --------------+----creates----> ArrayIterator<T>
                                                                     |
Iterator<T>  <------  BidirectionalIterator<T>  <-------implements---+
```

## 3. Implementación paso a paso

1. **Define el contrato de recorrido** (`Iterator<T>`): `hasNext()` y `next()`.
2. **(Opcional) Amplía el contrato** en una interfaz aparte (`BidirectionalIterator<T> extends Iterator<T>`). Solo los iteradores que pueden retroceder la implementan.
3. **Define el contrato de la colección** (`IterableCollection<T>`) con un método que crea el iterador. Es un *Factory Method*.
4. **Crea el iterador concreto** (`ArrayIterator<T>`): guarda la colección y la posición actual, y lanza `NoSuchElementException` si no hay más elementos.
5. **Crea la colección concreta** (`CardList`): hace una copia defensiva del arreglo y devuelve un iterador **nuevo en cada llamada**.
6. **El cliente** trabaja solo con las interfaces.

### Fragmento clave

```java
public class ArrayIterator<T> implements BidirectionalIterator<T> {
    private final T[] objs;
    private int position;                       // el estado del recorrido vive en el iterador

    @Override public boolean hasNext() { return position < objs.length; }

    @Override public T next() {
        if (!hasNext()) throw new NoSuchElementException("no existe elemento siguiente");
        return objs[position++];                // devuelve y DESPUÉS avanza
    }

    @Override public boolean hasPrevious() { return position > 0; }

    @Override public T previous() {
        if (!hasPrevious()) throw new NoSuchElementException("no existe elemento anterior");
        return objs[--position];                // retrocede y DESPUÉS devuelve
    }
}
```

## 4. Salida esperada

```
Card{type='visa'}
Card{type='master card'}
Card{type='amex'}
Card{type='google card'}
Card{type='apple card'}
----reversa
Card{type='apple card'}
Card{type='google card'}
Card{type='amex'}
Card{type='master card'}
Card{type='visa'}


============== interfaz java.util.iterable
Card{type='visa'}
Card{type='master card'}
Card{type='amex'}
Card{type='google card'}
Card{type='apple card'}
```

## 5. Detalles que suelen confundir

- **La posición vive en el iterador, no en la colección.** Por eso se pueden tener varios recorridos independientes sobre la misma colección.
- **`next()` usa `position++`** (devuelve y luego avanza); **`previous()` usa `--position`** (retrocede y luego devuelve).
- **Semántica de `previous()`:** devuelve el elemento que acaba de cruzar el cursor, igual que `java.util.ListIterator`. El cursor está *entre* elementos.
- **Copia defensiva:** `CardList` copia el arreglo del cliente para que nadie altere la colección desde fuera. `ArrayIterator` no copia: la colección es la dueña de los datos.
- **Copia superficial:** `Arrays.copyOf` copia las referencias, no las `Card`. Por eso `Card` es inmutable (`final String type`, sin setters).
- **Validar pronto (*fail-fast*):** `requireNonNull` en constructores y `NoSuchElementException` con mensaje claro en `next()` / `previous()`.
- **Dos interfaces de iterador (Segregación de Interfaces):** no todo recorrido puede retroceder (un flujo de red, una consulta). Si `previous()` estuviera en `Iterator`, todos estarían obligados a implementarlo. Java hace lo mismo con `Iterator` y `ListIterator`.
- **Iterador propio vs `java.util.Iterator`:** en `CardIterableList` el `Iterator` es el de `java.util` (import explícito). Dentro del paquete existe otro `Iterator` propio, que tiene prioridad si no se importa el de Java.

## 6. Iterator propio vs `Iterable` de Java

| Aspecto | Propio (`IterableCollection`) | Estándar (`Iterable`) |
|---|---|---|
| Uso en `for-each` | No | **Sí** |
| Integración con la API de Java (streams con `spliterator`, `forEach`) | No | **Sí** |
| Control total del contrato (p. ej. bidireccional) | **Sí** | `ListIterator` para eso |
| Para qué sirve | **Aprender el patrón** | Código de producción |

En proyectos reales se usa `Iterable<T>` / `Iterator<T>` / `ListIterator<T>`. El patrón es el mismo, ya integrado en el lenguaje.

## 7. Ventajas

- **Oculta la estructura interna** de la colección (encapsulamiento).
- **Responsabilidad única:** la colección guarda datos y el iterador recorre.
- **Varios recorridos simultáneos** e independientes.
- **Open/Closed:** se añaden nuevas formas de recorrer (inversa, filtrada, por páginas, en profundidad o anchura en un árbol) sin tocar la colección ni el cliente.
- **Interfaz uniforme:** el mismo código cliente sirve para cualquier colección.

## 8. Desventajas

- **Excesivo para colecciones simples** si basta con un `for` sobre un arreglo o `List`.
- **Más clases e interfaces** (en este ejercicio, 9 archivos para recorrer 5 tarjetas).
- **Menos eficiente** que acceso directo por índice en estructuras que lo permiten.
- **Modificar la colección mientras se recorre** puede dar resultados inesperados (en `java.util`, `ConcurrentModificationException`, comportamiento *fail-fast*).
- **Acceso solo secuencial:** no hay acceso aleatorio.

## 9. Complejidad

| Operación | Tiempo | Espacio extra |
|---|---|---|
| `hasNext()`, `next()`, `hasPrevious()`, `previous()` | O(1) | O(1) por iterador |
| Crear la colección (`CardList`) | O(n) (copia defensiva) | O(n) |
| Crear un iterador (`ArrayIterator`) | O(1) | O(1) (comparte el arreglo de la colección) |
| Recorrido completo | O(n) | O(1) |

## 10. Diferencias con patrones parecidos

| Patrón | Diferencia |
|---|---|
| **Composite** | Define la estructura en árbol; Iterator es la forma típica de recorrerla. |
| **Visitor** | Aplica una operación nueva a cada elemento; Iterator solo entrega los elementos. |
| **Factory Method** | `iterator()` es un Factory Method: la colección decide qué iterador concreto entrega. |
| **Memento** | Puede guardar la posición de un recorrido para retomarlo después. |

## 11. Variaciones por versión de Java

| Versión | Qué cambia |
|---|---|
| **Java 5+** | `Iterable` + `for-each`; tipos de retorno covariantes (un método sobrescrito puede devolver un tipo más específico). |
| **Java 8** | `Iterable.forEach(Consumer)` y `Iterator.remove()` / `forEachRemaining()` como métodos `default`: `lista2.forEach(System.out::println);` |
| **Java 9+** | `List.of(...)` y `Map.of(...)` crean colecciones inmutables cuyos iteradores no permiten `remove()`. |
| **Java 16+** | `record Card(String type) {}` reemplaza la clase inmutable (sin getters/setters manuales; el acceso es `card.type()`). |

Ejemplo Java 8:

```java
CardIterableList lista = new CardIterableList(tarjetas);
lista.forEach(System.out::println);          // usa Iterable.forEach
```

Ejemplo Java 16+:

```java
public record Card(String type) { }          // inmutable y con toString() automático
```

## 12. Mejoras "Senior"

- Si estás en producción, **usa `Iterable<T>` y `ListIterator<T>`** de Java; no reescribas el iterador.
- Para **recorridos filtrados**, crea un `FilterIterator<T>` que reciba un `Predicate<T>` (Java 8).
- Para **grandes volúmenes** (BD, archivos), usa **iteradores perezosos / paginados**: carga una página a la vez, no toda la colección.
- Si necesitas aplicar operaciones en cadena sobre los elementos, expón también un `Stream<T>` (`StreamSupport.stream(iterable.spliterator(), false)`).
- Si varios hilos recorren la colección, usa colecciones concurrentes (`CopyOnWriteArrayList`) o entrega **iteradores sobre una instantánea** inmutable.
- Estructura de capas: los iteradores pertenecen al **dominio** (o a una infraestructura de persistencia); la capa de aplicación solo debería ver `Iterable<T>`.

## 13. Dónde aparece en proyectos reales

- `ArrayList`, `HashMap.entrySet()`, `Scanner`, `ResultSet` (el cursor `next()`) usan este patrón.
- Paginación de resultados (catálogos, listados de movimientos).
- Lectura de archivos grandes línea por línea.
- Recorrido de árboles (menús, categorías, estructuras organizacionales).
- Recorrido de tarjetas, pedidos o transacciones sin exponer cómo se almacenan.

## 14. Estructura de la carpeta

```
iterator/
├── Iterator.java
├── BidirectionalIterator.java
├── IterableCollection.java
├── BidirectionalIterableCollection.java
├── Card.java
├── ArrayIterator.java
├── CardList.java
├── CardIterableList.java
├── EjemploIterator.java
└── README.md
```

**Orden sugerido para documentar en el Word** (cada captura depende solo de las anteriores):
`Iterator` → `BidirectionalIterator` → `IterableCollection` → `BidirectionalIterableCollection` → `Card` → `ArrayIterator` → `CardList` → `CardIterableList` → `EjemploIterator`.
