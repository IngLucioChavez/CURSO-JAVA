package org.luciochavez.annotations.utils;

import org.luciochavez.annotations.JsonAtributo;
import org.luciochavez.annotations.exceptions.JsonSerializadorException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

public final class JsonSerializador {

    public static <T> String convertirJson(T o) throws JsonSerializadorException {

        if(Objects.isNull(o))
            throw new JsonSerializadorException("ERROR - el objeto es nulo");

        Field[] atributos = o.getClass().getDeclaredFields();

        return Arrays.stream(atributos)
                .filter(campo -> campo.isAnnotationPresent(JsonAtributo.class))
                .map( campo ->{
                    campo.setAccessible(true);

                    String nombreCampoAnotacion = campo.getAnnotation(JsonAtributo.class).nombre();
                    String nombreCampo = nombreCampoAnotacion.isEmpty() ? campo.getName() : nombreCampoAnotacion;

                    try {
                        Object valor = campo.get(o);
                        if( campo.getAnnotation(JsonAtributo.class).capitalizar() && valor instanceof String nuevoValor){
                            nuevoValor = String.valueOf(nuevoValor.charAt(0)).toUpperCase()
                                    .concat(nuevoValor.substring(1).toLowerCase());
                            campo.set(o,nuevoValor);
                        }

                        return "\"%s\":\"%s\"".formatted(nombreCampo,campo.get(o));
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("ERROR - al serializar el JSON: " + e.getMessage());
                    }
                })
                .collect(Collectors.joining(",","{","}"));

    }

}
