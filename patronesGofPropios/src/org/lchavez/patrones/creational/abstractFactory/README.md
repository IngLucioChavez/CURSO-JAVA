# Abstract Factory — Redes de pago (Visa / MasterCard)

Ejercicio del patrón GoF **Abstract Factory**. Una fábrica por red de pago crea **toda la familia** de objetos de esa red: tarjeta, crédito y débito.

---

## 1. ¿Qué había antes? (Simple Factory)

```java
AbstractFactory<T> { T create(String type); }   // recibe un texto
FactoryProvider.getFactory("CARD");              // "fábrica de fábricas" con if/else
(Card) factory.create("VISA");                   // cast inseguro, puede devolver null
```

Problemas:

- Se decide **con un texto** y `if/else`: agregar una red obliga a editar código existente (rompe Open/Closed).
- Devuelve `null` y obliga a hacer **casts** inseguros.
- No hay **familia**: Visa y MasterCard no están agrupadas, solo son textos sueltos.
- Carpeta por tipo (`interfaces/`) en vez de por funcionalidad.

> Simple Factory es un *idiom*, no un patrón GoF.

---

## 2. ¿Cómo quedó?

```
abstractFactory/
├── EjemploAbstractFactory.java     // main + resolveRed (único Simple Factory, en el borde)
├── core/                           // contratos; todo apunta aquí
│   ├── PaymentNetworkFactory       // Abstract Factory
│   ├── Card, PaymentMethod         // Abstract Products
│   └── CheckoutService             // Cliente
├── visa/                           // familia Visa
│   ├── VisaFactory                 // Concrete Factory (pública)
│   └── VisaCard, VisaCredit, VisaDebit   // Concrete Products (package-private)
├── mastercard/                     // familia MasterCard (igual que visa/)
├── exceptions/RedNoExistenteException
└── documentation/                  // diagrama de clases
```

| Rol GoF | Clase |
|---|---|
| Abstract Factory | `PaymentNetworkFactory` |
| Factory Method | `createCard()`, `createCredit()`, `createDebit()` |
| Concrete Factory | `VisaFactory`, `MasterCardFactory` |
| Abstract Product | `Card`, `PaymentMethod` |
| Concrete Product | `VisaCard`, `VisaCredit`, ... |
| Client | `CheckoutService` |

---

## 3. Pasos para migrar

**Paso 1 — Definir los productos abstractos** en `core/`: `Card` y `PaymentMethod`.

**Paso 2 — Definir la Abstract Factory** en `core/`, con **un método por producto** (sin `String` ni `null`):

```java
public interface PaymentNetworkFactory {
    Card createCard();              //-- Factory Method
    PaymentMethod createCredit();   //-- Factory Method
    PaymentMethod createDebit();    //-- Factory Method
}
```

**Paso 3 — Crear un paquete por familia** (`visa/`, `mastercard/`) con sus productos concretos. Hazlos **package-private** para que solo su fábrica pueda hacer `new`.

**Paso 4 — Crear la Concrete Factory** de cada familia. Cada `createX()` decide qué producto devuelve:

```java
public class VisaFactory implements PaymentNetworkFactory {
    @Override public Card createCard() { return new VisaCard(); }
    // createCredit(), createDebit() igual
}
```

**Paso 5 — Hacer que el cliente reciba la fábrica** (composición), sin conocer la red:

```java
public CheckoutService(PaymentNetworkFactory red) {
    this.red = Objects.requireNonNull(red, "red nula");
}
```

**Paso 6 — Eliminar lo obsoleto:** `FactoryProvider`, `CardFactory`, `PaymentMethodFactory`, `Visa`, `MasterCard`, `Credit`, `Debit`, `interfaces/AbstractFactory`.

**Paso 7 — Resolver la red en el borde** (el main). Un `Map` reemplaza al `if/else`:

```java
private static final Map<String, Supplier<PaymentNetworkFactory>> REDES = Map.of(
        "VISA", VisaFactory::new,
        "MASTERCARD", MasterCardFactory::new);
```

Agregar una red nueva = **un paquete nuevo + una línea en `REDES`**. No se toca nada más.

---

## 4. ¿Sigue habiendo un Simple Factory?

Sí, **uno solo y en el borde**: `REDES` + `resolveRed(String)` traduce un texto (configuración) a una fábrica. El patrón en sí vive en `core/` + las fábricas concretas.

Para quitarlo del todo, **inyecta la fábrica directamente** (sin texto):

```java
CheckoutService visa = new CheckoutService(new VisaFactory());
```

En proyectos reales eso lo hace el *composition root* o un contenedor DI (por ejemplo, Spring con `@Profile` o `@ConditionalOnProperty`).

---

## 5. Factory Method vs Abstract Factory

| | Factory Method | Abstract Factory |
|---|---|---|
| Crea | **un** producto | una **familia** de productos |
| Mecanismo | herencia (subclase decide) | composición (se pasa la fábrica) |
| Agregar variante | nueva subclase | nueva fábrica + productos (nuevo paquete) |
| Agregar tipo de producto | — | cambia la interfaz **y todas** las fábricas |

---

## 6. Notas de versión de Java

| Característica | Java 8 | Java 9+ |
|---|---|---|
| `Map.of(...)` | bloque `static` + `HashMap` + `Collections.unmodifiableMap` | `Map.of` (9+) |
| `"...".formatted(x)` | `String.format("...", x)` | `formatted` (15+) |
| `@Serial` | no existe | 14+ |

`toUpperCase(Locale.ROOT)` evita problemas de idioma (ej.: la `i` en turco).

---

## 7. Lecciones

- Si decides con un `String` y `if/else`, es **Simple Factory**.
- Si una interfaz agrupa **varios** `createX()`, es **Abstract Factory**; cada `createX()` es un **Factory Method**.
- Un cliente que depende solo de interfaces no cambia al agregar una red.
- Un error de configuración (red inexistente) puede ser una excepción **no comprobada**.
- `getCardNumber()` aquí es dato falso; en producción se **enmascara** (PCI).

---

## 8. Salida esperada

```
VISA 0000 0000 0000 1234 -> CREDIT VISA
VISA 0000 0000 0000 1234 -> DEBIT VISA
MASTERCARD 0000 0000 0000 1459 -> MASTERCARD DEBIT
MASTERCARD 0000 0000 0000 1459 -> MASTERCARD CREDIT
```
