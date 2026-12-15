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

    //-- DataSource: interfaz estándar de JDBC para obtener conexiones; el repositorio no sabe si detrás hay un pool
    private final DataSource ds;

    // NOTESE! inyección por constructor: el repositorio recibe el DataSource en lugar de buscarlo en ConfigBDs
    //-- permite cambiar de pool o probar con otra base de datos sin modificar esta clase
    public ProductoRepository(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public Map<Long, Producto> listar() throws SQLException {

        String sql = "SELECT p.idproducto, p.nombre, p.precio, p.creado, c.descripcion, c.id_categoria " +
                "FROM productos as p " +
                "INNER JOIN categorias as c on c.id_categoria = p.id_categoria " +
                "ORDER BY idproducto ASC";
        Map<Long,Producto> productos = new LinkedHashMap<>();
        // NOTESE! try-with-resources cierra Connection, Statement y ResultSet en orden inverso a su declaración
        //-- con el pool, cerrar la Connection la devuelve al pool; no la cierra físicamente
        try(    Connection con = ds.getConnection();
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
        String sql = "SELECT p.idproducto, p.nombre, p.creado, p.precio, c.id_categoria, c.descripcion " +
                "FROM productos as p " +
                "INNER JOIN categorias as c on c.id_categoria = p.id_categoria " +
                "WHERE idproducto = ?";
        try(
            Connection con = ds.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql);
        ){
            stmt.setLong(1,id);
            // NOTESE! los parámetros (?) se asignan ANTES de ejecutar la consulta
            //-- por eso el ResultSet va en un try-with-resources anidado, después de setLong()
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
                ? "UPDATE productos SET nombre=?, precio=?, id_categoria=? WHERE idproducto=?"
                : "INSERT INTO productos(nombre,precio,id_categoria,creado) values (?,?,?,?)";

        // NOTESE! cada método toma su propia conexión del pool: guardar() es una transacción independiente (auto-commit activo)
        try(
                Connection con = ds.getConnection();
                PreparedStatement statement = update
                    ? con.prepareStatement(sql)
                    //- indicando la columna generada que el driver debe devolver con getGeneratedKeys()
                    : con.prepareStatement(sql,new String[]{"idproducto"})
        ){
            statement.setString(1,obj.getNombre());
            statement.setBigDecimal(2,obj.getPrecio());
            statement.setLong(3,obj.getCategoria().getId());

            if( update ){
                statement.setLong(4,obj.getId());
            } else {
                //- obteniendo o asignando LocalDateTime y asignándolo como un timestamp
                LocalDateTime fecha = obj.getFecha() != null ? obj.getFecha() : LocalDateTime.now();
                statement.setTimestamp(4,Timestamp.valueOf(fecha));
            }
            //- executeUpdate regresa el número de filas afectadas
            int filasAfectadas = statement.executeUpdate();

            if( update && filasAfectadas == 0 )
                throw new SQLException("no existe registro con id[%s]".formatted(obj.getId()));

            //- obteniendo los valores de los campos esperados al momento de ejecutar la query
            if( !update )
                //-- try-with-resources anidado: cierra el ResultSet de las claves generadas al terminar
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
            Connection con = ds.getConnection();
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

        return p;
    }

}
