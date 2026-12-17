package org.lchavez.jdbcMaven.services;

import org.lchavez.jdbcMaven.Exceptions.ServiceException;
import org.lchavez.jdbcMaven.interfaces.ConnectionSupplier;
import org.lchavez.jdbcMaven.models.Producto;
import org.lchavez.jdbcMaven.repository.ProductoRepository;
import org.lchavez.jdbcMaven.repository.Repository;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.lchavez.jdbcMaven.utilities.Utilities.*;

public class ProductoService implements Service<Producto>{

    // NOTESE! no se guarda una conexión, se guarda la forma de obtenerla
    //-- cada operación pide la suya al pool, así no se mezclan transacciones
    private ConnectionSupplier connection;

    public ProductoService(ConnectionSupplier connection){
        this.connection = connection;
    }

    @Override
    public List<Producto> consultaGeneral() throws SQLException {

        //-- es solo lectura, no necesita commit
        //-- al cerrarse la conexión, DBCP2 hace rollback por defecto y la devuelve al pool
        try(Connection con = connection.get()){

            Repository<Producto> repositorio = new ProductoRepository(con);
            Map<Long, Producto> resultado = repositorio.listar();

            return resultado.values().stream().toList();

        }

    }

    @Override
    public Optional<Producto> consultaPorId(Long id) throws SQLException, ServiceException {

        if( id == null || id <= 0 )
            throw new ServiceException("valor para id[%s] no valido".formatted(id));

        try( Connection con = connection.get() ){
            Repository<Producto> repositorio = new ProductoRepository(con);

            return repositorio.buscarId(id);

        }


    }

    @Override
    public Producto crearRegistro(Producto obj) throws SQLException, ServiceException {

        if( obj == null )
            throw new ServiceException("referencia a obj nula");
        // NOTESE! un id existente haría que guardar() ejecute un UPDATE
        //-- y crearRegistro() sobrescribiría otro producto
        if( obj.getId() != null && obj.getId() != 0 )
            throw new ServiceException("el servicio requiero que el id sea 0 o nulo");

        // NOTESE! se valida antes de pedir la conexión
        //-- un objeto inválido no debe ocupar una conexión del pool
        validarCamposProducto(obj);

        //-- try externo: garantiza que la conexión regrese al pool
        //-- try interno: maneja el rollback mientras la conexión sigue abierta
        try( Connection con = connection.get() ){
            Repository<Producto> repositorio = new ProductoRepository(con);

            try{
                Producto producto = repositorio.guardar(obj);
                // NOTESE! commit solo después de que todas las operaciones salieron bien
                //-- si guardar() lanza una excepción, esta línea nunca se ejecuta
                con.commit();
                return producto;
            } catch ( SQLException | RuntimeException e) {
                //-- se atrapa también RuntimeException: cualquier fallo debe revertir la transacción
                //-- addSuppressed evita que un error en el rollback tape la excepción original
                try{
                    con.rollback();
                } catch ( SQLException ex){
                    e.addSuppressed(ex);
                }
                throw e;
            }

        }

    }

    @Override
    public Producto actualizarRegistro(Producto obj) throws SQLException, ServiceException {

        if( obj == null )
            throw new ServiceException("Referencia obj nula");
        if( obj.getId() == null || obj.getId() <= 0 )
            throw new ServiceException("el id de producto es requerido");

        validarCamposProducto(obj);

        try( Connection con = connection.get() ){
            Repository<Producto> repositorio = new ProductoRepository(con);
            try {
                Producto p = repositorio.guardar(obj);
                con.commit();
            } catch ( SQLException | RuntimeException e) {
                try{
                    con.rollback();
                } catch ( SQLException ex){
                    e.addSuppressed(ex);
                }
                throw e;
            }
        }

        return obj;
    }

    @Override
    public Producto eliminacionLogica(Long id) throws SQLException, ServiceException {

        if( id == null || id <= 0 )
            throw new ServiceException("ERROR - id nulo o inválido");


        try(Connection con = connection.get()){

            try {
                Producto producto = null;
                Repository<Producto> repo = new ProductoRepository(con);

                // NOTESE! la lectura y el UPDATE usan la misma conexión
                //-- ambas operaciones forman parte de la misma transacción
                Optional<Producto> op = repo.buscarId(id);

                if (op.isEmpty())
                    throw new ServiceException("ERROR - producto con id[%s] no existente".formatted(id));

                producto = op.get();
                //-- borrado lógico: no se ejecuta un DELETE, se marca el registro como inactivo
                producto.setEstatus(false);

                producto = repo.guardar(producto);

                con.commit();
                return producto;
            } catch ( SQLException | RuntimeException e) {
                try{
                    con.rollback();
                } catch ( SQLException ex){
                    e.addSuppressed(ex);
                }
                throw e;
            }

        }

    }

    @Override
    public Producto elminacionFisica(Long id) throws SQLException, ServiceException {

        if( id == null || id <= 0 )
            throw new ServiceException("ERROR - id nulo o inválido");

        try( Connection con = connection.get() ){

            try {
                Producto producto = null;
                Repository<Producto> repositorio = new ProductoRepository(con);

                Optional<Producto> op = repositorio.buscarId(id);

                if (op.isEmpty())
                    throw new ServiceException("ERROR - producto referenciado inexistente");

                producto = op.get();
                // NOTESE! borrado físico: el DELETE queda pendiente hasta el commit
                //-- el producto se leyó antes para poder regresarlo después de eliminarlo
                repositorio.eliminar(id);
                con.commit();

                return producto;
            } catch ( SQLException | RuntimeException e) {
                try{
                    con.rollback();
                } catch ( SQLException ex){
                    e.addSuppressed(ex);
                }
                throw e;
            }

        }

    }

}
