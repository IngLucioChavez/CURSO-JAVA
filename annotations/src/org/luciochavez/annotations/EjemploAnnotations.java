package org.luciochavez.annotations;

import org.luciochavez.annotations.models.Producto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EjemploAnnotations {
    public static void main(String[] args) {

        Producto p1 = new Producto(LocalDate.now(),"mesa",new BigDecimal("1256.23"));

    }
}
