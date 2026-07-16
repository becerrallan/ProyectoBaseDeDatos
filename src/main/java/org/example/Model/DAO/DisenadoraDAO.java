package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Disenadora;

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
                d.setEspecialidad(result.getString("especialidad"));
                d.setTelefono(result.getString("telefono"));
                d.setEmail(result.getString("email"));
                d.setFecha_ingreso(result.getDate("fecha_ingreso").toLocalDate());
                d.setTarifa_hora(result.getInt("tarifa_hora"));
                disenadoras.add(d);

            }
        } catch (SQLException e) {
            System.err.println("Error al listar disenadoras: " + e.getMessage());
        }
        return disenadoras;
    }


    public boolean insertarDisenadora(Disenadora disenadora) {

        String sql = "CALL insertardisenadora(?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, disenadora.getDocumento());
            stmt.setString(2, disenadora.getNombre());
            stmt.setString(3, disenadora.getApellido());
            stmt.setString(4, disenadora.getEspecialidad());
            stmt.setString(5, disenadora.getTelefono());
            stmt.setString(6, disenadora.getEmail());
            stmt.setDate(7, Date.valueOf(disenadora.getFecha_ingreso()));
            stmt.setInt(8, disenadora.getTarifa_hora());

            // Ejecutamos el procedimiento
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar disenadora: " + e.getMessage());
            return false;
        }
    }


    public boolean actualizarDisenadora(Disenadora disenadora) {

        String sql = "CALL actualizar_disenadora(?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            // Asignamos los parámetros respetando el orden del procedimiento
            stmt.setString(1, disenadora.getDocumento());
            stmt.setString(2, disenadora.getNombre());
            stmt.setString(3, disenadora.getApellido());
            stmt.setString(4, disenadora.getEspecialidad());
            stmt.setString(5, disenadora.getTelefono());
            stmt.setString(6, disenadora.getEmail());
            stmt.setDate(7, Date.valueOf(disenadora.getFecha_ingreso()));
            stmt.setInt(8, disenadora.getTarifa_hora());

            // Ejecutamos el procedimiento
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar disenadora: " + e.getMessage());
            return false;
        }
    }


    public boolean eliminarDisenadora(String documento) {
        String sql = "CALL eliminardisenadora(?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, documento);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar disenadora: " + e.getMessage());
            return false;
        }
    }
}
