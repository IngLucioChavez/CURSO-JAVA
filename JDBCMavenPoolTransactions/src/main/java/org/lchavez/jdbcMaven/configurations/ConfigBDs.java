package org.lchavez.jdbcMaven.configurations;

import org.apache.commons.dbcp2.BasicDataSource;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;


public enum ConfigBDs {
    POSTGRESQL;

    private final BasicDataSource pool;

    ConfigBDs(){
        try(InputStream in = ConfigBDs.class.getClassLoader().getResourceAsStream("config.properties")) {

            if( in == null )
                throw new IllegalStateException("config.properties no está en classpath");

            Properties propiedades = new Properties();
            propiedades.load(in);

            pool = new BasicDataSource();
            pool.setUrl(propiedades.getProperty("config.postgresql.url"));
            pool.setUsername(propiedades.getProperty("config.postgresql.user"));
            pool.setPassword(propiedades.getProperty("config.postgresql.password"));
            pool.setInitialSize(3);
            pool.setMinIdle(3);
            pool.setMaxIdle(8);
            pool.setMaxTotal(8);
            pool.setDriverClassName("org.postgresql.Driver");
            pool.setMaxWaitMillis(5000);

        } catch (IOException e) {
            throw new IllegalStateException("no se pudo leer config.properties",e);
        }

    }

    public BasicDataSource getPool(){
        return pool;
    }

    public DataSource getDatasource(){
        return pool;
    }

    public String estadoPool() {
        return "activas=%d, inactivas=%d".formatted(pool.getNumActive(), pool.getNumIdle());
    }
    //- el enum singleton entrega una conexión del pool con autocommit en false
    //- el servicio que la solicita es responsable del commit/rollback
    //- y de cerrarla para devolverla al pool
    public Connection getConnection() throws SQLException {

        Connection con = pool.getConnection();
        // NOTESE! autoCommit en false inicia el manejo manual de la transacción
        //-- con true, cada sentencia se confirmaría sola y no habría nada que revertir
        con.setAutoCommit(false);

        return con;
    }

}
