package org.example.Conexion;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class ConexionDB {
    private static HikariDataSource dataSource;
    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/HomeStaging");
        config.setUsername("postgres");
        config.setPassword("bgrogan");

        // Permite pruebas y despliegues sin modificar ni publicar credenciales.
        // Si no hay variables de entorno, se conserva la configuración local anterior.
        String urlEntorno = System.getenv("DB_URL");
        String usuarioEntorno = System.getenv("DB_USER");
        String claveEntorno = System.getenv("DB_PASSWORD");
        if (urlEntorno != null && !urlEntorno.isBlank()) config.setJdbcUrl(urlEntorno);
        if (usuarioEntorno != null && !usuarioEntorno.isBlank()) config.setUsername(usuarioEntorno);
        if (claveEntorno != null && !claveEntorno.isBlank()) config.setPassword(claveEntorno);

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
