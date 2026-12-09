package org.lchavez.patrones.behavior.strategy;

import org.lchavez.patrones.behavior.strategy.strategies.CapitalLetterWordByWordStrategyFormatterText;
import org.lchavez.patrones.behavior.strategy.core.TextProcessor;
import java.util.Locale;

public class EjemploStrategy {
    public static void main(String[] args) {
        //-- Texto con mayúsculas y minúsculas mezcladas para ver el efecto de cada estrategia.
        String texto = "pruEbA de paTRón sTrAtEgy";
        //-- Strategy como lambda: el contexto no sabe si es una clase o una expresión.
        //TextProcessor contexto = new TextProcessor(new CapitalizeTextFormatter());
        TextProcessor contexto = new TextProcessor((txt)->{
            String t = txt.trim();
            if( t.isEmpty() )
                return t;

            return t.substring(0,1).toUpperCase(Locale.ROOT).concat(t.substring(1).toLowerCase(Locale.ROOT));
        });
        System.out.println(contexto.applyStrategy(texto));
        //-> Prueba de patrón strategy

        // NOTESE! String::toLowerCase usa el locale de la máquina: con locale turco "TITLE" => "tıtle".
        //-- Para que sea predecible: s -> s.toLowerCase(Locale.ROOT).
        //contexto.setStrategy(new LowerStrategyFormatterText());
        contexto.setStrategy(String::toLowerCase); //- interfaz de Strategy se comporta como una functional interface
        System.out.println(contexto.applyStrategy(texto));
        //-> prueba de patrón strategy

        //-- Strategy como clase: la que tiene lógica propia (aquí, palabra por palabra).
        contexto.setStrategy(new CapitalLetterWordByWordStrategyFormatterText());
        System.out.println(contexto.applyStrategy(texto));
        //-> Prueba De Patrón Strategy
        // NOTESE! el mismo TextProcessor ejecutó tres algoritmos distintos solo cambiando la estrategia.

    }
}
