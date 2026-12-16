package org.lchavez.jdbcMaven;

import org.apache.commons.dbcp2.BasicDataSource;
import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.lchavez.jdbcMaven.models.Categoria;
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

        try( BasicDataSource pool = ConfigBDs.POSTGRESQL.getPool() ){

            Repository<Producto> repoProductos = new ProductoRepository(ConfigBDs.POSTGRESQL.getDatasource());

            Map<Long,Producto> productos = repoProductos.listar();
            productos.entrySet().stream().forEach(p-> System.out.println(p.getValue()));
            log.info(ConfigBDs.POSTGRESQL.estadoPool());

            System.out.println();
            System.out.println(repoProductos.buscarId(12L).map(String::valueOf).orElse("no existe"));
            System.out.println(repoProductos.buscarId(10L).map(String::valueOf).orElse("no existe"));

            System.out.println();
            Producto p = new Producto(LocalDateTime.now(),0L,"lentes",new BigDecimal("100.0"));
            p.setCategoria(new Categoria(1,"fuchis"));
            repoProductos.guardar(p);
            repoProductos.listar().entrySet().stream().forEach(System.out::println);

            System.out.println();
            p.setNombre("producto fuchis");
            repoProductos.guardar(p);
            repoProductos.listar().entrySet().stream().forEach(System.out::println);

            System.out.println();
            repoProductos.eliminar(6L);
            repoProductos.listar().entrySet().stream().forEach(System.out::println);

        } catch (SQLException e) {
            log.error("ERROR: ",e);
        }

    }
}
