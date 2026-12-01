package org.luciochavez.annotations.utils;

import org.luciochavez.annotations.annotations.Init;
import org.luciochavez.annotations.annotations.JsonAtributo;
import org.luciochavez.annotations.exceptions.JsonSerializadorException;
import org.luciochavez.annotations.interfaces.ConsumidorConException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/*
 * Reflection: permite inspeccionar y usar clases, atributos
 * y métodos durante la ejecución.
 *
 * getDeclaredFields() / getDeclaredMethods(): lo declarado en la
 *      clase, incluido lo private; no incluye lo heredado.
 * isAnnotationPresent(): indica si tiene la anotación.
 * getAnnotation():       permite leer sus elementos.
 * setAccessible(true):   omite la comprobación de acceso.
 * Field.get() / set():   lee o modifica el valor en un objeto.
 * Method.invoke():       ejecuta el método sobre un objeto.
 */
public final class JsonSerializador {

    //- ejecuta los métodos del objeto anotados con @Init
    public static void inicializarObjeto(Object o) throws JsonSerializadorException {

        if( Objects.isNull(o) )
            throw new JsonSerializadorException("ERROR - el objeto es nulo en inicialización de objeto");

        Method[] metodos = o.getClass().getDeclaredMethods();

        Stream<Method> flujo = Arrays.stream(metodos)
            .filter(metodo->metodo.isAnnotationPresent(Init.class));

        try {
            paraCada(flujo,metodo->{
                // NOTESE! setAccessible(true) no convierte el método en public
                //-- solo permite invocarlo por reflexión
                metodo.setAccessible(true);
                metodo.invoke(o);
            });
        } catch (ReflectiveOperationException e) {
            throw new JsonSerializadorException("ERROR - en invocar inicialización " + e.getMessage());
        }

    }

    // NOTESE! paraCada no es Stream.forEach
    //-- recorre el stream con un Iterator y propaga la excepción E
    public static <T,E extends Exception> void paraCada(
            Stream<T> stream,
            ConsumidorConException<? super T, E> accion
    ) throws E{

        Iterator<T> iterator = stream.iterator();
        while( iterator.hasNext() ){
            accion.aceptar(iterator.next());
        }

    }

    //- convierte a JSON los atributos anotados con @JsonAtributo
    public static String convertirJson(Object o) throws JsonSerializadorException {

        if(Objects.isNull(o))
            throw new JsonSerializadorException("ERROR - el objeto es nulo");

        inicializarObjeto(o);

        Field[] atributos = o.getClass().getDeclaredFields();

        return Arrays.stream(atributos)
                .filter(campo -> campo.isAnnotationPresent(JsonAtributo.class))
                .map( campo ->{
                    campo.setAccessible(true);

                    String nombreCampoAnotacion = campo.getAnnotation(JsonAtributo.class).nombre();
                    String nombreCampo = nombreCampoAnotacion.isEmpty() ? campo.getName() : nombreCampoAnotacion;

                    try {

                        Object valor = campo.get(o);
                        if( campo.getAnnotation(JsonAtributo.class).capitalizar() && valor instanceof String){
                            valor = capitalizarPalabras((String) valor);
                            // NOTESE! campo.set modifica el objeto original
                            //-- serializar cambia el valor guardado en el atributo
                            //campo.set(o,nuevoValor);
                        }
                        return "\"%s\":\"%s\"".formatted(nombreCampo,valor);

                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("ERROR - al serializar el JSON: " + e.getMessage());
                    }
                })
                .collect(Collectors.joining(",","{","}"));

    }
    //- capitaliza cada palabra: primera letra en mayúscula y el resto en minúscula
    public static String capitalizarPalabras(String frase){

        if (frase.trim().isEmpty()) {
            return frase;
        }

        return Arrays.stream(frase.trim().split("\\s+"))
                .map(palabra ->{
                    return String.valueOf(palabra.charAt(0)).toUpperCase()
                            .concat(palabra.substring(1).toLowerCase());
                })
                .collect(Collectors.joining(" "));
    }

}
