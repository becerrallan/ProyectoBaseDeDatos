package org.example.Conexion;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class ConexionDB {
    private static HikariDataSource dataSource;
    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/ProjectDataBase");
        config.setUsername("postgres");
        config.setPassword("Fornite2.0");

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);

        dataSource = new HikariDataSource(config);

    }
    private ConexionDB(){
    }

    public static Connection obtenerConexion() throws SQLException {
        return dataSource.getConnection();
    }
}
