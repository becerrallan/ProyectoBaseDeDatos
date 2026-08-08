package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.ProyectoServicio;
import org.example.Model.Entity.enums.EstadoProyectoServicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProyectoServicioDAO {

    public List<ProyectoServicio> listarProyectoServicio() {
        List<ProyectoServicio> lista = new ArrayList<>();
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

                Date fEj = result.getDate("fecha_ejecucion");
                if (fEj != null) ps.setFechaEjecucion(fEj.toLocalDate());

                String est = result.getString("estado");
                if (est != null) {
                    try { ps.setEstado(EstadoProyectoServicio.valueOf(est.trim().toUpperCase())); }
                    catch (Exception e) { ps.setEstado(EstadoProyectoServicio.PENDIENTE); }
                }

                ps.setFotografoDocumento(result.getString("fotografo_documento"));
                lista.add(ps);
            }

        } catch (SQLException e) {
            System.err.println("Error al listar proyecto-servicio: " + e.getMessage());
        }
        return lista;
    }

    public boolean insertarProyectoServicio(ProyectoServicio proyectoServicio) {
        String sql = "CALL insertar_proyecto_servicio(?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, proyectoServicio.getProyectoCodigo());
            stmt.setInt(2, proyectoServicio.getIdServicio());
            stmt.setBigDecimal(3, proyectoServicio.getCosto());
            stmt.setDate(4, proyectoServicio.getFechaEjecucion() != null ? Date.valueOf(proyectoServicio.getFechaEjecucion()) : new Date(System.currentTimeMillis()));
            stmt.setString(5, proyectoServicio.getEstado() != null ? proyectoServicio.getEstado().name() : EstadoProyectoServicio.PENDIENTE.name());
            stmt.setString(6, proyectoServicio.getFotografoDocumento());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar proyecto-servicio: " + e.getMessage());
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
            stmt.setDate(5, proyectoServicio.getFechaEjecucion() != null ? Date.valueOf(proyectoServicio.getFechaEjecucion()) : new Date(System.currentTimeMillis()));
            stmt.setString(6, proyectoServicio.getEstado() != null ? proyectoServicio.getEstado().name() : EstadoProyectoServicio.PENDIENTE.name());
            stmt.setString(7, proyectoServicio.getFotografoDocumento());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar proyecto-servicio: " + e.getMessage());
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
            System.err.println("Error al eliminar proyecto-servicio: " + e.getMessage());
            return false;
        }
    }
}
