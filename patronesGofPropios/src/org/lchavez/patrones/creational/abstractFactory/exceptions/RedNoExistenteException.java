package org.lchavez.patrones.creational.abstractFactory.exceptions;

//-- No comprobada: la red llega de configuración; si es inválida es un error de configuración, no del flujo normal.
public class RedNoExistenteException extends RuntimeException {
    //-- serialVersionUID: la clase es Serializable por herencia de Throwable.
    private static final long serialVersionUID = 1L;

    public RedNoExistenteException(String message) {
        super(message);
    }
    public RedNoExistenteException(String message, Throwable causa) {
        super(message,causa);
    }
}
