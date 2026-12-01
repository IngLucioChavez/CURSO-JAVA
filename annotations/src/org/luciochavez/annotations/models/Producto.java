package org.luciochavez.annotations.models;

import org.luciochavez.annotations.JsonAtributo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Producto {

    @JsonAtributo(nombre = "descripcionProducto", capitalizar = true)
    private String nombre;
    @JsonAtributo(nombre = "precioProducto")
    private BigDecimal precio;
    private LocalDate fecha;

    public Producto(LocalDate fecha, String nombre, BigDecimal precio) {
        this.fecha = fecha;
        this.nombre = nombre;
        this.precio = precio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
}
