package org.lchavez.jdbcMaven.models;

// NOTESE! esta clase es una ENTITY (modelo): solo representa los datos de la tabla
//-- no sabe de dónde vienen ni cómo se guardan, por eso no lleva SQL ni Connection
//-- el acceso a la BD vive en el Repository (patrón DAO)
public class Categoria {

    private long id;
    private String nombre;

    public Categoria() {
    }

    public Categoria(long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return "Categoria{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                '}';
    }
}
