package org.lchavez.jdbcMaven;

import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.lchavez.jdbcMaven.models.Producto;
import org.lchavez.jdbcMaven.repository.ProductoRepository;
import org.lchavez.jdbcMaven.repository.Repository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.Map;

public class EjemploJDBC {

    private static final Logger log = LoggerFactory.getLogger(EjemploJDBC.class);

    public static void main(String[] args) {

        //- try-with-resources cierra la conexión al terminar el bloque, incluso si ocurre una excepción
        // NOTESE! es la misma Connection que usa ProductoRepository (la guarda el singleton ConfigBDs),
        //-- por eso se cierra aquí
        //-- tras cerrarla, ConfigBDs conserva una conexión cerrada: una segunda llamada a getConection() fallaría
        try( Connection con = ConfigBDs.POSTGRESQL.getConection() ){

            Repository<Producto> repoProductos = new ProductoRepository();
            Map<Long,Producto> productos = repoProductos.listar();

            productos.entrySet().stream().forEach(p-> System.out.println(p.getValue()));

        } catch (SQLException e) {
            log.error("ERROR: ",e);
        }

    }
}
