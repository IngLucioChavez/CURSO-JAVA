package org.lchavez.patrones.behavior.strategy.strategies;

import org.lchavez.patrones.behavior.strategy.core.StrategyTextFormatter;
import java.util.Locale;

public class CapitalizeTextFormatter implements StrategyTextFormatter {
    //-- ConcreteStrategy: primera letra en mayúscula y el resto en minúscula.
    //-> pruEbA de paTRón sTrAtEgy => Prueba de patrón strategy
    @Override
    public String format(String text) {
        // NOTESE! con texto vacío, substring(0,1) lanzaría StringIndexOutOfBoundsException:
        //-- por eso se devuelve el texto tal cual si tras trim() no queda nada.
        String t = text.trim();
        //-- Locale.ROOT: evita problemas de idioma (por ejemplo la i en turco).
        //-- Conserva los espacios internos: "hola   mundo" => "Hola   mundo".
        if( t.isEmpty() )
            return t;

        return t.substring(0,1).toUpperCase(Locale.ROOT).concat(t.substring(1).toLowerCase(Locale.ROOT));
    }
}
