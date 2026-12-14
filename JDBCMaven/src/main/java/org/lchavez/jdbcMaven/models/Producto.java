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

    //- generando método estático para crear instancia de Producto a partir de un ResultSet
    //- obtenido a través de un resultado de un query SQL, esto para no repetir código de crear
    //- una instancia u objeto de Producto
    public static Producto crearProducto(ResultSet result) throws SQLException {
        return new Producto(
            result.getObject("creado", LocalDateTime.class),
            result.getLong("idproducto"),
            result.getString("nombre"),
            result.getBigDecimal("precio")
        );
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
