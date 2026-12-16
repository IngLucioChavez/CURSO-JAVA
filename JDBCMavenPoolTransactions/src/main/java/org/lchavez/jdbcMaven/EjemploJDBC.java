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

        try(
                BasicDataSource pool = ConfigBDs.POSTGRESQL.getPool()
        ){

            Repository<Producto> repoProductos = new ProductoRepository(ConfigBDs.POSTGRESQL.getDatasource());

            Connection con1 = repoProductos.getConnection();

            repoProductos.listar().entrySet().forEach(System.out::println);


        } catch (SQLException e) {
            log.error("ERROR: ",e);
        }

    }
}
