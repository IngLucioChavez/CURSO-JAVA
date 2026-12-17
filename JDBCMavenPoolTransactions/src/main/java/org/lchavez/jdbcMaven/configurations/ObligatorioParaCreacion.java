package org.lchavez.jdbcMaven.configurations;

import java.lang.annotation.*;

/*
 * ANNOTATIONS: cómo funcionan
 * 1. Una anotación es solo METADATA: por sí sola no valida ni ejecuta nada
 * 2. Alguien debe LEERLA con reflexión: aquí lo hace Utilities.validarCamposProducto()
 * 3. Flujo: Producto marca el campo -> Utilities lee la marca -> el service decide qué hacer
 * 4. Se declara con @interface y sus "métodos" son atributos (obligatorio() default true)
 */
// NOTESE! @Retention(RUNTIME) es lo que permite leerla mientras corre el programa
//-- con el valor por defecto (CLASS) se queda en el .class pero la reflexión no la ve
//-- y isAnnotationPresent() regresaría siempre false, sin ningún error
// NOTESE! @Target(FIELD) limita dónde se puede poner
//-- ponerla sobre un método o una clase ya no compila
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ObligatorioParaCreacion {
    boolean obligatorio() default true;
}
