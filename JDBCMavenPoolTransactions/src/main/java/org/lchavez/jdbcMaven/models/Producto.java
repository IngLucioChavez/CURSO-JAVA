package org.lchavez.jdbcMaven.models;

import org.lchavez.jdbcMaven.configurations.ObligatorioParaCreacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// NOTESE! esta clase es una ENTITY (modelo): solo representa los datos de la tabla
//-- no sabe de dónde vienen ni cómo se guardan, por eso no lleva SQL ni Connection
//-- el acceso a la BD vive en el Repository (patrón DAO)
public class Producto {

    private Long id;
    @ObligatorioParaCreacion
    private String nombre;
    @ObligatorioParaCreacion
    private BigDecimal precio;
    private LocalDateTime fecha;
    @ObligatorioParaCreacion
    private Categoria categoria;
    @ObligatorioParaCreacion
    private String sku;
    private boolean estatus;

    public Producto() {
    }

    public Producto(LocalDateTime fecha, Long id, String nombre, BigDecimal precio) {
        this.fecha = fecha;
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public boolean isVisible() {
        return estatus;
    }

    public void setEstatus(boolean estatus) {
        this.estatus = estatus;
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

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    @Override
    public String toString() {
        return "Producto{" +
                "\n\tcategoria=" + categoria +
                "\n\t, id=" + id +
                "\n\t, nombre='" + nombre + '\'' +
                "\n\t, precio=" + precio +
                "\n\t, fecha=" + fecha +
                "\n\t, sku='" + sku + '\'' +
                '}';
    }
}
