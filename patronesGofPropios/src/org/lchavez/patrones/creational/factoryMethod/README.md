# Patrón Factory Method (GoF, creacional)

Define un **método abstracto que crea el producto** (el Factory Method) dentro de una clase base, y deja que **las subclases decidan qué producto concreto crear**. La clase base conserva la lógica común y usa el producto sin conocer su clase.

---

## 1. ¿Qué problema resuelve?

Una clase tiene un flujo fijo que necesita un objeto, pero **no debe saber cuál**. Sin el patrón, aparecen los `if/else`:

```java
if (tipo.equals("PAYPAL")) pago = new PaypalPayment();
else if (tipo.equals("GOOGLE")) pago = new GooglePayment();
// ...cada método de pago nuevo obliga a editar este código
```

Con Factory Method, el flujo común no cambia y cada variante vive en su propia subclase.

---

## 2. Estructura del ejercicio

```
factoryMethod/
├── EjemploFactoryMethod.java         // Cliente
├── core/
│   ├── Payment.java                  // Product (interfaz)
│   └── PaymentCreator.java           // Creator: Factory Method + lógica común
├── paypal/
│   ├── PaypalPayment.java            // ConcreteProduct (package-private)
│   └── PaypalPaymentCreator.java     // ConcreteCreator (público)
├── google/        (igual: GooglePayment + GooglePaymentCreator)
├── card/          (igual: CardPayment + CardPaymentCreator)
└── creditcard/    (igual: CreditCardPayment + CreditCardPaymentCreator)
```

| Rol GoF | Clase |
|---|---|
| Product | `Payment` |
| ConcreteProduct | `PaypalPayment`, `GooglePayment`, `CardPayment`, `CreditCardPayment` |
| Creator | `PaymentCreator` |
| Factory Method | `createPayment()` (abstracto y `protected`) |
| ConcreteCreator | `PaypalPaymentCreator`, `GooglePaymentCreator`, ... |
| Client | `EjemploFactoryMethod` |

---

## 3. Cómo funciona

```java
public abstract class PaymentCreator {

    protected abstract Payment createPayment();            //-- Factory Method: lo deciden las subclases

    public final void processPayment() {                   //-- lógica común, no se puede sobrescribir
        Payment pago = Objects.requireNonNull(createPayment(), "createPayment() no puede devolver null");
        System.out.println("Iniciando proceso de pago...");
        pago.doPayment();                                  //-- usa el producto sin saber cuál es
        System.out.println("Finalizando proceso de pago...");
    }
}

public class PaypalPaymentCreator extends PaymentCreator {
    @Override
    protected Payment createPayment() { return new PaypalPayment(); }
}
```

Cliente:

```java
PaymentCreator pago = new PaypalPaymentCreator();   //-- aquí se elige la variante, por SUBCLASE
pago.processPayment();
//-> Iniciando proceso de pago...
//-> pagando con paypal
//-> Finalizando proceso de pago...
```

Decisiones de diseño del ejercicio:

- `createPayment()` es **`protected`**: es un detalle interno, el cliente nunca lo llama.
- `processPayment()` es **`final`**: ninguna subclase puede romper el flujo común.
- Los productos son **package-private**: solo su creador puede hacer `new`.
- Se valida que `createPayment()` no devuelva `null`.

---

## 4. Factory Method vs Simple Factory

| Aspecto | Simple Factory | Factory Method |
|---|---|---|
| Estatus | Idioma de programación, **no** es patrón GoF | Patrón GoF |
| Cómo se elige la variante | Por **parámetro** (`String`, `enum`) | Por **subclase** (`new PaypalPaymentCreator()`) |
| Quién crea | Una sola clase conoce todo | Cada Creator concreto crea solo su producto |
| Mecanismo | `if/else`, `switch` o registro | Herencia y polimorfismo |
| Estructura | 1 fábrica + enum + registro | Creator abstracto + 1 Creator por producto |
| Agregar una variante | Clase + constante en el enum + línea en el registro | 2 clases nuevas, **sin tocar nada existente** |
| Lógica común | No tiene dónde vivir (la fábrica solo crea) | Vive en el Creator (`processPayment`) |
| Entrada externa (texto, JSON) | Natural: se recibe `"CARD"` y se pasa | Hay que traducirla a un Creator (mapa o `switch` por fuera) |
| Open/Closed | Se rompe (se edita la fábrica) | Se respeta |

### ¿Cómo diferenciarlos de un vistazo?

- ¿Hay un **parámetro** (`"PAYPAL"`, enum) que decide qué crear? → **Simple Factory**.
- ¿Hay una **clase abstracta** con un método abstracto de creación que **sobrescriben las subclases**? → **Factory Method**.
- ¿El Creator tiene además un **flujo común** que usa el producto? → casi seguro **Factory Method**.

---

## 5. Ventajas

| Ventaja | Por qué |
|---|---|
| **Open/Closed** | Nueva variante = nuevo paquete con 2 clases; no se toca nada existente. |
| **Desacopla** | El Creator trabaja con `Payment`, no con las clases concretas. |
| **Lógica común en un solo lugar** | `processPayment` se escribe una vez y todos la heredan. |
| **Cada creador es independiente** | Puede tener su propia configuración o dependencias. |
| **Sin `if/else` de selección** | La elección es polimorfismo. |
| **Encapsulación** | Los productos pueden ser package-private. |
| **Responsabilidad única** | Crear un pago y procesar un pago están separados. |

## 6. Desventajas

| Desventaja | Por qué |
|---|---|
| **Más clases** | Una clase creadora por cada producto (en este ejercicio, 4 productos + 4 creadores). |
| **Herencia** | Acopla al Creator con sus subclases y obliga a usar `extends`. |
| **Sobreingeniería** | Si los creadores no tienen lógica propia, un Simple Factory con registro es más económico. |
| **Datos externos** | Si la variante llega por texto o configuración, hace falta un mapa o `switch` aparte (que sería un Simple Factory en el borde). |
| **Más difícil de leer al inicio** | Hay que seguir dos jerarquías paralelas (productos y creadores). |

### ¿Cuándo usarlo?

| Usar Factory Method | Preferir Simple Factory |
|---|---|
| Hay un **flujo común** alrededor del producto | Solo hay que crear, sin lógica asociada |
| Cada creador necesita su propia configuración | Las variantes son muy parecidas |
| Quieres respetar Open/Closed estrictamente | La variante llega como texto de configuración |
| El framework debe permitir que otros extiendan | Pocas variantes y estables |

---

## 7. Versiones de Java

| Característica | Java 8 | Java 9+ |
|---|---|---|
| Factory Method clásico (herencia) | Sí (desde Java 1.0) | Sí |
| Reducirlo con `Supplier<Payment>` y lambdas | Sí | Sí |
| `sealed` para limitar los Creator permitidos | No existe | 17+ |

Con `Supplier<Payment>` (un registro de lambdas) se quitan las clases creadoras, pero eso es el enfoque de **registro del Simple Factory**, no Factory Method clásico.

---

## 8. Mejoras tipo "Senior" (opcionales)

1. **Inyección de dependencias:** cada Creator recibe en su constructor sus dependencias (cliente HTTP, credenciales) en lugar de crearlas dentro.
2. **`sealed class PaymentCreator permits ...`** (Java 17+) para cerrar la lista de variantes.
3. **Traducir la entrada externa en el borde** (un `Map<String, Supplier<PaymentCreator>>` con validación) sin contaminar el Creator.
4. **Hilos:** `Thread.sleep` simula una pasarela; en un caso real, un timeout y una llamada asíncrona.
5. **Idempotencia:** en pagos reales, `processPayment` debe recibir un identificador para evitar cobros duplicados al reintentar.

---

## 9. Salida esperada

```
Iniciando proceso de pago...
pagando con paypal
Finalizando proceso de pago...
```

(Entre la primera y la segunda línea hay una pausa de 1 segundo por el `Thread.sleep`.)
