package org.lchavez.patrones.creational.simpleFactory.tipos;

// NOTESE! El enum sigue creciendo con cada tipo nuevo; es una modificación mínima, sin lógica.
public enum TypePayment{
    CARD, CREDIT_CARD, GOOGLEPAY,
    // NOTESE! PAYPAL no está registrado a propósito: sirve para probar el flujo de error de la fábrica.
    PAYPAL
}
