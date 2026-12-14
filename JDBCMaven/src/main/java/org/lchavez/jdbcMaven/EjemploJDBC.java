package org.lchavez.jdbcMaven;

import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.lchavez.jdbcMaven.models.Producto;
import org.lchavez.jdbcMaven.repository.ProductoRepository;
import org.lchavez.jdbcMaven.repository.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Map;

public class EjemploJDBC {

    private static final Logger log = LoggerFactory.getLogger(EjemploJDBC.class);

    public static void main(String[] args) {

        try( Connection con = ConfigBDs.POSTGRESQL.getConection() ){

            Repository<Producto> repoProductos = new ProductoRepository(con);

            //- listando los registros de la tabla productos
            Map<Long,Producto> productos = repoProductos.listar();
            productos.entrySet().stream().forEach(p-> System.out.println(p.getValue()));

            System.out.println();
            //- probando el método buscarId() que retorna Optional
            System.out.println(repoProductos.buscarId(3L).map(String::valueOf).orElse("no existe"));
            //-> Producto{fecha=2026/12/14 11:01:09, id=3, nombre='teclado', precio=3,500.23}
            System.out.println(repoProductos.buscarId(10L).map(String::valueOf).orElse("no existe"));
            //-> no existe

            //- probando para crear un nuevo registro
            System.out.println();
            Producto p = new Producto(LocalDateTime.now(),0L,"lentes",new BigDecimal("100.0"));
            repoProductos.guardar(p);
            repoProductos.listar().entrySet().stream().forEach(System.out::println);

            //- probando para modificar el registro creado
            System.out.println();
            p.setNombre("producto fuchis");
            repoProductos.guardar(p);
            repoProductos.listar().entrySet().stream().forEach(System.out::println);

            //- probando para eliminar
            System.out.println();
            repoProductos.eliminar(6L);
            repoProductos.listar().entrySet().stream().forEach(System.out::println);

        } catch (SQLException e) {
            log.error("ERROR: ",e);
        }

    }
}
