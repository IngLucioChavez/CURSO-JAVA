# Patrón Adapter (GoF – Estructural), usado bajo un Factory Method

## 1. ¿Qué es?

**Adapter** convierte la interfaz de una clase existente en otra que el cliente espera. Permite que clases con interfaces incompatibles trabajen juntas **sin modificar ninguna de las dos**.

> Analogía: un adaptador de enchufe. El cargador (cliente) y el tomacorriente (servicio) no cambian; el adaptador solo los conecta.

## 2. Qué problema resuelve este ejercicio

- El **cliente** quiere pagar con una interfaz simple: `Payment.pay()`.
- Existe código "heredado" (`Secure`) con **dos métodos distintos según el nivel de seguridad**: `payWithSecureLevelA()` y `payWithSecureLevelZ()`.
- Cada tarjeta (`GoldCreditCard`, `BlackCreditCard`) solo soporta **uno** de esos niveles; el otro método queda vacío.
- No podemos (ni queremos) cambiar `Secure` ni las tarjetas: son el **código existente**.

El **Adapter** traduce `pay()` → el método correcto de `Secure`.
El **Factory Method** decide **qué tarjeta y qué método** se emparejan, para que el cliente no pueda combinarlos mal.

## 3. Participantes

| Rol | Clase | Paquete | Responsabilidad |
|---|---|---|---|
| **Target** | `Payment` | `core` | Interfaz que espera el cliente (`pay()`) |
| **Adaptee** | `Secure` | `legacy` | Interfaz existente e incompatible (A / Z) |
| **Adaptee concreto** | `GoldCreditCard`, `BlackCreditCard` | `legacy` | Implementaciones existentes; cada una soporta un solo nivel |
| **Adapter** | `SecureAdapter` | `adapters` | Implementa `Payment` y delega en un `Secure` |
| **Creator** (Factory Method) | `PaymentCreator` | `factory` | Define `createPayment()` (abstracto) y la operación `pay()` |
| **ConcreteCreator** | `GoldPaymentCreator`, `BlackPaymentCreator` | `factory` | Crean el `Adapter` ya emparejado con su tarjeta y operación |
| **Cliente** | `EjemploAdapter` | raíz | Solo conoce `PaymentCreator` |

### Estructura de carpetas (sin dependencias circulares)

```
adapter/
├── core/       Payment.java                                  (Target; no depende de nadie)
├── legacy/     Secure.java, GoldCreditCard.java, BlackCreditCard.java   (Adaptees)
├── adapters/   SecureAdapter.java                            (→ core, legacy)
├── factory/    PaymentCreator.java, GoldPaymentCreator.java, BlackPaymentCreator.java  (→ adapters, core, legacy)
└── EjemploAdapter.java                                       (→ factory)
```

Dirección de las dependencias: `factory → adapters → core` y `factory → legacy`, `adapters → legacy`. `core` y `legacy` no dependen de nadie.

## 4. Cómo opera: el Adapter "debajo" del Factory Method

El cliente nunca ve el Adapter. El Factory Method lo crea por dentro y lo entrega con el tipo del Target (`Payment`).

```
EjemploAdapter (cliente)
      │  gold.pay()
      ▼
PaymentCreator.pay()            ← método plantilla (final): obtiene un Payment y lo usa
      │  createPayment()        ← FACTORY METHOD (lo implementa cada subclase)
      ▼
GoldPaymentCreator.createPayment()
      │  new GoldCreditCard()                          ← Adaptee concreto
      │  new SecureAdapter(card, Secure::payWithSecureLevelZ)   ← ADAPTER
      ▼  (se devuelve como Payment)
PaymentCreator.pay()
      │  payment.pay()
      ▼
SecureAdapter.pay()
      │  operation.accept(secure)                      ← traducción
      ▼
GoldCreditCard.payWithSecureLevelZ()  →  "pagando con seguridad baja(Z)"
```

**Paso a paso (`gold.pay()`):**

1. El cliente llama a `pay()` sobre un `PaymentCreator`. No sabe si es Gold o Black.
2. `PaymentCreator.pay()` (final) llama a `createPayment()`, el **Factory Method**.
3. `GoldPaymentCreator.createPayment()` crea el **Adaptee** (`new GoldCreditCard()`) y lo envuelve en un **Adapter** junto con la referencia a método `Secure::payWithSecureLevelZ`.
4. Devuelve el Adapter con el tipo `Payment` (Target): el resto del código no sabe que es un adaptador.
5. `PaymentCreator.pay()` llama a `payment.pay()`.
6. `SecureAdapter.pay()` ejecuta `operation.accept(secure)`, que es `secure.payWithSecureLevelZ()`. Aquí ocurre la **traducción** de una interfaz a la otra.

### ¿Quién hace qué?

| Responsabilidad | Quién |
|---|---|
| Decidir **qué tarjeta** y **qué nivel** se emparejan | Factory Method (`Gold/BlackPaymentCreator`) |
| **Traducir** `pay()` al método de `Secure` | Adapter (`SecureAdapter`) |
| Ejecutar el pago | Adaptee (`GoldCreditCard` / `BlackCreditCard`) |
| Usar el resultado sin conocer los detalles | Cliente (`EjemploAdapter`) |

## 5. Detalles importantes

- **Composición, no herencia:** `SecureAdapter` *tiene* un `Secure`; no hereda de él (adaptador de objetos).
- **`Consumer<Secure> operation`:** guarda **qué método** de `Secure` invocar. Un solo adaptador sirve para los dos niveles.
- **`Secure::payWithSecureLevelZ`** es una referencia a método (Java 8) equivalente a `s -> s.payWithSecureLevelZ()`.
- **Protección contra emparejamientos incorrectos:** si el cliente armara `new SecureAdapter(new GoldCreditCard(), Secure::payWithSecureLevelA)`, compilaría pero no haría nada (el método de Gold está vacío). Al esconder esa pareja en los creadores, el cliente no puede equivocarse.
- **Método plantilla `final`:** `PaymentCreator.pay()` no se puede sobrescribir; garantiza que siempre se valide que `createPayment()` no devuelva `null`.
- **Validación temprana:** `Objects.requireNonNull` en el constructor del Adapter y en el creador.
- **Paquetes sin ciclos:** `core` y `legacy` no dependen de nadie, así que se pueden probar y moverse por separado.

## 6. Salida esperada

```
pagando con seguridad baja(Z)
pagando con seguridad alta(A)
```

## 7. Ventajas

- **Reutiliza código existente** sin modificarlo.
- **Responsabilidad única:** la conversión vive en un solo lugar (`SecureAdapter`).
- **Open/Closed:** añadir un nuevo nivel (p. ej. `Platinum`) = una tarjeta nueva y un creador nuevo, sin tocar el cliente.
- **Aísla la dependencia externa:** si cambia `Secure`, solo se toca el Adapter.
- **Con Factory Method**, el cliente no conoce clases concretas ni emparejamientos.

## 8. Desventajas

- **Más clases e indirección** (9 archivos para dos pagos).
- Si **se puede modificar** la interfaz original, a veces es más simple cambiarla directamente.
- Los métodos vacíos de `Secure` (uno por tarjeta) son un **olor de diseño** (Segregación de Interfaces); el Adapter lo oculta, no lo arregla.
- Con el Factory Method, cada combinación nueva exige **otro ConcreteCreator** (se puede reducir con una fábrica con `enum` si hay muchas).

## 9. Diferencias con patrones parecidos

| Patrón | Diferencia |
|---|---|
| **Decorator** | Mantiene la misma interfaz y añade comportamiento. Adapter **cambia** la interfaz. |
| **Facade** | Simplifica un subsistema entero con una interfaz nueva. Adapter hace compatible **una** interfaz. |
| **Proxy** | Misma interfaz; controla el acceso. |
| **Bridge** | Se diseña por adelantado para separar abstracción e implementación. Adapter se aplica cuando ya hay incompatibilidad. |
| **Factory Method** | Decide **qué crear**. Aquí crea el Adapter; no lo reemplaza. |
| **Strategy** | El `Consumer<Secure>` se parece a una estrategia, pero aquí su fin es **traducir**, no elegir un algoritmo. |

## 10. Variaciones por versión de Java

| Versión | Qué cambia |
|---|---|
| **Java 8** | Lo del ejercicio: referencias a método, `Consumer`, `Payment` como interfaz funcional (se puede implementar con lambda). |
| **Java 9+** | `module-info.java` rechaza dependencias circulares entre módulos (otro motivo para separar `core`/`factory`). |
| **Java 14+** | `switch` con flechas para una fábrica por tipo (`case GOLD -> ...`). |
| **Java 16+** | `record` para datos del pago; `sealed` (17+) para limitar los tipos de creador. |

Ejemplo Java 8 (Payment como lambda, sin adaptador, para un caso sin seguridad):

```java
Payment classic = () -> System.out.println("pago sin seguridad");
classic.pay();
```

## 11. Mejoras "Senior"

- **Elegir por `enum`** (`CardType.GOLD`) en una única fábrica en lugar de una subclase de creador por tipo, cuando haya muchos tipos.
- **Interfaces segregadas:** si pudieras rediseñar `Secure`, una interfaz por nivel (`SecureLevelA`, `SecureLevelZ`).
- **Excepciones explícitas:** que el método no soportado lance `UnsupportedOperationException` en lugar de quedar vacío, para detectar errores al probar.
- **Reutilizar objetos** si no tienen estado (hoy se crea tarjeta + adaptador en cada `pay()`).
- **Arquitectura hexagonal:** `Payment` sería el **puerto** (en `core`) y `SecureAdapter` un **adaptador de salida** (infraestructura) que conecta con el proveedor externo.
- **Inyección de dependencias:** que el contenedor (Spring, etc.) entregue el creador; el cliente no hace `new`.

## 12. Dónde aparece en proyectos reales

- `Arrays.asList(...)` (arreglo → `List`), `InputStreamReader` (bytes → caracteres).
- Integración con **pasarelas de pago** externas con APIs distintas.
- Conectar **librerías legadas** a interfaces del dominio.
- En arquitectura hexagonal, los **adaptadores** entre puertos y tecnologías concretas.

## 13. Orden sugerido para documentar en el Word

`Payment` → `Secure` → `GoldCreditCard` → `BlackCreditCard` → `SecureAdapter` → `PaymentCreator` → `GoldPaymentCreator` → `BlackPaymentCreator` → `EjemploAdapter`.

Cada captura depende solo de las anteriores.
