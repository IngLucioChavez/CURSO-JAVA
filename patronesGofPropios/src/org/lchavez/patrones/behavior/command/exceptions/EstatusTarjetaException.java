package org.lchavez.patrones.behavior.command.exceptions;

public class TarjetaInactivaException extends RuntimeException {
  public TarjetaInactivaException(String message) {
    super(message);
  }
}
