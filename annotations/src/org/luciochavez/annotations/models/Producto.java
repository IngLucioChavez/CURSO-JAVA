package org.luciochavez.annotations.models;

import org.luciochavez.annotations.annotations.Init;
import org.luciochavez.annotations.annotations.JsonAtributo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Producto {

    // NOTESE! "fecha" no tiene @JsonAtributo
    //-- por eso no aparece en el JSON

    // NOTESE! init() es private y no se llama directamente
    //-- JsonSerializador lo invoca por reflexión gracias a @Init

    @JsonAtributo(nombre = "descripcionProducto", capitalizar = true)
    private String nombre;
    @JsonAtributo(nombre = "precioProducto")
    private BigDecimal precio;
    private LocalDate fecha;

    @Init
    private void init(){
        System.out.println("iniciando...");
    }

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
