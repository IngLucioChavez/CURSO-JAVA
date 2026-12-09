package org.lchavez.patrones.behavior.strategy.core;

import java.util.Objects;
//-- Context: usa una estrategia sin saber cuál es; la recibe por composición.
//-- Todas las estrategias se usan a través de esta clase.
public class TextProcessor {

    private StrategyTextFormatter strategyTextFormatter;
    //-- requireNonNull: falla al crear el contexto, no al usarlo.
    public TextProcessor(StrategyTextFormatter strategyTextFormatter) {
        Objects.requireNonNull(strategyTextFormatter,"estrategia nula");
        this.strategyTextFormatter = strategyTextFormatter;
    }
    // NOTESE! el texto nulo se valida UNA vez aquí:
    //-- las estrategias asumen que reciben un texto válido (usadas solas, fallarían con NullPointerException).
    public String applyStrategy(String text){
        if( text == null )
            throw new IllegalArgumentException("texto nulo");
        return strategyTextFormatter.format(text);
    }

    //-- setStrategy: cambia el algoritmo en tiempo de ejecución, sin crear otro contexto.
    //-- No es seguro entre hilos: haría falta volatile o sincronización si se comparte.
    public void setStrategy(StrategyTextFormatter strategyTextFormatter) {
        Objects.requireNonNull(strategyTextFormatter,"estrategia nula");
        this.strategyTextFormatter = strategyTextFormatter;
    }
}
