package org.lchavez.jdbcMaven.repository;

import org.lchavez.jdbcMaven.models.Categoria;
import org.lchavez.jdbcMaven.models.Producto;
import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class ProductoRepository implements Repository<Producto>{

    private final DataSource ds;
    private Connection con;

    public ProductoRepository(DataSource ds) {
        this.ds = ds;
    }

    //-- los métodos del repositorio ya no abren ni cierran su propia conexión, todos usan la misma
    //-- quien llama a getConnection() (el servicio) es responsable del commit/rollback y de cerrarla
    @Override
    public Connection getConnection() throws SQLException{
        try {
            if( con == null || con.isClosed() ) {
                con = ds.getConnection();
                //- autocommit en false para que varias operaciones formen una sola transacción
                //- el servicio decide si hace commit() o rollback()
                con.setAutoCommit(false);
            }
        } catch (SQLException e) {
            throw new SQLException("Error en generar conexión",e);
        }
        return con;
    }

    @Override
    public Map<Long, Producto> listar() throws SQLException {

        String sql = "SELECT p.idproducto, p.nombre, p.precio, p.creado, p.sku, c.descripcion, c.id_categoria " +
                "FROM productos as p " +
                "INNER JOIN categorias as c on c.id_categoria = p.id_categoria " +
                "ORDER BY idproducto ASC";
        Map<Long,Producto> productos = new LinkedHashMap<>();
        try(
                Statement stmt = con.createStatement();
                ResultSet resultSet = stmt.executeQuery(sql);
        ){
            while (resultSet.next()){
                Producto p = crearProducto(resultSet);
                productos.put(p.getId(),p);
            }

        }
        return productos;
    }

    @Override
    public Optional<Producto> buscarId(Long id) throws SQLException {

        Producto p = null;
        String sql = "SELECT p.idproducto, p.nombre, p.creado, p.precio, p.sku, c.id_categoria, c.descripcion " +
                "FROM productos as p " +
                "INNER JOIN categorias as c on c.id_categoria = p.id_categoria " +
                "WHERE idproducto = ?";
        try(
            PreparedStatement stmt = con.prepareStatement(sql);
        ){
            stmt.setLong(1,id);
            try( ResultSet resultado = stmt.executeQuery(); ) {
                if (resultado.next()) {
                    return Optional.of(crearProducto(resultado));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public Producto guardar(Producto obj) throws SQLException {

        boolean update = obj.getId() != null && obj.getId() > 0;

        String sql = update
                ? "UPDATE productos SET nombre=?, precio=?, id_categoria=?, sku=? WHERE idproducto=?"
                : "INSERT INTO productos(nombre,precio,id_categoria,sku,creado) values (?,?,?,?,?)";

        try(
                PreparedStatement statement = update
                    ? con.prepareStatement(sql)
                    //- el 2do parámetro especifica qué columnas retornar después del insert
                    : con.prepareStatement(sql,new String[]{"idproducto"})
        ){
            statement.setString(1,obj.getNombre());
            statement.setBigDecimal(2,obj.getPrecio());
            statement.setLong(3,obj.getCategoria().getId());
            statement.setString(4,obj.getSku());

            if( update ){
                statement.setLong(5,obj.getId());
            } else {
                LocalDateTime fecha = obj.getFecha() != null ? obj.getFecha() : LocalDateTime.now();
                statement.setTimestamp(5,Timestamp.valueOf(fecha));
            }
            int filasAfectadas = statement.executeUpdate();

            if( update && filasAfectadas == 0 )
                throw new SQLException("no existe registro con id[%s]".formatted(obj.getId()));

            //-- "SELECT LAST_INSERT_ID() as id" para MySQL está consulta retorna el último id insertado
            //-- getGeneratedKeys() retorna el id generado por el insert
            //-- en PostgreSQL el driver lo resuelve agregando RETURNING "idproducto" al INSERT
            if( !update ) //- fue un Insert
                try(ResultSet keys = statement.getGeneratedKeys()){
                    if( keys.next() )
                        obj.setId(keys.getLong("idproducto"));
                }

            return obj;

        }


    }

    @Override
    public void eliminar(Long id) throws SQLException {

        String sql = "DELETE FROM productos where idproducto=?";

        try(
            PreparedStatement statement = con.prepareStatement(sql);
        ){
            statement.setLong(1,id);
            int filasAfectadas = statement.executeUpdate();

            if( filasAfectadas <= 0 )
                throw new SQLException("eliminación fallida para el registro con id [%s]".formatted(id));

        }

    }

    public static Producto crearProducto(ResultSet result) throws SQLException {

        Categoria categoria = new Categoria(
                result.getLong("id_categoria"),
                result.getString("descripcion")
        );

        Producto p = new Producto(
                result.getObject("creado", LocalDateTime.class),
                result.getLong("idproducto"),
                result.getString("nombre"),
                result.getBigDecimal("precio")
        );
        p.setCategoria(categoria);
        p.setSku(result.getString("sku"));

        return p;
    }

}
