package org.lchavez.jdbcMaven;

import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;

public class EjemploJDBC {

    private static final Logger log = LoggerFactory.getLogger(EjemploJDBC.class);

    public static void main(String[] args) {


        try (
            //- obtiene la conexión desde el enum singleton ConfigBDs
            Connection con = ConfigBDs.POSTGRESQL.getConection();
            Statement stmt = con.createStatement();
            ResultSet result = stmt.executeQuery("select * from productos")
        ){
            log.info("conexión establecida");

            while( result.next() ){
                log.debug("id: {}",result.getArray("idProducto"));
                System.out.println("id: " + result.getArray("idProducto"));
                System.out.println("nombre: " + result.getArray("nombre"));
                System.out.println("precio: " + result.getArray("precio"));
                System.out.println("-------");
            }

        } catch (SQLException e) {
            //- imprimiendo el mensaje de la exception
            System.out.println(e.getMessage());
            log.error("error",e);
        }

    }
}
