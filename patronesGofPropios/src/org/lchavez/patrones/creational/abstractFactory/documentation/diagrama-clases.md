# Abstract Factory: diagrama de clases (diseño objetivo)

Ejercicio de la red de pago (Visa / MasterCard). Cada fábrica crea una **familia** de productos relacionados:
una tarjeta y sus dos métodos de pago. Java 8.

> Este diagrama muestra el diseño al que se quiere llegar, no el estado anterior del ejercicio
> (que usaba un Simple Factory con `AbstractFactory<T>` y `FactoryProvider`).

## Estructura de carpetas

```
abstractFactory/
├── EjemploAbstractFactory.java      main (aquí se elige la fábrica)
├── core/                            Card, PaymentMethod, PaymentNetworkFactory, CheckoutService
├── visa/                            VisaFactory (public) + VisaCard, VisaCredit, VisaDebit (package-private)
├── mastercard/                      MasterCardFactory (public) + MasterCardCard, MasterCardCredit, MasterCardDebit
└── exceptions/                      RedNoSoportadaException
```

## Diagrama

```mermaid
classDiagram
direction TB
namespace core {
  class PaymentNetworkFactory {
    <<interface>>
    +createCard() Card
    +createCredit() PaymentMethod
    +createDebit() PaymentMethod
  }
  class Card {
    <<interface>>
    +getType() String
    +getCardNumber() String
  }
  class PaymentMethod {
    <<interface>>
    +doPayment() String
  }
  class CheckoutService {
    -PaymentNetworkFactory red
    +pagarConCredito() String
    +pagarConDebito() String
  }
}
namespace visa {
  class VisaFactory
  class VisaCard {
    <<package-private>>
  }
  class VisaCredit {
    <<package-private>>
  }
  class VisaDebit {
    <<package-private>>
  }
}
namespace mastercard {
  class MasterCardFactory
  class MasterCardCard {
    <<package-private>>
  }
  class MasterCardCredit {
    <<package-private>>
  }
  class MasterCardDebit {
    <<package-private>>
  }
}
namespace exceptions {
  class RedNoSoportadaException
}
class EjemploAbstractFactory {
  -REDES Map
  +main(String[] args)$ void
  -resolverRed(String red)$ PaymentNetworkFactory
}
PaymentNetworkFactory ..> Card : crea
PaymentNetworkFactory ..> PaymentMethod : crea
CheckoutService --> PaymentNetworkFactory : usa
PaymentNetworkFactory <|.. VisaFactory
PaymentNetworkFactory <|.. MasterCardFactory
VisaFactory ..> VisaCard : crea
VisaFactory ..> VisaCredit : crea
VisaFactory ..> VisaDebit : crea
MasterCardFactory ..> MasterCardCard : crea
MasterCardFactory ..> MasterCardCredit : crea
MasterCardFactory ..> MasterCardDebit : crea
Card <|.. VisaCard
PaymentMethod <|.. VisaCredit
PaymentMethod <|.. VisaDebit
Card <|.. MasterCardCard
PaymentMethod <|.. MasterCardCredit
PaymentMethod <|.. MasterCardDebit
EjemploAbstractFactory ..> CheckoutService : crea
EjemploAbstractFactory ..> VisaFactory : registra
EjemploAbstractFactory ..> MasterCardFactory : registra
EjemploAbstractFactory ..> RedNoSoportadaException : lanza
```

## Cómo leerlo

| Notación | Significado |
|---|---|
| Recuadro grande (`namespace`) | Paquete (carpeta) |
| `<|..` | Implementa una interfaz |
| `..>` con "crea" | Quién instancia a quién |
| `-->` con "usa" | Dependencia del cliente hacia una interfaz |
| `<<package-private>>` | Clase sin `public`: solo su fábrica (mismo paquete) la instancia |

## Roles del patrón

| Rol GoF | Clase |
|---|---|
| Abstract Factory | `PaymentNetworkFactory` |
| Concrete Factory | `VisaFactory`, `MasterCardFactory` |
| Abstract Product | `Card`, `PaymentMethod` |
| Concrete Product | `VisaCard`, `VisaCredit`, `VisaDebit`, `MasterCardCard`, `MasterCardCredit`, `MasterCardDebit` |
| Cliente | `CheckoutService` |
| Factory Method | Cada `createCard()`, `createCredit()` y `createDebit()`: la fábrica concreta decide qué producto crea |

## Ideas clave

- Todas las flechas entre paquetes van hacia `core/` o salen del main: `core/` no conoce `visa/` ni `mastercard/`.
- `CheckoutService` solo conoce interfaces; no sabe si la red es Visa o MasterCard.
- El mapa del main (`REDES`) es un Simple Factory (idioma) en el borde: solo traduce un texto a la fábrica.
- Agregar una red nueva (por ejemplo `amex/`) es un paquete nuevo más una línea en el main; no se edita ningún otro archivo.
- Costo: agregar un nuevo **tipo** de producto a la familia (por ejemplo `createWallet()`) obliga a editar la interfaz y todas las fábricas.
