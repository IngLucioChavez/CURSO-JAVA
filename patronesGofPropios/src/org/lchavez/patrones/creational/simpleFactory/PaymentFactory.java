package org.lchavez.patrones.creational.simpleFactory;

import org.lchavez.patrones.creational.simpleFactory.exceptions.PaymentFactoryException;
import org.lchavez.patrones.creational.simpleFactory.interfaces.Payment;
import org.lchavez.patrones.creational.simpleFactory.tipos.TypePayment;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/*
 * Simple Factory con registro: la fábrica solo busca y crea; no conoce las clases concretas.
 * Los métodos de pago se registran desde fuera (PaymentFactoryConfig), por eso la fábrica no cambia al extender.
 */
public class PaymentFactory {

    //-- Registro: tipo de pago -> cómo crear su implementación (Supplier = "receta" de creación)
    //- EnumMap: el argumento TypePayment.class fija el tipo de las CLAVES (solo acepta constantes de ese enum).
    //-- Es más compacto y rápido que HashMap, porque internamente usa un arreglo indexado por ordinal, y no admite claves null.
    private final Map<TypePayment, Supplier<Payment>> registro = new EnumMap<>(TypePayment.class);

    // NOTESE! register falla si el tipo ya existe: evita sobrescribir un método de pago sin darse cuenta.
    //-- Este error ocurre al ARMAR la fábrica (inicio del programa); el de buildPayment ocurre al USARLA.
    // NOTESE! register no es seguro para hilos (EnumMap no sincroniza): registrar todo al inicio y solo leer después.
    public PaymentFactory register(TypePayment tipo, Supplier<Payment> creador) {
        //- fail-fast: requireNonNull falla de inmediato con NullPointerException y un mensaje claro,
        //- en vez de fallar más adelante.
        Objects.requireNonNull(tipo, "tipo no puede ser null");
        Objects.requireNonNull(creador, "creador no puede ser null");
        //- puIfAbsent() agrega si la llave no existe en caso contrario retorna el valor asociado con la llave
        if( registro.putIfAbsent(tipo,creador) != null )
            throw new PaymentFactoryException(String.format("ya existe un método de pago con el valor [%s]",tipo));
        return this; // permite encadenar register(...).register(...)
    }

    /*
     * Tipos de excepción:
     * - extends Exception (comprobada): el compilador obliga a manejarla (try/catch) o declararla (throws).
     *   Se usa en condiciones previsibles que el llamador puede recuperar (ej: archivo no encontrado).
     * - extends RuntimeException (no comprobada): el compilador no obliga a manejarla.
     *   Se usa en errores del programador (configuración incorrecta, argumento inválido).
     * NOTESE! Ambas se lanzan en tiempo de ejecución; cambia si el compilador obliga a manejarlas.
     *-- Aquí se lanza al llamar buildPayment con un tipo no registrado, no al iniciar el proyecto.
     */
    // NOTESE! Este método no cambia al agregar un método de pago nuevo (cerrado a modificación)
    public Payment buildPayment(TypePayment tipo) throws PaymentFactoryException {
        Objects.requireNonNull(tipo, "tipo no puede ser null");
        Supplier<Payment> creador = registro.get(tipo);
        if (creador == null) {
            throw new PaymentFactoryException("Tipo de pago no soportado: " + tipo);
        }
        return creador.get();
    }

}
