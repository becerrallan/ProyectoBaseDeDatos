package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;

import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class ReportesDAO {

    public DefaultTableModel obtenerReporteBalanceProyectos() {
        String sql = "SELECT * FROM fn_reporte_balance_proyectos()";
        String[] columnas = {
            "Código Proyecto", "Cliente", "Presupuesto", "Costo Final", 
            "Total Recaudado", "Saldo Pendiente", "Estado", "% Desviación"
        };
        return ejecutarConsultaTabla(sql, columnas);
    }

    public DefaultTableModel obtenerReporteRendimientoDisenadoras(Date fechaInicio, Date fechaFin) {
        String sql = "SELECT * FROM fn_reporte_rendimiento_disenadoras(?, ?)";
        String[] columnas = {
            "Documento", "Diseñadora", "Proyectos Totales", 
            "Completados", "Prom. Días Ejecución", "Monto Total Gestionado"
        };
        return ejecutarConsultaConParametrosTabla(sql, columnas, fechaInicio, fechaFin);
    }

    public DefaultTableModel obtenerReporteInventarioArticulos() {
        String sql = "SELECT * FROM fn_reporte_inventario_articulos()";
        String[] columnas = {
            "Categoría", "Ambiente", "Total Artículos", 
            "Unidades en Stock", "Valor Total Inventario", "Precio Promedio"
        };
        return ejecutarConsultaTabla(sql, columnas);
    }

    public DefaultTableModel obtenerReporteClientesPropiedades() {
        String sql = "SELECT * FROM fn_reporte_clientes_propiedades()";
        String[] columnas = {
            "Documento Cliente", "Nombre Completo", "Tipo Cliente", 
            "Cant. Propiedades", "Valor Inmuebles", "Total Proyectos"
        };
        return ejecutarConsultaTabla(sql, columnas);
    }

    public DefaultTableModel obtenerReporteControlCambios(int limite) {
        String sql = "SELECT * FROM fn_reporte_control_cambios(?)";
        String[] columnas = {
            "ID Cambio", "Usuario", "Fecha y Hora", "Acción", "Objeto"
        };
        return ejecutarConsultaLimiteTabla(sql, columnas, limite);
    }

    private DefaultTableModel ejecutarConsultaTabla(String sql, String[] columnas) {
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar reporte SQL: " + e.getMessage());
        }
        return model;
    }

    private DefaultTableModel ejecutarConsultaConParametrosTabla(String sql, String[] columnas, Date fechaInicio, Date fechaFin) {
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, fechaInicio != null ? fechaInicio : Date.valueOf("2000-01-01"));
            stmt.setDate(2, fechaFin != null ? fechaFin : Date.valueOf("2099-12-31"));

            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Object[] row = new Object[columnCount];
                    for (int i = 1; i <= columnCount; i++) {
                        row[i - 1] = rs.getObject(i);
                    }
                    model.addRow(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar reporte con parámetros: " + e.getMessage());
        }
        return model;
    }

    private DefaultTableModel ejecutarConsultaLimiteTabla(String sql, String[] columnas, int limite) {
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limite);

            try (ResultSet rs = stmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Object[] row = new Object[columnCount];
                    for (int i = 1; i <= columnCount; i++) {
                        row[i - 1] = rs.getObject(i);
                    }
                    model.addRow(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al ejecutar reporte auditoría: " + e.getMessage());
        }
        return model;
    }
}
