package org.lchavez.jdbcMaven.configurations;

import org.apache.commons.dbcp2.BasicDataSource;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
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

}
