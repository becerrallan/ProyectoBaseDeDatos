package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Servicio;
import org.example.Model.Entity.enums.CategoriaServicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAO {

    public List<Servicio> listarServicios() {
        List<Servicio> servicios = new ArrayList<>();
        String sql = "SELECT * FROM listar_servicios()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Servicio s = new Servicio();
                s.setIdServicio(result.getInt("id_servicio"));
                s.setNombre(result.getString("nombre"));

                String cat = result.getString("categoria");
                if (cat != null) {
                    try { s.setCategoria(CategoriaServicio.valueOf(cat.trim().replace(" ", "_"))); }
                    catch (Exception e) { s.setCategoria(CategoriaServicio.Diseno_Interior); }
                }

                s.setPrecioBase(result.getBigDecimal("precio_base"));
                s.setDuracionEstimadaDias(result.getInt("duracion_estimada_dias"));
                servicios.add(s);
            }

        } catch (SQLException e) {
            System.err.println("Error al listar servicios: " + e.getMessage());
        }
        return servicios;
    }

    public boolean insertarServicio(Servicio servicio) {
        String sql = "CALL insertar_servicio(?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, servicio.getNombre());
            stmt.setString(2, servicio.getCategoria() != null ? servicio.getCategoria().toString() : CategoriaServicio.Diseno_Interior.toString());
            stmt.setBigDecimal(3, servicio.getPrecioBase());
            stmt.setInt(4, servicio.getDuracionEstimadaDias());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarServicio(Servicio servicio) {
        String sql = "CALL actualizar_servicio(?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, servicio.getIdServicio());
            stmt.setString(2, servicio.getNombre());
            stmt.setString(3, servicio.getCategoria() != null ? servicio.getCategoria().toString() : CategoriaServicio.Diseno_Interior.toString());
            stmt.setBigDecimal(4, servicio.getPrecioBase());
            stmt.setInt(5, servicio.getDuracionEstimadaDias());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarServicio(int idServicio) {
        String sql = "CALL eliminar_servicio(?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, idServicio);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar servicio: " + e.getMessage());
            return false;
        }
    }
}
