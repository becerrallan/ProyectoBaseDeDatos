package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Proyecto;
import org.example.Model.Entity.enums.EstadoProyecto;
import org.example.Model.Entity.enums.PrioridadProyecto;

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

                Date fSolicitud = result.getDate("fecha_solicitud");
                if (fSolicitud != null) p.setFechaSolicitud(fSolicitud.toLocalDate());

                Date fVisita = result.getDate("fecha_visita");
                if (fVisita != null) p.setFechaVisita(fVisita.toLocalDate());

                Date fInicio = result.getDate("fecha_inicio");
                if (fInicio != null) p.setFechaInicio(fInicio.toLocalDate());

                Date fFin = result.getDate("fecha_fin");
                if (fFin != null) p.setFechaFin(fFin.toLocalDate());

                String est = result.getString("estado");
                if (est != null) {
                    try { p.setEstado(EstadoProyecto.valueOf(est.trim().toUpperCase())); }
                    catch (Exception e) { p.setEstado(EstadoProyecto.SOLICITADO); }
                }

                p.setPresupuesto(result.getBigDecimal("presupuesto"));
                p.setCostoFinal(result.getBigDecimal("costo_final"));

                String prio = result.getString("prioridad");
                if (prio != null) {
                    try { p.setPrioridad(PrioridadProyecto.valueOf(prio.trim().toUpperCase())); }
                    catch (Exception e) { p.setPrioridad(PrioridadProyecto.MEDIA); }
                }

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
            stmt.setDate(4, proyecto.getFechaSolicitud() != null ? Date.valueOf(proyecto.getFechaSolicitud()) : new Date(System.currentTimeMillis()));
            stmt.setDate(5, proyecto.getFechaVisita() != null ? Date.valueOf(proyecto.getFechaVisita()) : null);
            stmt.setDate(6, proyecto.getFechaInicio() != null ? Date.valueOf(proyecto.getFechaInicio()) : null);
            stmt.setDate(7, proyecto.getFechaFin() != null ? Date.valueOf(proyecto.getFechaFin()) : null);
            stmt.setString(8, proyecto.getEstado() != null ? proyecto.getEstado().name() : EstadoProyecto.SOLICITADO.name());
            stmt.setBigDecimal(9, proyecto.getPresupuesto());
            stmt.setBigDecimal(10, proyecto.getCostoFinal());
            stmt.setString(11, proyecto.getPrioridad() != null ? proyecto.getPrioridad().name() : PrioridadProyecto.MEDIA.name());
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
            stmt.setDate(4, proyecto.getFechaSolicitud() != null ? Date.valueOf(proyecto.getFechaSolicitud()) : new Date(System.currentTimeMillis()));
            stmt.setDate(5, proyecto.getFechaVisita() != null ? Date.valueOf(proyecto.getFechaVisita()) : null);
            stmt.setDate(6, proyecto.getFechaInicio() != null ? Date.valueOf(proyecto.getFechaInicio()) : null);
            stmt.setDate(7, proyecto.getFechaFin() != null ? Date.valueOf(proyecto.getFechaFin()) : null);
            stmt.setString(8, proyecto.getEstado() != null ? proyecto.getEstado().name() : EstadoProyecto.SOLICITADO.name());
            stmt.setBigDecimal(9, proyecto.getPresupuesto());
            stmt.setBigDecimal(10, proyecto.getCostoFinal());
            stmt.setString(11, proyecto.getPrioridad() != null ? proyecto.getPrioridad().name() : PrioridadProyecto.MEDIA.name());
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
