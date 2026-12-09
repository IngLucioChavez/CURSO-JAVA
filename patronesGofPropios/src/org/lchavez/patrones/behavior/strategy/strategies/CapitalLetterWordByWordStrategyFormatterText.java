package org.lchavez.patrones.behavior.strategy.strategies;

import org.lchavez.patrones.behavior.strategy.core.StrategyTextFormatter;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
//-- ConcreteStrategy: primera letra de cada palabra en mayúscula.
//-> pruEbA de paTRón sTrAtEgy => Prueba De Patrón Strategy
public class CapitalLetterWordByWordStrategyFormatterText implements StrategyTextFormatter {

    // NOTESE! split("\\s+") produce un token vacío si el texto empieza con espacios:
    //-- por eso se hace trim() antes y se filtran los vacíos en la línea siguiente.
    //-- También colapsa los espacios repetidos: "hola   mundo" => "Hola Mundo".
    @Override
    public String format(String text) {
        return Stream.of(text.trim().split("\\s+"))
                .filter(w->!w.isEmpty())
                .map(t->t.substring(0,1).toUpperCase(Locale.ROOT).concat(t.substring(1).toLowerCase(Locale.ROOT)))
                .collect(Collectors.joining(" "));
    }
}
