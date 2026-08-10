package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Propiedad;
import org.example.Model.Entity.enums.EstadoPropiedad;
import org.example.Model.Entity.enums.ObjetivoPropiedad;
import org.example.Model.Entity.enums.TipoPropiedad;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PropiedadDAO {

    public List<Propiedad> listarPropiedad() {
        List<Propiedad> propiedades = new ArrayList<>();
        String sql = "SELECT * FROM listar_propiedades()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Propiedad p = new Propiedad();
                p.setIdPropiedad(result.getInt("id_propiedad"));
                p.setDireccion(result.getString("direccion"));
                p.setCiudad(result.getString("ciudad"));
                p.setBarrio(result.getString("barrio"));

                String tipoStr = result.getString("tipo");
                if (tipoStr != null) {
                    try { p.setTipo(TipoPropiedad.valueOf(tipoStr.trim().replace(" ", "_"))); }
                    catch (Exception e) { p.setTipo(TipoPropiedad.Casa); }
                }

                p.setM2(result.getDouble("m2"));
                p.setHabitaciones(result.getInt("habitaciones"));
                p.setBanos(result.getInt("banos"));
                p.setEstrato(result.getInt("estrato"));

                String estadoStr = result.getString("estado");
                if (estadoStr != null) {
                    try { p.setEstado(EstadoPropiedad.valueOf(estadoStr.trim().replace(" ", "_"))); }
                    catch (Exception e) { p.setEstado(EstadoPropiedad.Disponible); }
                }

                p.setAmoblada(result.getBoolean("amoblada"));

                String objStr = result.getString("objetivo");
                if (objStr != null) {
                    try { p.setObjetivo(ObjetivoPropiedad.valueOf(objStr.trim().replace(" ", "_"))); }
                    catch (Exception e) { p.setObjetivo(ObjetivoPropiedad.Venta); }
                }

                p.setValorEstimado(result.getLong("valor_estimado"));
                p.setClienteDocumento(result.getString("cliente_documento"));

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
            stmt.setString(4, propiedad.getTipo() != null ? propiedad.getTipo().toString() : TipoPropiedad.Casa.toString());
            stmt.setBigDecimal(5, BigDecimal.valueOf(propiedad.getM2()));
            stmt.setInt(6, propiedad.getHabitaciones());
            stmt.setInt(7, propiedad.getBanos());
            stmt.setInt(8, propiedad.getEstrato());
            stmt.setString(9, propiedad.getEstado() != null ? propiedad.getEstado().toString() : EstadoPropiedad.Disponible.toString());
            stmt.setBoolean(10, propiedad.isAmoblada());
            stmt.setString(11, propiedad.getObjetivo() != null ? propiedad.getObjetivo().toString() : ObjetivoPropiedad.Venta.toString());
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
        String sql = "CALL actualizar_propiedad(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, propiedad.getIdPropiedad());
            stmt.setString(2, propiedad.getDireccion());
            stmt.setString(3, propiedad.getCiudad());
            stmt.setString(4, propiedad.getBarrio());
            stmt.setString(5, propiedad.getTipo() != null ? propiedad.getTipo().toString() : TipoPropiedad.Casa.toString());
            stmt.setBigDecimal(6, BigDecimal.valueOf(propiedad.getM2()));
            stmt.setInt(7, propiedad.getHabitaciones());
            stmt.setInt(8, propiedad.getBanos());
            stmt.setInt(9, propiedad.getEstrato());
            stmt.setString(10, propiedad.getEstado() != null ? propiedad.getEstado().toString() : EstadoPropiedad.Disponible.toString());
            stmt.setBoolean(11, propiedad.isAmoblada());
            stmt.setString(12, propiedad.getObjetivo() != null ? propiedad.getObjetivo().toString() : ObjetivoPropiedad.Venta.toString());
            stmt.setLong(13, propiedad.getValorEstimado());
            stmt.setString(14, propiedad.getClienteDocumento());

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
