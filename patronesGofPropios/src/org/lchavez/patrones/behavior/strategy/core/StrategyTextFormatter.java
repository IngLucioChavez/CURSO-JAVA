package org.lchavez.patrones.behavior.strategy.core;
//-- Strategy: contrato común de los algoritmos de formato de texto.
//-- Java 8: un solo método = interfaz funcional (admite lambda y referencia a método).
public interface StrategyTextFormatter {
    String format(String text);
}
