package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Propiedad;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PropiedadDAO {

    public List<Propiedad> listarPropiedades() {
        List<Propiedad> propiedades = new ArrayList<>();
        String sql = "SELECT * FROM listar_propiedades()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Propiedad p = new Propiedad(
                        result.getInt("id_propiedad"),
                        result.getString("direccion"),
                        result.getString("ciudad"),
                        result.getString("barrio"),
                        result.getString("tipo"),
                        result.getDouble("m2"),
                        result.getInt("habitaciones"),
                        result.getInt("banos"),
                        result.getInt("estrato"),
                        result.getString("estado"),
                        result.getBoolean("amoblada"),
                        result.getString("objetivo"),
                        result.getLong("valor_estimado"),
                        result.getString("cliente_documento")
                );
                propiedades.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar propiedades: " + e.getMessage());
        }
        return propiedades;
    }

    public boolean insertarPropiedad(Propiedad propiedad) {
        String sql = "CALL insertar_propiedad(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, propiedad.getDireccion());
            stmt.setString(2, propiedad.getCiudad());
            stmt.setString(3, propiedad.getBarrio());
            stmt.setString(4, propiedad.getTipo());
            stmt.setDouble(5, propiedad.getM2());
            stmt.setInt(6, propiedad.getHabitaciones());
            stmt.setInt(7, propiedad.getBanos());
            stmt.setInt(8, propiedad.getEstrato());
            stmt.setString(9, propiedad.getEstado());
            stmt.setBoolean(10, propiedad.isAmoblada());
            stmt.setString(11, propiedad.getObjetivo());
            stmt.setLong(12, propiedad.getValorEstimado());
            stmt.setString(13, propiedad.getClienteDocumento());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar propiedad: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarPropiedad(Propiedad propiedad) {
        String sql = "CALL actualizar_propiedad(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, propiedad.getIdPropiedad());
            stmt.setString(2, propiedad.getDireccion());
            stmt.setString(3, propiedad.getCiudad());
            stmt.setString(4, propiedad.getBarrio());
            stmt.setString(5, propiedad.getTipo());
            stmt.setDouble(6, propiedad.getM2());
            stmt.setInt(7, propiedad.getHabitaciones());
            stmt.setInt(8, propiedad.getBanos());
            stmt.setInt(9, propiedad.getEstrato());
            stmt.setString(10, propiedad.getEstado());
            stmt.setBoolean(11, propiedad.isAmoblada());
            stmt.setString(12, propiedad.getObjetivo());
            stmt.setLong(13, propiedad.getValorEstimado());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar propiedad: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarPropiedad(int idPropiedad) {
        String sql = "CALL eliminar_propiedad(?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, idPropiedad);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar propiedad: " + e.getMessage());
            return false;
        }
    }
}
