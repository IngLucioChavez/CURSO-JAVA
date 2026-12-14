package org.lchavez.jdbcMaven.configurations;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public enum ConfigBDs {
    POSTGRESQL;

    private final String url;
    private final String username;
    private final String password;

    ConfigBDs() {
        url = "jdbc:postgresql://localhost:8010/jdbc_java";
        username = "lchavez";
        password = "lucho1234";
    }

    public Connection getConection() throws SQLException {
        return DriverManager.getConnection(url,username,password);
    }

}
