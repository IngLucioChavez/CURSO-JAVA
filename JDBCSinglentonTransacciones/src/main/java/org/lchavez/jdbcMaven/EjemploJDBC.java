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
import java.util.Optional;
import java.util.function.Supplier;

public class EjemploJDBC {

    private static final Logger log = LoggerFactory.getLogger(EjemploJDBC.class);
    private static final Supplier<Connection> getCon = ()->{
        try {
            return ConfigBDs.POSTGRESQL.getConection();
        } catch (SQLException e) {
            throw new IllegalStateException("error en obtener conexión a bds postgresql", e);
        }
    };

    public static void main(String[] args) {


        //- try-with-resouces para manejar la conexión singlenton (única conexión a la bds para toda la aplicación)
        try( Connection con = getCon.get() ) {

            try {
                //-- por defecto autoCommit es true: cada sentencia se confirma sola
                //-- y no habría nada que revertir. Con false, la transacción queda
                //-- abierta hasta llamar a commit() o rollback()
                if (con.getAutoCommit()) {
                    con.setAutoCommit(false);
                }

                //- se le pasa la referencia a conexión para que el repositorio trabaje con la conexión
                Repository<Producto> repoProductos = new ProductoRepository(con);

                //- listando los registros de la tabla productos
                Map<Long, Producto> productos = repoProductos.listar();
                System.out.println("-".repeat(100));
                productos.entrySet().stream().forEach(p -> {
                    System.out.printf("%s -- %s\n", p.getKey(), p.getValue());
                    System.out.println("-".repeat(100));
                });

                //- actualización
                Optional<Producto> optProducto = repoProductos.buscarId(2L);
                if( !optProducto.isPresent() )
                    throw new SQLException("No se encontro el registro producto con id [2]");

                Producto producto = optProducto.get();
                producto.setCategoria(new Categoria(2L,""));
                // NOTESE! el UPDATE se ejecuta en este momento, pero queda pendiente
                //-- otras conexiones no verán el cambio hasta que se haga commit
                repoProductos.guardar(producto);


                //- creación de registro
                producto = new Producto(LocalDateTime.now(),0L,"laptop",new BigDecimal("50487.23"));
                producto.setSku("0x1");
                // NOTESE! el resultado de la transacción depende de si el sku ya existe
                //-- con "0x1" (ya existe): el update se ejecutó, pero el rollback lo deshace
                //-> transacción revertida: duplicate key value violates unique constraint ...
                //-- con "0x999" (no existe): se llega al commit
                //-> se guardan el update del producto 2 y el insert de la laptop
                producto.setCategoria(new Categoria(1L,""));
                repoProductos.guardar(producto);

                // NOTESE! un único commit hasta el final
                //-- se guardan el update Y el insert, o ninguno de los dos
                //-- si una línea anterior lanza una excepción, aquí nunca se llega
                con.commit();

            } catch (SQLException | RuntimeException e) {
                // NOTESE! se atrapa también RuntimeException
                //-- un NullPointerException a media transacción también debe provocar el rollback
                try{
                    con.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex); //- el error de rollback se añade a la traza del error
                }
                log.error("transacción revertida",e);
            }

        } catch (SQLException e) {
            //- si se hiciese el rollback() no funcionaría porque el try-with-resouces cerraría la
            //- conexión por ello un try anidado, uno para la conexión y otro para manejo de excepciones
            //- de los métodos del repository
            e.printStackTrace();
        }
    }
}
