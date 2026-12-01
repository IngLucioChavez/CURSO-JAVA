package org.luciochavez.annotations.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * Anotación marcadora (sin elementos): señala los métodos que
 * JsonSerializador ejecuta antes de generar el JSON.
 * RUNTIME permite detectarla por reflexión.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Init {
}
