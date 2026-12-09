# Patrón Strategy (GoF, comportamiento)

Define una **familia de algoritmos**, encapsula cada uno en su propia clase y los hace **intercambiables**. El cliente elige cuál usar, incluso en tiempo de ejecución, sin cambiar el código que los utiliza.

---

## 1. ¿Qué problema resuelve?

Una clase necesita hacer lo mismo de formas distintas. Sin el patrón aparecen los `if/else` o `switch` por tipo:

```java
if (tipo.equals("CAPITALIZE"))   return capitalizar(texto);
else if (tipo.equals("LOWER"))   return texto.toLowerCase();
else if (tipo.equals("TITLE"))   return titulo(texto);
// cada formato nuevo obliga a editar este método (rompe Open/Closed)
```

Con Strategy, cada algoritmo vive en su propia clase y quien lo usa solo conoce la interfaz.

---

## 2. Estructura del ejercicio

Formateo de texto con tres algoritmos intercambiables.

```
strategy/
├── EjemploStrategy.java                                    // Client
├── core/
│   ├── StrategyTextFormatter.java                          // Strategy (interfaz)
│   └── TextProcessor.java                                  // Context
└── strategies/
    ├── CapitalizeTextFormatter.java                        // ConcreteStrategy
    ├── LowerStrategyFormatterText.java                     // ConcreteStrategy
    └── CapitalLetterWordByWordStrategyFormatterText.java   // ConcreteStrategy
```

| Rol GoF | Clase |
|---|---|
| Strategy | `StrategyTextFormatter` |
| ConcreteStrategy | `CapitalizeTextFormatter`, `LowerStrategyFormatterText`, `CapitalLetterWordByWordStrategyFormatterText` |
| Context | `TextProcessor` |
| Client | `EjemploStrategy` |

Dependencias: las estrategias y el `Context` dependen solo de la interfaz de `core/`. El `main` es el único que conoce las estrategias concretas.

---

## 3. Implementación

**Strategy:** un solo método.

```java
public interface StrategyTextFormatter {
    String format(String text);
}
```

**ConcreteStrategy:**

```java
public class CapitalizeTextFormatter implements StrategyTextFormatter {
    @Override
    public String format(String text) {
        String t = text.trim();
        if (t.isEmpty()) return t;                          //-- substring(0,1) fallaría con texto vacío
        return t.substring(0,1).toUpperCase(Locale.ROOT)
                .concat(t.substring(1).toLowerCase(Locale.ROOT));
    }
}
```

**Context:** recibe la estrategia por composición y permite cambiarla.

```java
public class TextProcessor {
    private StrategyTextFormatter strategy;

    public TextProcessor(StrategyTextFormatter strategy) {
        this.strategy = Objects.requireNonNull(strategy, "estrategia nula");   //-- falla al crear
    }

    public String applyStrategy(String text) {
        if (text == null) throw new IllegalArgumentException("texto nulo");
        return strategy.format(text);
    }

    public void setStrategy(StrategyTextFormatter strategy) {                  //-- cambio en ejecución
        this.strategy = Objects.requireNonNull(strategy, "estrategia nula");
    }
}
```

**Cliente:** el mismo `TextProcessor` ejecuta algoritmos distintos solo cambiando la estrategia.

```java
TextProcessor contexto = new TextProcessor(new CapitalizeTextFormatter());
contexto.applyStrategy(texto);                     //-> Prueba de patrón strategy

contexto.setStrategy(new LowerStrategyFormatterText());
contexto.applyStrategy(texto);                     //-> prueba de patrón strategy
```

---

## 4. Strategy con lambdas (Java 8+)

`StrategyTextFormatter` tiene un solo método, así que es una **interfaz funcional**: una estrategia puede ser una lambda o una referencia a método.

```java
contexto.setStrategy(txt -> txt.trim().toUpperCase(Locale.ROOT));    //-- lambda
contexto.setStrategy(String::trim);                                  //-- referencia a método
```

> **Cuidado con `String::toLowerCase`:** usa el *locale* por defecto de la máquina. Con configuración turca, `"TITLE"` produce `"tıtle"` (con i sin punto). Para que sea predecible, usa `s -> s.toLowerCase(Locale.ROOT)`.

| Cuándo usar clases | Cuándo usar lambdas |
|---|---|
| La estrategia tiene lógica, estado o dependencias propias | Es una expresión corta y sin estado |
| Quieres probarla y nombrarla | Es de un solo uso |
| Se reutiliza en varios lugares | |

---

## 5. Casos límite que conviene cubrir

Se probaron con este ejercicio:

| Entrada | Riesgo | Solución aplicada |
|---|---|---|
| `""` o `"   "` | `StringIndexOutOfBoundsException` al hacer `substring(0,1)` | Devolver vacío si tras `trim()` no queda texto |
| `"  hola   mundo "` | `split("\\s+")` produce un token vacío al inicio | `trim()` antes y `filter(w -> !w.isEmpty())` |
| *Locale* turco | `"iguana".toUpperCase()` produce `"İguana"` | `toUpperCase(Locale.ROOT)` |
| Texto `null` | `NullPointerException` dentro de la estrategia | Validar una sola vez en el `Context` |
| Estrategia `null` | Falla tarde, al usarla | `Objects.requireNonNull` al crear y en `setStrategy` |

**Idempotencia:** las tres estrategias son idempotentes (aplicarlas dos veces da el mismo resultado). Una estrategia que **decora** el texto (por ejemplo añadiendo `"-> ... <-"`) no lo sería: aplicarla dos veces repetiría la decoración. Una estrategia debe hacer una sola cosa.

---

## 6. Ventajas

| Ventaja | Por qué |
|---|---|
| **Elimina `if/else` por tipo** | El algoritmo se elige por objeto, no por condicional |
| **Open/Closed** | Estrategia nueva = clase nueva; no se toca el `Context` |
| **Cambio en ejecución** | `setStrategy` sin recrear el contexto |
| **Prueba aislada** | Cada algoritmo se prueba por separado |
| **Composición sobre herencia** | El `Context` no hereda de ninguna estrategia |
| **Reutilizable** | La misma estrategia sirve en varios contextos |
| **Compatible con lambdas** | Las estrategias simples no requieren clase |

## 7. Desventajas

| Desventaja | Por qué |
|---|---|
| **Más clases** | Una por algoritmo |
| **El cliente debe conocer las estrategias** | Para elegir cuál usar |
| **Sobreingeniería** | Con dos variantes estables, un `if` basta |
| **Interfaz común rígida** | Si las estrategias necesitan datos distintos, la firma se complica |
| **Cambio concurrente** | `setStrategy` no es seguro entre hilos sin `volatile` o sincronización |
| **Estrategias con estado** | Compartirlas entre hilos o contextos exige cuidado |

---

## 8. Strategy vs State vs Template Method vs Command

| Patrón | Qué varía | Quién decide | Mecanismo |
|---|---|---|---|
| **Strategy** | Un **algoritmo** | El cliente | Composición |
| **State** | El comportamiento según el **estado interno** | El propio objeto (los estados se cambian entre sí) | Composición |
| **Template Method** | Pasos de un algoritmo fijo | La subclase | Herencia |
| **Command** | Una **petición** con receptor, historial y deshacer | El invocador | Composición |

Strategy y State tienen la misma estructura; la diferencia es la intención: en Strategy el **cliente** elige el algoritmo, en State es el **objeto** quien cambia de comportamiento.

---

## 9. Cuándo usarlo

| Usar | No usar |
|---|---|
| Varias formas de hacer lo mismo, que cambian según el contexto | Hay un solo algoritmo estable |
| Quieres evitar `switch` por tipo | Las variantes son dos y nunca cambiarán |
| El algoritmo se elige en ejecución (descuentos, validaciones, ordenamientos) | La variante no depende del contexto |

---

## 10. Cómo elegir la estrategia sin `if/else`

El cliente a veces recibe un nombre (de configuración o de un formulario). Un mapa evita el `switch`:

```java
Map<String, StrategyTextFormatter> estrategias = new HashMap<>();
estrategias.put("capitalize", new CapitalizeTextFormatter());
estrategias.put("lower", new LowerStrategyFormatterText());

StrategyTextFormatter s = estrategias.get(nombre);
if (s == null) throw new IllegalArgumentException("estrategia [" + nombre + "] no existe");
```

Eso es un **Simple Factory / registro** en el borde, igual que en los ejercicios de fábricas: el patrón Strategy vive en `core/` y `strategies/`; el mapa solo traduce un texto a una estrategia.

---

## 11. Versiones de Java

| Característica | Java 8 | Java 9+ |
|---|---|---|
| Strategy con clases | Sí | Sí |
| Lambda y referencia a método como estrategia | Sí | Sí |
| `Function<String,String>` en lugar de interfaz propia | Sí | Sí |
| `Map.of(...)` para el registro | `HashMap` + `put` | 9+ |
| `sealed interface` para cerrar las estrategias permitidas | No existe | 17+ |

En el JDK, `Comparator` es el ejemplo clásico: `lista.sort((a, b) -> a.compareTo(b))` pasa una estrategia de ordenamiento.

---

## 12. En proyectos reales

- Cálculo de impuestos, comisiones y descuentos.
- Métodos de pago y envío.
- Estrategias de reintento y de caché.
- Validaciones y ordenamiento (`Comparator`).
- **Spring:** inyectar `Map<String, Estrategia>` con todos los beans que implementan la interfaz, y elegir por nombre.

---

## 13. Mejoras tipo "Senior" (opcionales)

1. **Usar `Function<String,String>`** si no necesitas una interfaz propia.
2. **Nombres coherentes:** `CapitalizeTextFormatter`, `LowerCaseTextFormatter`, `TitleCaseTextFormatter` (hoy dos conviven con el estilo antiguo `...StrategyFormatterText`).
3. **`Locale.ROOT` en todas las estrategias** y en las referencias a método (`String::toLowerCase` depende del *locale*).
4. **Un `enum` con la estrategia** (`Formato.CAPITALIZE`) que guarde su implementación.
5. **`volatile`** en el campo del `Context` si se comparte entre hilos.
6. **Pruebas parametrizadas** de las estrategias con textos límite (vacío, solo espacios, mayúsculas mezcladas).
7. **Nombre de método más expresivo** que `applyStrategy` (por ejemplo `process`).

---

## 14. Salida esperada

Con el texto `"pruEbA de paTRón sTrAtEgy"`:

```
Prueba de patrón strategy
prueba de patrón strategy
Prueba De Patrón Strategy
```
