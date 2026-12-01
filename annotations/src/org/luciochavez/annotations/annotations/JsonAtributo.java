package org.luciochavez.annotations.annotations;

import java.lang.annotation.*;
/*
 * NOTESE! Una anotación por sí sola no cambia el comportamiento del programa.
 * Debe interpretarla el compilador, un procesador de anotaciones
 * o código que use reflexión (reflection).
 *
 * @Target     indica sobre qué elementos se puede aplicar (FIELD = atributos).
 * @Retention  indica hasta cuándo se conserva:
 *   SOURCE    solo en el código fuente
 *   CLASS     hasta el .class, no visible por reflexión (valor por defecto)
 *   RUNTIME   disponible por reflexión durante la ejecución
 * @Documented hace que aparezca en el Javadoc del elemento anotado.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface JsonAtributo {
    //- clave en el JSON; si está vacía, se usará el nombre del atributo
    String nombre() default "";
    //- si es true y el valor es un String, se capitaliza cada palabra
    boolean capitalizar() default false;
}
