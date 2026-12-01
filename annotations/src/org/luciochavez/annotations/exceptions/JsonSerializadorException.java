package org.luciochavez.annotations.exceptions;

/*
 * Excepción checked propia del serializador.
 * El constructor con "causa" conserva el error original.
 */
public class JsonSerializadorException extends Exception {
    public JsonSerializadorException(String message) {
        super(message);
    }
    public JsonSerializadorException(String message, Throwable causa) {
        super(message,causa);
    }
}
