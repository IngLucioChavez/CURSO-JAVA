package org.lchavez.jdbcMaven.configurations;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public enum ConfigBDs {
    POSTGRESQL;

    private final String url;
    private final String username;
    private final String password;

    ConfigBDs(){

        try(InputStream in = ConfigBDs.class.getClassLoader().getResourceAsStream("config.properties")) {
            if( in == null )
                throw new IllegalStateException("config.properties no esta en classpath");
            Properties propiedades = new Properties();
            propiedades.load(in);

            url = propiedades.getProperty("config.postgresql.url");
            username = propiedades.getProperty("config.postgresql.user");
            password = propiedades.getProperty("config.postgresql.password");
        } catch (FileNotFoundException e) {
            throw new RuntimeException("no se encuntra el archivo de configuración " + Paths.get("").toAbsolutePath().toString(),e);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(),e);
        }

    }

    public Connection getConection() throws SQLException {
        return DriverManager.getConnection(url,username,password);
    }

}
