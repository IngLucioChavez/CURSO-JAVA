package org.lchavez.jdbcMaven.utilities;

import org.lchavez.jdbcMaven.Exceptions.ServiceException;
import org.lchavez.jdbcMaven.configurations.ObligatorioParaCreacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class Utilities {

    private static final Map<Class<?>,Logger> logs = new HashMap<>();

    public static <T> void validarCamposProducto(T p) throws ServiceException {

        // NOTESE! la anotación no valida nada por sí sola, aquí es donde se lee con reflexión
        //-- getDeclaredFields() trae los atributos de la clase, incluso los private
        //-- pero NO los heredados de una clase padre
        //-- field.get(p) lee el valor del campo en ESTE objeto, la anotación solo dice qué revisar
        List<String> camposFaltantes = Stream.of(p.getClass().getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(ObligatorioParaCreacion.class))
                .filter(field -> field.getAnnotation(ObligatorioParaCreacion.class).obligatorio())
                .filter(field -> {
                    field.setAccessible(true); //- para leer valores de atributos private solo en reflexión
                    try {
                        Object valor = field.get(p); //- obtener el valor del campo de un obj relacionado al Field
                        if ( valor == null )
                            return true;
                        if ( valor instanceof String )
                            return ((String) valor).trim().isEmpty();
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                    return false;
                })
                .map(Field::getName)
                .toList();

        if( !camposFaltantes.isEmpty() )
            throw new ServiceException("existen campos faltantes o con valores nulos [%s] para el obj de tipo [%s]".formatted(
                    String.join(",", camposFaltantes),
                    p.getClass().getName()
            ));


    }

    public static void logError(Exception e, Class<?> clase){

        //-- computeIfAbsent regresa el valor si la llave existe, si no, lo crea y lo guarda
        Logger log = logs.computeIfAbsent(clase,LoggerFactory::getLogger);

        // NOTESE! la excepción se pasa como último argumento
        //-- así SLF4J imprime el stack trace completo, incluidos los "Caused by"
        log.error(e.getMessage(),e);
    }

}
