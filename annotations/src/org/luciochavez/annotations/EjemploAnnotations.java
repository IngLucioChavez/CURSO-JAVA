package org.luciochavez.annotations;

import org.luciochavez.annotations.exceptions.JsonSerializadorException;
import org.luciochavez.annotations.models.Producto;
import org.luciochavez.annotations.utils.JsonSerializador;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EjemploAnnotations {
    public static void main(String[] args) {

        Producto p1 = new Producto(LocalDate.now(),"escritorio de pino FUCHIS",new BigDecimal("1256.23"));

        try {
            System.out.println("json = " + JsonSerializador.convertirJson(p1));
        } catch (JsonSerializadorException e) {
            e.printStackTrace();
        }
        //-> iniciando...
        //-> json = {"descripcionProducto":"Escritorio De Pino Fuchis","precioProducto":"1256.23"}

    }
}
