package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    public record DistribucionCliente(String tipo, long cantidad) {}
    public record ActividadProyecto(String etiqueta, int orden, long cantidad) {}

    public int contarClientes() {
        String sql = "SELECT contar_clientes()";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar clientes: " + e.getMessage());
        }
        return 0;
    }

    public int contarPropiedades() {
        String sql = "SELECT contar_propiedades()";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar propiedades: " + e.getMessage());
        }
        return 0;
    }

    public int contarProyectosEnProgreso() {
        String sql = "SELECT contar_proyectos_en_progreso()";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar proyectos en progreso: " + e.getMessage());
        }
        return 0;
    }

    public List<DistribucionCliente> obtenerDistribucionClientes() {
        String sql = "SELECT tipo_cliente, cantidad FROM fn_dashboard_distribucion_clientes()";
        List<DistribucionCliente> resultado = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                resultado.add(new DistribucionCliente(rs.getString("tipo_cliente"), rs.getLong("cantidad")));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener la distribución de clientes: " + e.getMessage());
        }
        return resultado;
    }

    public List<ActividadProyecto> obtenerActividadProyectos(String vista) {
        String sql = "SELECT etiqueta, orden, cantidad FROM fn_dashboard_actividad_proyectos(?)";
        List<ActividadProyecto> resultado = new ArrayList<>();
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, vista);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new ActividadProyecto(rs.getString("etiqueta"), rs.getInt("orden"),
                            rs.getLong("cantidad")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener la actividad de proyectos: " + e.getMessage());
        }
        return resultado;
    }
}
