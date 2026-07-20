package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Fotografo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FotografoDAO {

    public List<Fotografo> listarFotografos() {
        List<Fotografo> fotografos = new ArrayList<>();
        String sql = "SELECT * FROM listar_fotografos()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Fotografo f = new Fotografo();
                f.setDocumento(result.getString("documento"));
                f.setNombre(result.getString("nombre"));
                f.setTelefono(result.getString("telefono"));
                f.setEmail(result.getString("email"));
                f.setTarifaSesion(result.getBigDecimal("tarifa_sesion"));
                f.setPortafolioUrl(result.getString("portafolio_url"));
                fotografos.add(f);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar fotografos: " + e.getMessage());
        }
        return fotografos;
    }

    public boolean insertarFotografo(Fotografo fotografo) {
        String sql = "CALL insertar_fotografo(?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, fotografo.getDocumento());
            stmt.setString(2, fotografo.getNombre());
            stmt.setString(3, fotografo.getTelefono());
            stmt.setString(4, fotografo.getEmail());
            stmt.setBigDecimal(5, fotografo.getTarifaSesion());
            stmt.setString(6, fotografo.getPortafolioUrl());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar fotografo: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarFotografo(Fotografo fotografo) {
        String sql = "CALL actualizar_fotografo(?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, fotografo.getDocumento());
            stmt.setString(2, fotografo.getNombre());
            stmt.setString(3, fotografo.getTelefono());
            stmt.setString(4, fotografo.getEmail());
            stmt.setBigDecimal(5, fotografo.getTarifaSesion());
            stmt.setString(6, fotografo.getPortafolioUrl());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar fotografo: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarFotografo(String documento) {
        String sql = "CALL eliminar_fotografo(?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, documento);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar fotografo: " + e.getMessage());
            return false;
        }
    }
}
