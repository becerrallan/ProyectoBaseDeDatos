package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Disenadora;
import org.example.Model.Entity.enums.EspecialidadDisenadora;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DisenadoraDAO {

    public List<Disenadora> listarDisenadoras() {
        List<Disenadora> disenadoras = new ArrayList<>();
        String sql = "SELECT * FROM listar_disenadoras()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Disenadora d = new Disenadora();
                d.setDocumento(result.getString("documento"));
                d.setNombre(result.getString("nombre"));
                d.setApellido(result.getString("apellido"));

                String esp = result.getString("especialidad");
                if (esp != null) {
                    try { d.setEspecialidad(EspecialidadDisenadora.valueOf(esp.trim().replace(" ", "_"))); }
                    catch (Exception e) { d.setEspecialidad(EspecialidadDisenadora.Minimalista); }
                }

                d.setTelefono(result.getString("telefono"));
                d.setEmail(result.getString("email"));
                
                Date fechaIng = result.getDate("fecha_ingreso");
                if (fechaIng != null) {
                    d.setFechaIngreso(fechaIng.toLocalDate());
                }

                d.setTarifaHora(result.getInt("tarifa_hora"));
                disenadoras.add(d);
            }

        } catch (SQLException e) {
            System.err.println("Error al listar diseñadoras: " + e.getMessage());
        }
        return disenadoras;
    }

    public boolean insertarDisenadora(Disenadora d) {
        String sql = "CALL insertar_disenadora(?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, d.getDocumento());
            stmt.setString(2, d.getNombre());
            stmt.setString(3, d.getApellido());
            stmt.setString(4, d.getEspecialidad() != null ? d.getEspecialidad().toString() : EspecialidadDisenadora.Minimalista.toString());
            stmt.setString(5, d.getTelefono());
            stmt.setString(6, d.getEmail());
            stmt.setDate(7, d.getFechaIngreso() != null ? Date.valueOf(d.getFechaIngreso()) : new Date(System.currentTimeMillis()));
            stmt.setBigDecimal(8, BigDecimal.valueOf(d.getTarifaHora()));

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar diseñadora: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarDisenadora(Disenadora d) {
        String sql = "CALL actualizar_disenadora(?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, d.getDocumento());
            stmt.setString(2, d.getNombre());
            stmt.setString(3, d.getApellido());
            stmt.setString(4, d.getEspecialidad() != null ? d.getEspecialidad().toString() : EspecialidadDisenadora.Minimalista.toString());
            stmt.setString(5, d.getTelefono());
            stmt.setString(6, d.getEmail());
            stmt.setDate(7, d.getFechaIngreso() != null ? Date.valueOf(d.getFechaIngreso()) : new Date(System.currentTimeMillis()));
            stmt.setBigDecimal(8, BigDecimal.valueOf(d.getTarifaHora()));

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar diseñadora: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarDisenadora(String documento) {
        String sql = "CALL eliminar_disenadora(?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, documento);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar diseñadora: " + e.getMessage());
            return false;
        }
    }
}
