package org.lchavez.patrones.creational.abstractFactory.core;

//-- Abstract Factory: una fábrica por red de pago; cada una crea TODA su familia de productos.
// NOTESE! Costo del patrón:
//-- Nueva red = nuevo paquete + una línea en REDES.
//-- Nuevo tipo de producto (ej. createWallet) = cambia esta interfaz y TODAS las fábricas.
public interface PaymentNetworkFactory {
    Card createCard(); //-- Factory Method: la fábrica concreta decide qué tarjeta crea
    PaymentMethod createCredit(); //-- Factory Method
    PaymentMethod createDebit(); //-- Factory Method
}
