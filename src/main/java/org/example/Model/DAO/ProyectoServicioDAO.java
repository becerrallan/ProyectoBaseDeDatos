package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.ProyectoServicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProyectoServicioDAO {

    public List<ProyectoServicio> listarProyectoServicios() {
        List<ProyectoServicio> proyectoServicios = new ArrayList<>();
        String sql = "SELECT * FROM listar_proyecto_servicios()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                ProyectoServicio ps = new ProyectoServicio();
                ps.setIdProyectoServicio(result.getInt("id_proyecto_servicio"));
                ps.setProyectoCodigo(result.getString("proyecto_codigo"));
                ps.setIdServicio(result.getInt("id_servicio"));
                ps.setCosto(result.getBigDecimal("costo"));

                Date fechaEjecucion = result.getDate("fecha_ejecucion");
                ps.setFechaEjecucion(fechaEjecucion != null ? fechaEjecucion.toLocalDate() : null);

                ps.setEstado(result.getString("estado"));
                ps.setFotografoDocumento(result.getString("fotografo_documento"));
                proyectoServicios.add(ps);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar proyecto_servicios: " + e.getMessage());
        }
        return proyectoServicios;
    }

    public boolean insertarProyectoServicio(ProyectoServicio proyectoServicio) {
        String sql = "CALL insertar_proyecto_servicio(?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, proyectoServicio.getProyectoCodigo());
            stmt.setInt(2, proyectoServicio.getIdServicio());
            stmt.setBigDecimal(3, proyectoServicio.getCosto());
            stmt.setDate(4, proyectoServicio.getFechaEjecucion() != null
                    ? Date.valueOf(proyectoServicio.getFechaEjecucion()) : null);
            stmt.setString(5, proyectoServicio.getEstado());
            stmt.setString(6, proyectoServicio.getFotografoDocumento());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar proyecto_servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarProyectoServicio(ProyectoServicio proyectoServicio) {
        String sql = "CALL actualizar_proyecto_servicio(?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, proyectoServicio.getIdProyectoServicio());
            stmt.setString(2, proyectoServicio.getProyectoCodigo());
            stmt.setInt(3, proyectoServicio.getIdServicio());
            stmt.setBigDecimal(4, proyectoServicio.getCosto());
            stmt.setDate(5, proyectoServicio.getFechaEjecucion() != null
                    ? Date.valueOf(proyectoServicio.getFechaEjecucion()) : null);
            stmt.setString(6, proyectoServicio.getEstado());
            stmt.setString(7, proyectoServicio.getFotografoDocumento());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar proyecto_servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarProyectoServicio(int idProyectoServicio) {
        String sql = "CALL eliminar_proyecto_servicio(?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, idProyectoServicio);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar proyecto_servicio: " + e.getMessage());
            return false;
        }
    }
}
