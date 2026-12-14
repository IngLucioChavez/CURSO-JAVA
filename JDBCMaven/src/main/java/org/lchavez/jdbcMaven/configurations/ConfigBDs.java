package org.lchavez.jdbcMaven.configurations;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public enum ConfigBDs {
    POSTGRESQL;
    
    private final String url;
    private final String username;
    private final String password;
    private Connection conection;

    ConfigBDs() {
        url = "jdbc:postgresql://localhost:8010/jdbc_java";
        username = "lchavez";
        password = "lucho1234";
        conection = null;
    }

    public Connection getConection() throws SQLException {
        if( conection == null )
            conection = DriverManager.getConnection(url,username,password);
        return conection;
    }

}
