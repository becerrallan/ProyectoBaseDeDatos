package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportesDAO {

    public static class ReportResult {
        public List<String> columns = new ArrayList<>();
        public List<List<Object>> data = new ArrayList<>();
    }

    public ReportResult obtenerReporteBalanceProyectos() {
        String sql = "SELECT * FROM fn_reporte_balance_proyectos()";
        String[] columnas = {
            "Código Proyecto", "Cliente", "Presupuesto", "Costo Final", 
            "Total Recaudado", "Saldo Pendiente", "Estado", "% Desviación"
        };
        return ejecutarConsulta(sql, columnas);
    }

    public ReportResult obtenerReporteRendimientoDisenadoras(Date fechaInicio, Date fechaFin) {
        String sql = "SELECT * FROM fn_reporte_rendimiento_disenadoras(?, ?)";
        String[] columnas = {
            "Documento", "Diseñadora", "Proyectos Totales", 
            "Completados", "Prom. Días Ejecución", "Monto Total Gestionado"
        };
        return ejecutarConsultaConParametros(sql, columnas, fechaInicio, fechaFin);
    }

    public ReportResult obtenerReporteInventarioArticulos() {
        String sql = "SELECT * FROM fn_reporte_inventario_articulos()";
        String[] columnas = {
            "Categoría", "Ambiente", "Total Artículos", 
            "Unidades en Stock", "Valor Total Inventario", "Precio Promedio"
        };
        return ejecutarConsulta(sql, columnas);
    }

    public ReportResult obtenerReporteClientesPropiedades() {
        String sql = "SELECT * FROM fn_reporte_clientes_propiedades()";
        String[] columnas = {
            "Documento Cliente", "Nombre Completo", "Tipo Cliente", 
            "Cant. Propiedades", "Valor Inmuebles", "Total Proyectos"
        };
        return ejecutarConsulta(sql, columnas);
    }

    public ReportResult obtenerReporteControlCambios(int limite) {
        String sql = "SELECT * FROM fn_reporte_control_cambios(?)";
        String[] columnas = {
            "ID Cambio", "Usuario", "Fecha y Hora", "Acción", "Objeto"
        };
        return ejecutarConsultaLimite(sql, columnas, limite);
    }

    private ReportResult ejecutarConsulta(String sql, String[] columnas) {
        ReportResult result = new ReportResult();
        for (String c : columnas) result.columns.add(c);

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            int columnCount = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                List<Object> row = new ArrayList<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.add(rs.getObject(i));
                }
                result.data.add(row);
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar reporte SQL: " + e.getMessage());
        }
        return result;
    }

    private ReportResult ejecutarConsultaConParametros(String sql, String[] columnas, Date fechaInicio, Date fechaFin) {
        ReportResult result = new ReportResult();
        for (String c : columnas) result.columns.add(c);

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, fechaInicio != null ? fechaInicio : Date.valueOf("2000-01-01"));
            stmt.setDate(2, fechaFin != null ? fechaFin : Date.valueOf("2099-12-31"));

            try (ResultSet rs = stmt.executeQuery()) {
                int columnCount = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    List<Object> row = new ArrayList<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.add(rs.getObject(i));
                    }
                    result.data.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar reporte con parámetros: " + e.getMessage());
        }
        return result;
    }

    private ReportResult ejecutarConsultaLimite(String sql, String[] columnas, int limite) {
        ReportResult result = new ReportResult();
        for (String c : columnas) result.columns.add(c);

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limite);

            try (ResultSet rs = stmt.executeQuery()) {
                int columnCount = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    List<Object> row = new ArrayList<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.add(rs.getObject(i));
                    }
                    result.data.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar reporte auditoría: " + e.getMessage());
        }
        return result;
    }
}
