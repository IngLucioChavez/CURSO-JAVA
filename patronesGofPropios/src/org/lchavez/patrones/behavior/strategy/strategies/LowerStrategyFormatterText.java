package org.lchavez.patrones.behavior.strategy.strategies;

import org.lchavez.patrones.behavior.strategy.core.StrategyTextFormatter;
import java.util.Locale;
//-- ConcreteStrategy: todo en minúsculas, sin espacios en los extremos.
//-> pruEbA de paTRón sTrAtEgy => prueba de patrón strategy
public class LowerStrategyFormatterText implements StrategyTextFormatter {
    @Override
    public String format(String text) {
        //-- Locale.ROOT: el resultado no depende del idioma de la máquina.
        return text.trim().toLowerCase(Locale.ROOT);
    }
}
