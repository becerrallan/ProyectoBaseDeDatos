package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Proyecto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProyectoDAO {

    public List<Proyecto> listarProyectos() {
        List<Proyecto> proyectos = new ArrayList<>();
        String sql = "SELECT * FROM listar_proyectos()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Proyecto p = new Proyecto();
                p.setCodigo(result.getString("codigo"));
                p.setIdPropiedad(result.getInt("id_propiedad"));
                p.setDisenadoraDocumento(result.getString("disenadora_documento"));
                p.setFechaSolicitud(result.getDate("fecha_solicitud").toLocalDate());

                // Las fechas opcionales pueden ser null
                Date fechaVisita = result.getDate("fecha_visita");
                p.setFechaVisita(fechaVisita != null ? fechaVisita.toLocalDate() : null);

                Date fechaInicio = result.getDate("fecha_inicio");
                p.setFechaInicio(fechaInicio != null ? fechaInicio.toLocalDate() : null);

                Date fechaFin = result.getDate("fecha_fin");
                p.setFechaFin(fechaFin != null ? fechaFin.toLocalDate() : null);

                p.setEstado(result.getString("estado"));
                p.setPresupuesto(result.getBigDecimal("presupuesto"));
                p.setCostoFinal(result.getBigDecimal("costo_final"));
                p.setPrioridad(result.getString("prioridad"));
                p.setObservaciones(result.getString("observaciones"));
                proyectos.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar proyectos: " + e.getMessage());
        }
        return proyectos;
    }

    public boolean insertarProyecto(Proyecto proyecto) {
        String sql = "CALL insertar_proyecto(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, proyecto.getCodigo());
            stmt.setInt(2, proyecto.getIdPropiedad());
            stmt.setString(3, proyecto.getDisenadoraDocumento());
            stmt.setDate(4, Date.valueOf(proyecto.getFechaSolicitud()));
            stmt.setDate(5, proyecto.getFechaVisita() != null ? Date.valueOf(proyecto.getFechaVisita()) : null);
            stmt.setDate(6, proyecto.getFechaInicio() != null ? Date.valueOf(proyecto.getFechaInicio()) : null);
            stmt.setDate(7, proyecto.getFechaFin() != null ? Date.valueOf(proyecto.getFechaFin()) : null);
            stmt.setString(8, proyecto.getEstado());
            stmt.setBigDecimal(9, proyecto.getPresupuesto());
            stmt.setBigDecimal(10, proyecto.getCostoFinal());
            stmt.setString(11, proyecto.getPrioridad());
            stmt.setString(12, proyecto.getObservaciones());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar proyecto: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarProyecto(Proyecto proyecto) {
        String sql = "CALL actualizar_proyecto(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, proyecto.getCodigo());
            stmt.setInt(2, proyecto.getIdPropiedad());
            stmt.setString(3, proyecto.getDisenadoraDocumento());
            stmt.setDate(4, Date.valueOf(proyecto.getFechaSolicitud()));
            stmt.setDate(5, proyecto.getFechaVisita() != null ? Date.valueOf(proyecto.getFechaVisita()) : null);
            stmt.setDate(6, proyecto.getFechaInicio() != null ? Date.valueOf(proyecto.getFechaInicio()) : null);
            stmt.setDate(7, proyecto.getFechaFin() != null ? Date.valueOf(proyecto.getFechaFin()) : null);
            stmt.setString(8, proyecto.getEstado());
            stmt.setBigDecimal(9, proyecto.getPresupuesto());
            stmt.setBigDecimal(10, proyecto.getCostoFinal());
            stmt.setString(11, proyecto.getPrioridad());
            stmt.setString(12, proyecto.getObservaciones());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar proyecto: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarProyecto(String codigo) {
        String sql = "CALL eliminar_proyecto(?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, codigo);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar proyecto: " + e.getMessage());
            return false;
        }
    }
}
