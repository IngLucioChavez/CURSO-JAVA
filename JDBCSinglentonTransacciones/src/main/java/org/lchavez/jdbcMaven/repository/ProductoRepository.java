package org.lchavez.jdbcMaven.repository;

import org.lchavez.jdbcMaven.configurations.ConfigBDs;
import org.lchavez.jdbcMaven.models.Categoria;
import org.lchavez.jdbcMaven.models.Producto;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public class ProductoRepository implements Repository<Producto>{

    private final Supplier<Connection> getConnection;

    public ProductoRepository(Supplier<Connection> getConnection) {
        this.getConnection = getConnection;
    }

    @Override
    public Map<Long, Producto> listar() throws SQLException {

        String sql = "SELECT p.idproducto, p.nombre, p.precio, p.creado, p.sku, c.descripcion, c.id_categoria " +
                "FROM productos as p " +
                "INNER JOIN categorias as c on c.id_categoria = p.id_categoria " +
                "ORDER BY idproducto ASC";
        Map<Long,Producto> productos = new LinkedHashMap<>();
        try(    Connection con = getConnection.get();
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
            Connection con = getConnection.get();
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
    public void guardar(Producto obj) throws SQLException {

        boolean update = obj.getId() != null && obj.getId() > 0;

        String sql = update
                ? "UPDATE productos SET nombre=?, precio=?, id_categoria=?, sku=? WHERE idproducto=?"
                : "INSERT INTO productos(nombre,precio,id_categoria,sku,creado) values (?,?,?,?,?)";

        try(
                Connection con = getConnection.get();
                PreparedStatement statement = update
                    ? con.prepareStatement(sql)
                    //- inidicando las columnas que debe regresar al momento de ejecutar el query
                    : con.prepareStatement(sql,new String[]{"idproducto"})
        ){
            statement.setString(1,obj.getNombre());
            statement.setBigDecimal(2,obj.getPrecio());
            statement.setLong(3,obj.getCategoria().getId());
            statement.setString(4,obj.getSku());

            if( update ){
                statement.setLong(5,obj.getId());
            } else {
                //- obteniendo o asignando LocalDateTime y asignándolo como un timestamp
                LocalDateTime fecha = obj.getFecha() != null ? obj.getFecha() : LocalDateTime.now();
                statement.setTimestamp(5,Timestamp.valueOf(LocalDateTime.now()));
            }
            //- executeUpdate regresa el número de filas afectadas
            int filasAfectadas = statement.executeUpdate();

            if( update && filasAfectadas == 0 )
                throw new SQLException("no existe registro con id[%s]".formatted(obj.getId()));

            //- obteniendo los valores de los campos esperados al momento de ejecutar la query
            if( !update )
                try(ResultSet keys = statement.getGeneratedKeys()){
                    if( keys.next() )
                        obj.setId(keys.getLong("idproducto"));
                }

        }


    }

    @Override
    public void eliminar(Long id) throws SQLException {

        String sql = "DELETE FROM productos where idproducto=?";

        try(
            Connection con = getConnection.get();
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
