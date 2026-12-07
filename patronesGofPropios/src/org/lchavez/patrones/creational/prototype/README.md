# Patrón Prototype (GoF, creacional)

Crea objetos nuevos **copiando una instancia existente** (el prototipo) en lugar de construirlos desde cero con `new`.

---

## 1. ¿Qué problema resuelve?

- Crear el objeto es **costoso** (consulta a base de datos, lectura de archivos, cálculos) y copiar uno ya listo es más barato.
- El cliente quiere "otro igual" **sin conocer la clase concreta** (solo tiene una referencia a `Card`, no a `Visa`).
- Hay muchas variantes que difieren en pocos valores: se parte de una **plantilla** y se ajusta.

```java
Card c1 = CardRegistry.get("amex");   //-- copia de la plantilla Amex
Card c2 = CardRegistry.get("amex");   //-- otra copia, independiente de c1
```

---

## 2. Estructura del ejercicio

```
prototype/
├── EjemploPrototype.java       // Cliente
├── core/
│   ├── Prototype.java          // Prototype: contrato copy()
│   └── Card.java               // Prototype abstracto + constructor de copia
├── visa/Visa.java              // ConcretePrototype
├── amex/Amex.java              // ConcretePrototype
└── registry/CardRegistry.java  // Registry: guarda plantillas y entrega copias
```

| Rol GoF | Clase |
|---|---|
| Prototype | `Prototype<T>` |
| ConcretePrototype | `Visa`, `Amex` (`Card` es la base abstracta) |
| Registry (opcional) | `CardRegistry` |
| Client | `EjemploPrototype` |

Dirección de dependencias: `visa/` y `amex/` apuntan a `core/`. El `registry` conoce las clases concretas; `core/` no.

---

## 3. Cómo se implementa (constructor de copia + `copy()`)

```java
public interface Prototype<T> {
    T copy();                                   //-- sin Cloneable, sin excepción comprobada
}

public abstract class Card implements Prototype<Card> {
    private String name;
    private List<String> benefits;

    protected Card(Card otro) {                 //-- constructor de copia
        this(otro.name, otro.benefits);         //-- el otro constructor hace la copia defensiva
    }
}

public class Visa extends Card {
    public Visa(Visa otro) { super(otro); }

    @Override
    public Visa copy() { return new Visa(this); }   //-- retorno covariante
}
```

El registry entrega **siempre una copia**, nunca la plantilla:

```java
return base.copy();
```

---

## 4. Copia superficial vs copia profunda

| | Superficial (*shallow*) | Profunda (*deep*) |
|---|---|---|
| Qué copia | Los campos tal cual | Los campos **y** los objetos internos |
| Referencias internas | Compartidas con el original | Independientes |
| Riesgo | Modificar la copia cambia el original | Ninguno |

Ejemplo real (comprobado): con una `List` interna y `super.clone()`, al agregar un elemento a la copia **también cambia el original**:

```
clone():  original=[seguro, millas] copia=[seguro, millas]   ← compartida
copy():   original=[seguro]         copia=[seguro, millas]   ← independiente
```

Regla por tipo de campo:

| Campo | Qué hacer |
|---|---|
| `String`, `int`, `boolean`, `enum`, `LocalDate` | Asignar directo (inmutables) |
| `List`, `Map`, `Set` | `new ArrayList<>(...)`, `new HashMap<>(...)` |
| Otro objeto mutable | Llamar a su `copy()` o constructor de copia |

---

## 5. `Cloneable` vs constructor de copia / `copy()`

| Aspecto | `Cloneable` + `clone()` | Constructor de copia + `copy()` |
|---|---|---|
| Interfaz | `Cloneable` vacía (solo una marca) | `Prototype<T>` con método declarado |
| Visibilidad | `Object.clone()` es `protected` | `copy()` es público |
| Excepción | `CloneNotSupportedException` (comprobada) | Ninguna |
| Tipo de retorno | `Object` → requiere cast | Tipo exacto (covariante) |
| Tipo de copia | **Superficial** por defecto | La que tú programas (profunda) |
| Constructores | **No** se ejecutan (sin validaciones) | Sí se ejecutan |
| Campos `final` | No se pueden reasignar en la copia | Sin problema |
| Tipo concreto de la copia | Lo preserva solo (`super.clone()`) | Cada subclase debe sobrescribir `copy()` |
| Mantenimiento | Si añades un campo mutable, hay que acordarse de copiarlo | Igual, hay que actualizar el constructor de copia |
| Recomendación | Evitar (*Effective Java*, Item 13) | Preferido |

**Única ventaja real de `clone()`:** conserva el tipo concreto sin que cada subclase lo sobrescriba. Con constructor de copia, si una subclase olvida sobrescribir `copy()`, devolvería una copia del tipo de su padre.

`clone()` bien hecho, si se exige:

```java
@Override
public Card clone() {
    try {
        Card copia = (Card) super.clone();
        copia.benefits = new ArrayList<>(this.benefits);   //-- deep copy manual
        return copia;
    } catch (CloneNotSupportedException e) {
        throw new AssertionError(e);                       //-- imposible: implementamos Cloneable
    }
}
```

---

## 6. Pasos para migrar de `Cloneable` a constructor de copia

1. **Quita** `Cloneable` y `clone()` de la interfaz; crea `Prototype<T>` con `T copy()`.
2. **Crea el constructor de copia** en la clase base (`protected Card(Card otro)`), con copia profunda de los campos mutables.
3. **Crea el constructor de copia en cada concreta** (`Visa(Visa otro)`), con parámetro del **mismo tipo** (si fuera `Card`, aceptaría una `Amex`).
4. **Sobrescribe `copy()`** en cada concreta, con retorno covariante (`public Visa copy()`).
5. **Registry:** guarda plantillas y devuelve `base.copy()`; valida `null` y claves inexistentes.
6. **Verifica la independencia:** modifica la copia y comprueba que el original y otras copias no cambian.

---

## 7. Ventajas del patrón Prototype

| Ventaja | Por qué |
|---|---|
| **Evita la creación costosa** | Copiar un objeto ya inicializado (datos cargados, cálculos hechos) es más barato que repetir todo el proceso con `new`. |
| **Desacopla al cliente de las clases concretas** | El cliente trabaja con `Card` y pide `copy()`; no necesita conocer `Visa` ni `Amex`. |
| **Plantillas reutilizables** | Se configura un objeto una vez y se obtienen variantes cambiando solo lo necesario (`setName`, `addBenefit`). |
| **Menos subclases** | En vez de una subclase por cada configuración, se registran prototipos ya configurados. |
| **Variantes en tiempo de ejecución** | Se pueden registrar o cambiar plantillas sin recompilar el cliente (añadir una línea al registry). |
| **Open/Closed** | Una variante nueva = nueva clase + una entrada en el registry; no se toca el cliente. |
| **Constructor de copia** (implementación de este ejercicio) | Sin excepciones comprobadas, sin casts, tipado exacto y los constructores se ejecutan. |

## 8. Desventajas del patrón Prototype

| Desventaja | Por qué |
|---|---|
| **Copia profunda difícil** | Con objetos anidados o referencias circulares, copiar bien exige recorrer todo el grafo. |
| **Mantenimiento propenso a errores** | Si se añade un campo y no se actualiza el constructor de copia, la copia queda incompleta o comparte estado. El fallo es silencioso. |
| **Cada subclase debe sobrescribir `copy()`** | Si una olvida hacerlo, la copia pierde su tipo concreto (devuelve el de su padre). |
| **Estado compartido si se copia mal** | La copia superficial hace que original y copia modifiquen los mismos objetos internos. |
| **Innecesario con objetos inmutables** | Si nada cambia, se pueden compartir las instancias sin copiar. |
| **Mutabilidad** | El patrón tiene sentido con objetos mutables, que son más difíciles de razonar y de usar entre hilos. |
| **Registry global** | El mapa `static` es estado global: dificulta las pruebas y exige cuidar la concurrencia si las plantillas se pueden modificar. |
| **Con `Cloneable`**: | Todos los problemas de la sección 5 (copia superficial, `protected`, excepción comprobada, no usa constructores). |

### Prototype en el JDK y en frameworks

- `new ArrayList<>(otraLista)` y `new HashMap<>(otroMapa)` son **constructores de copia**.
- `Object.clone()` y `Cloneable` son la versión "oficial" del patrón.
- En Spring, `@Scope("prototype")` crea una **instancia nueva** por cada petición del bean, pero no es una copia: comparte el nombre, no el mecanismo.

---

## 9. Cuándo usarlo

| Usar | No usar |
|---|---|
| Crear el objeto es costoso | Crear con `new` es barato |
| Muchas variantes de una plantilla | El objeto es inmutable (se comparte) |
| Ocultar la clase concreta al cliente | Grafos con referencias circulares |

---

## 10. Prototype vs otros creacionales

| Patrón | Cómo crea |
|---|---|
| Factory Method / Abstract Factory | `new` de una clase que decide la fábrica |
| Builder | Arma **un** objeto paso a paso |
| **Prototype** | **Copia** un objeto existente |

---

## 11. Versiones de Java

| Característica | Java 8 | Java 9+ |
|---|---|---|
| Constructor de copia y `copy()` | Sí | Sí |
| `Map.of(...)`, `List.of()` | `HashMap` + `Arrays.asList` / `Collections.emptyList()` | 9+ |
| `"...".formatted(x)` | `String.format("...", x)` | 15+ |
| `List.copyOf(...)` | No existe | 10+ |
| `record` (inmutable, no necesita copia) | No existe | 16+ |

---

## 12. Mejoras tipo "Senior" (opcionales)

1. **Template Method:** pasar la impresión a `Card` y dejar en cada subclase solo `type()` y `copy()` (hoy `Visa` y `Amex` repiten el mismo método).
2. **Renombrar `getCard()`** a `describe()`: no devuelve nada, imprime.
3. **`benefits` como `final`** y `name` validado con `Objects.requireNonNull`.
4. **Claves en un `enum`** (`CardType.VISA`) en vez de `String`.
5. **Prototipos reales** (por ejemplo "Visa Gold" con beneficios) en lugar de `"xxxx"`.

---

## 13. Salida esperada

```
false
tarjeta AMEX
name = per1
benefits = [b1, b2, b5]
-----
tarjeta AMEX
name = per2
benefits = [b3, b4]
```

Cada copia tiene su propio estado: modificar `c1` no afecta a `c2` ni a la plantilla del registry.
