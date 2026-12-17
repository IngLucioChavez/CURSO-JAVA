package org.lchavez.jdbcMaven;

import org.apache.commons.dbcp2.BasicDataSource;
import org.lchavez.jdbcMaven.Exceptions.ServiceException;
import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.lchavez.jdbcMaven.models.Categoria;
import org.lchavez.jdbcMaven.models.Producto;
import org.lchavez.jdbcMaven.services.ProductoService;
import org.lchavez.jdbcMaven.services.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.lchavez.jdbcMaven.utilities.Utilities.logError;

public class EjemploJDBC {

    private static final Logger log = LoggerFactory.getLogger(EjemploJDBC.class);

    public static void main(String[] args) {

        try(
                // NOTESE! aquí se cierra el POOL completo, al terminar la aplicación
                //-- en el service, en cambio, close() solo devuelve la conexión al pool
                BasicDataSource pool = ConfigBDs.POSTGRESQL.getPool();
        ){

            Service<Producto> serviceProducto = new ProductoService(ConfigBDs.POSTGRESQL::getConnection);

            //consultaGeneralProductosTest(serviceProducto);
            //consultaPorIdProductosTest(serviceProducto);
            //crearProductoTest(serviceProducto);
            //actualizarProductoCompletoTest(serviceProducto);
            //eliminacionLogicaProductoTest(serviceProducto);
            eliminacionFisicaProducto(serviceProducto);

        } catch( SQLException e ){
            logError(e, EjemploJDBC.class);
        }

    }

    public static void consultaGeneralProductosTest(Service<Producto> service){

        try {
            service.consultaGeneral().forEach(System.out::println);
        } catch (SQLException e) {
            System.out.printf("ERROR - %s%n",e.getMessage());
            logError(e, EjemploJDBC.class);
        }

    }

    public static void consultaPorIdProductosTest(Service<Producto> service){

        long id =5L;

        try {
            System.out.println( service.consultaPorId(id)
                        .map(Producto::toString)
                        .orElseThrow(()->new ServiceException("no existe registro con id[%s]".formatted(id))));
        } catch (SQLException e) {
            logError(e, EjemploJDBC.class);
        } catch (ServiceException e) {
            logError(e, EjemploJDBC.class);
            System.out.println("ERROR - " + e.getMessage());
        }

    }

    public static void crearProductoTest(Service<Producto> service){

        Producto producto = new Producto();
        producto.setPrecio(new BigDecimal("22526.32"));
        producto.setNombre("Samsung galaxy");
        producto.setFecha(LocalDateTime.now());
        producto.setCategoria(new Categoria(1L,""));
        producto.setSku("0x8");

        try {
            service.crearRegistro(producto);
            System.out.printf("PRODUCTO CREADO: \n%s\n",producto);
        } catch (SQLException e) {
            logError(e, EjemploJDBC.class);
        } catch (ServiceException e) {
            logError(e, EjemploJDBC.class);
            System.out.println(e.getMessage());
        }

    }

    public static void actualizarProductoCompletoTest(Service<Producto> service){

        Producto producto = null;
        long id = 2L;
        try {
            Optional<Producto> op = service.consultaPorId(id);

            if( op.isEmpty() )
                throw new ServiceException("Producto con id[%s] no encontrado para modificación".formatted(id));

            producto = op.get();
            producto.setNombre("producto modificado");
            producto.setCategoria(new Categoria(22L,""));
            producto.setPrecio(new BigDecimal("10500.789"));

            producto = service.actualizarRegistro(producto);
            System.out.printf("EXITO: producto modificado \n%s\n",producto);

        } catch (SQLException e) {
            logError(e,EjemploJDBC.class);
        } catch (ServiceException e) {
            logError(e, EjemploJDBC.class);
            System.out.println(e.getMessage());
        }


    }

    public static void eliminacionLogicaProductoTest(Service<Producto> service){

        long id = 2L;
        Producto producto = null;

        try {
            producto = service.eliminacionLogica(id);
            System.out.println("EXITO: eliminación correcta de producto: \n%s\n".formatted(producto));
        } catch (SQLException e) {
            logError(e,EjemploJDBC.class);
        } catch (ServiceException e) {
            logError(e,EjemploJDBC.class);
            System.out.println("ERROR: " + e.getMessage());
        }

    }

    public static void eliminacionFisicaProducto(Service<Producto> service){

        long id = 13L;
        Producto producto = null;

        try {
            producto = service.elminacionFisica(id);
            System.out.println("Eliminación correcta del producto: %n%s%n".formatted(producto));
        } catch (SQLException e) {
            logError(e, EjemploJDBC.class);
        } catch (ServiceException e) {
            logError(e, EjemploJDBC.class);
            System.out.println("ERROR: " + e.getMessage());
        }

    }

}
