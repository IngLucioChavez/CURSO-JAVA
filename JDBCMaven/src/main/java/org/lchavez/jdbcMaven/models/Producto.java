package org.lchavez.jdbcMaven.models;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Producto {

    private Long id;
    private String nombre;
    private BigDecimal precio;
    private LocalDateTime fecha;
    private Categoria gategoria;

    public Producto() {
    }

    public Producto(LocalDateTime fecha, Long id, String nombre, BigDecimal precio) {
        this.fecha = fecha;
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Categoria getGategoria() {
        return gategoria;
    }

    public void setGategoria(Categoria gategoria) {
        this.gategoria = gategoria;
    }

    @Override
    public String toString() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

        return "Producto{" +
                "fecha=" + formatter.format(fecha) +
                ", id=" + id +
                ", nombre='" + nombre + '\'' +
                ", precio=" + "%,.2f".formatted(precio) +
                '}';
    }
}
