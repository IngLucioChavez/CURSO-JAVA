package org.lchavez.jdbcMaven;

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

        try{

            Repository<Producto> repoProductos = new ProductoRepository(()->{
                try {
                    return ConfigBDs.POSTGRESQL.getConection();
                } catch (SQLException e) {
                    throw new IllegalStateException("error en obtener conexión a bds postgresql");
                }
            });

            //- creación de registro
            /*Producto producto = new Producto(LocalDateTime.now(),0L,"laptop",new BigDecimal("50487.23"));
            producto.setSku("0x1");
            producto.setCategoria(new Categoria(1L,""));
            repoProductos.guardar(producto);*/

            //- listando los registros de la tabla productos
            Map<Long,Producto> productos = repoProductos.listar();
            System.out.println("-".repeat(100));
            productos.entrySet().stream().forEach(p->{
                System.out.printf("%s -- %s\n",p.getKey(),p.getValue());
                System.out.println("-".repeat(100));
            });


        } catch (SQLException e) {
            e.printStackTrace();
        }

    }
}
