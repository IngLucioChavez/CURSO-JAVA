package org.lchavez.jdbcMaven;

import org.apache.commons.dbcp2.BasicDataSource;
import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.lchavez.jdbcMaven.models.Categoria;
import org.lchavez.jdbcMaven.models.Producto;
import org.lchavez.jdbcMaven.repository.CategoriaRepository;
import org.lchavez.jdbcMaven.repository.ProductoRepository;
import org.lchavez.jdbcMaven.repository.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;

public class EjemploJDBC {

    private static final Logger log = LoggerFactory.getLogger(EjemploJDBC.class);

    public static void main(String[] args) {

        //-- NOTESE! no se puede usar DataSource en el try-with-resources porque no extiende AutoCloseable
        //-- (Connection también es una interfaz, pero sí lo extiende)
        //-- por eso se declara como BasicDataSource, que sí implementa AutoCloseable
        try(
                BasicDataSource pool = ConfigBDs.POSTGRESQL.getPool();
                Connection con1 = ConfigBDs.POSTGRESQL.getConnection()
        ){
            //-- try anidado: en el catch de un try-with-resources los recursos ya están cerrados
            //-- el rollback() necesita la conexión abierta, por eso se hace en este catch interno
            try {
                //-- ambos repositorios reciben la misma conexión para poder participar en la misma transacción
                Repository<Producto> repoProductos = new ProductoRepository(con1);
                Repository<Categoria> repoCategorias = new CategoriaRepository(con1);

                System.out.println("-".repeat(50).concat("Listar todos Repo Productos"));
                repoProductos.listar().entrySet().forEach(System.out::println);

                System.out.println("-".repeat(50).concat("Listar todos Repo Categorias"));
                repoCategorias.listar().entrySet().forEach(System.out::println);

                System.out.println("-".repeat(50).concat("Consultar Categoria"));
                System.out.println(repoCategorias.buscarId(2L).map(Categoria::toString).orElse("NO EXISTE"));
                System.out.println(repoCategorias.buscarId(20L).map(Categoria::toString).orElse("NO EXISTE"));

                System.out.println("-".repeat(50).concat("crear categoria"));
                Categoria categoria = new Categoria();
                categoria.setNombre("office");
                repoCategorias.guardar(categoria);
                repoCategorias.listar().entrySet().forEach(System.out::println);
                //- mostrando objeto pasado donde se debe mostrar el id asignado después de la inserción en bds
                System.out.println(categoria);
                //-- se pueden hacer varios commit() con la misma conexión
                //-- cada commit() confirma y termina la transacción actual, la siguiente operación inicia otra
                con1.commit();

                System.out.println("-".repeat(50).concat("eliminar categoria"));
                repoCategorias.eliminar(categoria.getId());
                repoCategorias.listar().entrySet().forEach(System.out::println);
                con1.commit();

            } catch (SQLException e){
                //-- rollback() deshace solo lo ejecutado después del último commit()
                //-- se relanza la excepción para que la registre el catch externo
                con1.rollback();
                throw e;
            }
        } catch (SQLException e) {
            log.error("ERROR: ",e);
        }

    }
}
