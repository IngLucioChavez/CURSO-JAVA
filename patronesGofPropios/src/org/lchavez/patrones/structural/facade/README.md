# Patrón Facade (GoF – Estructural)

## 1. ¿Qué es?

**Facade** ofrece una **interfaz simple y unificada** para un conjunto de clases o subsistemas complejos. El cliente habla con una sola clase (la fachada) y esta coordina por dentro a todas las demás.

> Analogía: la recepción de un hotel. Pides "quiero cenar y que suban mis maletas" y la recepción coordina cocina, botones y limpieza. Tú no hablas con cada área.

## 2. Qué problema resuelve este ejercicio

Comprar un producto exige tres pasos, en un orden concreto, sobre tres servicios distintos:

1. **Inventario:** comprobar que hay stock y reservarlo.
2. **Pago:** cobrar.
3. **Envío:** programar la entrega.

Sin fachada, el cliente tendría que conocer las tres clases, el orden correcto y la condición de stock:

```java
if (inventory.hasStock("AA1")) {
    inventory.reserve("AA1");
    payment.charge(5463.23);
    shipping.schedule("AA1");
}
```

Con la fachada, el cliente hace una sola llamada:

```java
order.buy("AA1", 5463.23);
```

## 3. Participantes

| Rol | Clase | Paquete | Responsabilidad |
|---|---|---|---|
| **Facade** | `OrderFacade` | `facade` | Expone `buy(...)`; valida la entrada y coordina el subsistema |
| **Subsistema** | `InventoryService` | `subsystem` | Comprobar y reservar stock |
| **Subsistema** | `PaymentService` | `subsystem` | Cobrar |
| **Subsistema** | `ShippingService` | `subsystem` | Programar el envío |
| **Cliente** | `EjemploFacade` | raíz | Usa solo `OrderFacade` |

### Estructura de carpetas

```
structural/facade/
├── subsystem/
│   ├── InventoryService.java
│   ├── PaymentService.java
│   └── ShippingService.java
├── facade/
│   └── OrderFacade.java
├── EjemploFacade.java
└── README.md
```

Dirección de las dependencias: `EjemploFacade → facade → subsystem`. **El subsistema no conoce a la fachada.**

## 4. Cómo opera

```
EjemploFacade (cliente)
      │  order.buy("AA1", 5463.23)
      ▼
OrderFacade.buy()
      │  1) valida la entrada (clave y precio)
      │  2) inventory.hasStock(clave)   → si no hay stock: IllegalStateException
      │  3) inventory.reserve(clave)
      │  4) payment.charge(price)
      │  5) shipping.schedule(clave)
      ▼
(los tres servicios hacen su trabajo sin saber que existe la fachada)
```

**Paso a paso:**

1. El cliente crea la fachada inyectándole los tres servicios (o se los entrega un contenedor de dependencias).
2. Llama a `buy(clave, price)`.
3. La fachada **valida** la entrada: clave no nula ni vacía, precio mayor que cero y finito.
4. **Comprueba el stock.** Si no hay, lanza `IllegalStateException` y no se cobra nada.
5. Ejecuta **reservar → cobrar → enviar**, en ese orden.
6. El cliente no conoce el orden, ni las clases del subsistema, ni las condiciones.

## 5. Salida esperada

```
[Inventario] reservando producto [AA1]...
[Pago] pagando $5,463.23...
[Envío] enviando producto [AA1]...

===========

sin stock del producto con clave [AA10]
```

`AA10` está fijado en `InventoryService.hasStock` como un producto sin stock, para ver la rama de error.

## 6. Detalles importantes

- **La fachada no añade lógica de negocio nueva:** solo coordina y delega. Las reglas pertenecen al subsistema.
- **Orden del flujo:** reservar → cobrar → enviar. Cobrar antes de reservar sería peligroso: si la reserva falla, ya cobraste.
- **Inyección por constructor** con `Objects.requireNonNull`: se puede sustituir cualquier servicio (por ejemplo, por uno de prueba) y falla pronto si falta alguno.
- **Validación de entrada:** `!(price > 0)` rechaza cero, negativos y `NaN`; `Double.isInfinite` rechaza infinitos. Un simple `price <= 0` dejaría pasar `NaN`.
- **`Locale.ROOT` en los formatos:** `%,.2f` depende del idioma del sistema; con `de-DE` imprimiría `5.463,23`. `Locale.ROOT` lo hace estable.
- **El subsistema sigue accesible:** la fachada no lo oculta por completo; quien necesite más control puede usar las clases directamente.
- **Un solo punto de cambio:** si el flujo cambia (por ejemplo, añadir una notificación), se modifica `OrderFacade` y el cliente no se entera.

## 7. Ventajas

- **Reduce el acoplamiento** del cliente con el subsistema (1 dependencia en vez de 3).
- **Simplifica el uso:** una llamada en vez de varias.
- **Centraliza el flujo:** el orden y las validaciones viven en un solo lugar.
- **Facilita las pruebas** al poder inyectar subsistemas falsos.
- **Permite evolucionar el subsistema** sin tocar a los clientes.

## 8. Desventajas

- Puede convertirse en una **"clase Dios"** que acumula demasiadas responsabilidades.
- **Añade una capa** que puede ser innecesaria si el subsistema ya es simple.
- Si el cliente necesita comportamientos que la fachada no expone, **termina saltándosela** y vuelve el acoplamiento.
- **No resuelve los fallos parciales:** si `charge` o `schedule` fallan después de `reserve`, el stock queda reservado (ver mejoras).

## 9. Diferencias con patrones parecidos

| Patrón | Diferencia |
|---|---|
| **Adapter** | Cambia **una** interfaz para hacerla compatible. Facade **simplifica varias** y crea una interfaz nueva. |
| **Command (MacroCommand)** | También ejecuta varios pasos con una llamada, pero convierte la acción en un objeto que se puede guardar, encolar, deshacer y rehacer. Facade solo simplifica el acceso. |
| **Mediator** | Los objetos se comunican entre sí a través de él (bidireccional). En Facade, el subsistema no conoce a la fachada. |
| **Proxy** | Misma interfaz que el objeto real; controla el acceso. Facade expone una interfaz distinta y más simple. |
| **Abstract Factory** | Puede combinarse con Facade para ocultar cómo se crean las clases del subsistema. |

## 10. Variaciones por versión de Java

| Versión | Qué cambia |
|---|---|
| **Java 8** | Lo del ejercicio: `String.format(Locale.ROOT, ...)` y `Objects.requireNonNull`. |
| **Java 9+** | Módulos (`module-info.java`): se puede **exportar solo el paquete `facade`** y ocultar `subsystem`, el uso ideal del patrón. |
| **Java 15+** | `"...".formatted(x)` sustituye a `String.format`; no aplica el `Locale`, ojo con `%,.2f`. |
| **Java 16+** | `record OrderRequest(String clave, double price) {}` como entrada de `buy`. |
| **Java 17+** | `sealed` para limitar los tipos de fachada o de resultado. |

Ejemplo con `module-info.java` (Java 9+):

```java
module patrones.facade {
    exports org.lchavez.patrones.structural.facade.facade;   // solo la fachada es pública
    // el paquete subsystem no se exporta: queda oculto fuera del módulo
}
```

## 11. Mejoras "Senior"

- **Dinero con `BigDecimal`:** `double` produce errores de redondeo (por ejemplo, `0.1 + 0.2`).
- **Compensaciones / Saga:** si falla `charge` o `schedule` después de `reserve`, liberar la reserva o reembolsar. Se puede apoyar en **Command** (cada paso con su `undo()`).
- **Resultado en vez de excepciones** para casos esperables (sin stock): un `OrderResult` con estado y motivo.
- **Interfaces para los servicios** (`InventoryPort`, `PaymentPort`, `ShippingPort`), de modo que la fachada dependa de abstracciones y se puedan sustituir por pruebas o por otros proveedores (arquitectura hexagonal).
- **Atomicidad real:** una transacción de base de datos o un patrón *Outbox* para que reservar y cobrar no queden a medias.
- **Idempotencia:** que repetir `buy` con el mismo identificador de pedido no cobre dos veces (clave de idempotencia).
- **Fachadas por caso de uso** (`OrderFacade`, `RefundFacade`) en vez de una única que crezca sin límite.
- **Logs y métricas** en la fachada, que es el punto de entrada natural.

## 12. Complejidad

| Operación | Tiempo | Espacio |
|---|---|---|
| `buy(...)` | O(1): tres llamadas fijas más una validación | O(1) |

## 13. Dónde aparece en proyectos reales

- **Servicios de aplicación** (`PedidoService.comprar(...)`) que coordinan varios repositorios y servicios del dominio.
- Un **controlador** que llama a un servicio, y este a varios repositorios.
- Clientes de alto nivel de librerías: `JdbcTemplate`, `HttpClient`, `EntityManager`.
- Los **casos de uso** de arquitecturas hexagonal y por capas.
- Integración con varios proveedores (pagos, envíos, notificaciones) detrás de una sola API interna.

## 14. Orden sugerido para documentar en el Word

`InventoryService` → `PaymentService` → `ShippingService` → `OrderFacade` → `EjemploFacade`.

Cada captura depende solo de las anteriores: el subsistema primero, luego la fachada que lo usa y al final el cliente.
