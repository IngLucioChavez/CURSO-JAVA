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

        // NOTESE! BasicDataSource implementa AutoCloseable: el try-with-resources cierra el pool general
        //-- (y sus conexiones físicas) al terminar el bloque, incluso si ocurre una excepción
        //-- la variable pool no se usa dentro del bloque; está declarada solo para que el try-with-resources la cierre
        //-- las conexiones de cada operación ya se devolvieron al pool en los repositorios
        try( BasicDataSource pool = ConfigBDs.POSTGRESQL.getPool() ){

            //- se inyecta el DataSource en el repositorio por constructor
            Repository<Producto> repoProductos = new ProductoRepository(ConfigBDs.POSTGRESQL.getDatasource());

            //- listando los registros de la tabla productos
            Map<Long,Producto> productos = repoProductos.listar();
            productos.entrySet().stream().forEach(p-> System.out.println(p.getValue()));
            //-- tras listar(), las conexiones usadas ya se devolvieron al pool: sin activas y con las inactivas disponibles
            log.info(ConfigBDs.POSTGRESQL.estadoPool());
            //-> 23:42:37.795 [main] INFO  org.lchavez.jdbcMaven.EjemploJDBC - activas=0, inactivas=3

            System.out.println();
            //- probando el método buscarId() que retorna Optional
            System.out.println(repoProductos.buscarId(12L).map(String::valueOf).orElse("no existe"));
            System.out.println(repoProductos.buscarId(10L).map(String::valueOf).orElse("no existe"));

            //- probando para crear un nuevo registro
            System.out.println();
            Producto p = new Producto(LocalDateTime.now(),0L,"lentes",new BigDecimal("100.0"));
            p.setCategoria(new Categoria(1,"fuchis"));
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
