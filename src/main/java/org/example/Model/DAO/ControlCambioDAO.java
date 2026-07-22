package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.ControlCambio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ControlCambioDAO {


    public List<ControlCambio> listarCambios() {
        List<ControlCambio> cambios = new ArrayList<>();
        String sql = "SELECT * FROM listar_control_cambios()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                ControlCambio cc = new ControlCambio();
                cc.setIdCambio(result.getInt("id_cambio"));
                cc.setUsuario(result.getString("usuario"));
                // Convertimos TIMESTAMP de SQL a LocalDateTime de Java
                cc.setFecha(result.getTimestamp("fecha").toLocalDateTime());
                cc.setAccion(result.getString("accion"));
                cc.setObjeto(result.getString("objeto"));
                cambios.add(cc);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar control de cambios: " + e.getMessage());
        }
        return cambios;
    }
}
