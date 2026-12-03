package org.lchavez.patrones.creational.ejercicioFactoryMethod.utilities;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

//-- Utilidades: solo métodos estáticos.
public final class Utilities {

    //-- Llaves cuyo valor se enmascara al imprimir.
    private static final Set<String> SECRETOS = new HashSet<>(Arrays.asList("API_KEY", "TOKEN"));

    //-> una línea "llave : valor" por entrada
    public static <S,O> String convertirMapAString(Map<S,O> mapa){
        //- entrySet() recorre cada Map.Entry directamente
        return mapa.entrySet()
                .stream()
                .map(e->String.format("%s : %s\n",
                        e.getKey(),
                        SECRETOS.contains(e.getKey().toString()) ? enmascarar(String.valueOf(e.getValue())) : e.getValue()))
                .reduce("", String::concat);
    }

    //-- Enmascara el secreto: muestra solo los últimos 2 caracteres.
    public static String enmascarar(String valor){
        if (valor == null || valor.length() <= 4) return "****";
        return "****" + valor.substring(valor.length() - 2);
    }

}
