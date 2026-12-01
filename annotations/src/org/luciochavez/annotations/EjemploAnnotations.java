package org.luciochavez.annotations;

import org.luciochavez.annotations.models.Producto;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Collectors;

public class EjemploAnnotations {
    public static void main(String[] args) {

        Producto p1 = new Producto(LocalDate.now(),"mesa",new BigDecimal("1256.23"));

        // NOTESE! getFields() no devuelve los atributos private
        //-- getDeclaredFields() devuelve todos los declarados en la clase, no los heredados
        Field[] atributos = p1.getClass().getDeclaredFields();

        String json = Arrays.stream(atributos)
                // NOTESE! "fecha" no aparece en el JSON
                //-- solo pasan los campos que tienen la anotación @JsonAtributo
                .filter(campo -> campo.isAnnotationPresent(JsonAtributo.class))
                //- convierte cada campo en un par "clave":"valor"
                .map( campo ->{
                    // NOTESE! el campo no se vuelve public
                    //-- solo permite leerlo por reflexión a través de este objeto Field
                    campo.setAccessible(true);

                    //- clave: usa "nombre" de la anotación; si está vacío, el nombre del campo
                    String nombreCampoAnotacion = campo.getAnnotation(JsonAtributo.class).nombre();
                    String nombreCampo = nombreCampoAnotacion.isEmpty() ? campo.getName() : nombreCampoAnotacion;

                    try {
                        //- campo.get(p1) obtiene el valor de ese campo en la instancia p1
                        return "\"%s\":\"%s\"".formatted(nombreCampo,campo.get(p1));
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("ERROR - al serializar el JSON: " + e.getMessage());
                    }
                })
                //- une los pares con comas y los encierra entre llaves
                .collect(Collectors.joining(",","{","}"));

        System.out.println("json = " + json);
        //-> json = {"descripcionProducto":"mesa","precioProducto":"1256.23"}

    }
}
