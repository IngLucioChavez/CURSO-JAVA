package org.lchavez.patrones.creational.factoryMethod;

import org.lchavez.patrones.creational.factoryMethod.core.PaymentCreator;
import org.lchavez.patrones.creational.factoryMethod.paypal.PaypalPaymentCreator;
/*
 * Factory Method (GoF): el Creator define un método abstracto que crea el producto y una operación
 * común que lo usa. Las subclases deciden QUÉ producto crear; el Creator no conoce las clases concretas.
 */
// NOTESE! Agregar un método de pago nuevo = crear un paquete con 2 clases, sin tocar nada existente(Open/Closed);
//-- donde los productos son package-private(default).
//-- A diferencia del Simple Factory, aquí no hay enum, registro ni parámetro de selección.
// NOTESE! En el Simple Factory se elegía por PARÁMETRO; aquí se elige por SUBCLASE.
//-- Java 8: funciona desde Java 1.0 (herencia). Con lambdas se puede reducir a una clase con Supplier<Payment>,
//-- pero eso vuelve a ser el enfoque de registro del Simple Factory.
// NOTESE! También hay un costo real: una clase creadora por cada producto.
//-- Si los creadores no tienen lógica propia, el Simple Factory con registro es más económico.
//-- Factory Method se justifica cuando hay flujo común o cuando cada creador necesita su propia configuración o dependencias.
public class EjemploFactoryMethod {
    public static void main(String[] args) {
        /*
         * DIFERENCIAS: Simple Factory vs Factory Method (mismo dominio de pagos)
         * - Selección:       Simple Factory -> un PARÁMETRO (TypePayment) que la fábrica interpreta.
         *                    Factory Method -> una SUBCLASE (PaypalPaymentCreator) que elige el cliente.
         * - Quién crea:      Simple Factory -> una sola clase (PaymentFactory) conoce cómo crear todo.
         *                    Factory Method -> cada Creator concreto crea únicamente su producto.
         * - Estructura:      Simple Factory -> 1 fábrica + enum + registro.
         *                    Factory Method -> Creator abstracto + un Creator concreto por producto.
         * - Agregar un tipo: Simple Factory -> clase + constante en el enum + línea register(...).
         *                    Factory Method -> 2 clases nuevas (producto + creador), sin tocar nada existente.
         * - Lógica común:    Simple Factory -> no tiene dónde vivir (la fábrica solo crea).
         *                    Factory Method -> vive en el Creator (processPayment) y usa el producto sin conocerlo.
         * - Tipo externo:    Simple Factory -> natural (se recibe "CARD" y se pasa a la fábrica).
         *                    Factory Method -> hay que traducir el dato a un Creator (mapa o switch por fuera).
         * - Estatus:         Simple Factory -> idioma de programación, no es patrón GoF.
         *                    Factory Method -> patrón GoF.
         */
        // NOTESE! En el Simple Factory el main pedía el pago por parámetro: fabrica.buildPayment(TypePayment.PAYPAL).
        //-- Aquí el main elige la subclase (new PaypalPaymentCreator()) y esa subclase decide qué producto crear.
        // NOTESE! Se programa contra PaymentCreator (abstracción); solo aquí se decide la subclase concreta.
        PaymentCreator pago = new PaypalPaymentCreator();
        pago.processPayment();
        //-> Iniciando proceso de pago...
        //-> pagando con paypal
        //-> Finalizando proceso de pago...

    }
}
