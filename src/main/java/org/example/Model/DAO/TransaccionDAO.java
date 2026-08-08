package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Pago;
import org.example.Model.Entity.Proyecto;
import org.example.Model.Entity.ProyectoServicio;
import org.example.Model.Entity.enums.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class TransaccionDAO {

    /**
     * Proceso transaccional completo:
     * 1. Inserta el Proyecto.
     * 2. Inserta los Servicios del Proyecto.
     * 3. Inserta el Pago Inicial.
     * Todo se ejecuta bajo una misma transacción (commit/rollback).
     */
    public boolean registrarProyectoCompleto(Proyecto proyecto, List<ProyectoServicio> servicios, Pago pagoInicial) {
        Connection conn = null;
        PreparedStatement psProyecto = null;
        PreparedStatement psServicio = null;
        PreparedStatement psPago = null;

        String sqlProyecto = "INSERT INTO proyecto (codigo, id_propiedad, disenadora_documento, fecha_solicitud, " +
                "fecha_visita, fecha_inicio, fecha_fin, estado, presupuesto, costo_final, prioridad, observaciones) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlServicio = "INSERT INTO proyecto_servicio (proyecto_codigo, id_servicio, costo, fecha_ejecucion, estado, fotografo_documento) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        String sqlPago = "INSERT INTO pago (numero_factura, proyecto_codigo, monto, metodo, fecha, tipo, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            conn = ConexionDB.obtenerConexion();
            // Iniciar la transacción
            conn.setAutoCommit(false);

            // 1. Insertar Proyecto
            psProyecto = conn.prepareStatement(sqlProyecto);
            psProyecto.setString(1, proyecto.getCodigo());
            psProyecto.setInt(2, proyecto.getIdPropiedad());
            psProyecto.setString(3, proyecto.getDisenadoraDocumento());
            psProyecto.setDate(4, proyecto.getFechaSolicitud() != null ? java.sql.Date.valueOf(proyecto.getFechaSolicitud()) : null);
            psProyecto.setDate(5, proyecto.getFechaVisita() != null ? java.sql.Date.valueOf(proyecto.getFechaVisita()) : null);
            psProyecto.setDate(6, proyecto.getFechaInicio() != null ? java.sql.Date.valueOf(proyecto.getFechaInicio()) : null);
            psProyecto.setDate(7, proyecto.getFechaFin() != null ? java.sql.Date.valueOf(proyecto.getFechaFin()) : null);
            psProyecto.setString(8, proyecto.getEstado() != null ? proyecto.getEstado().name() : null);
            psProyecto.setBigDecimal(9, proyecto.getPresupuesto());
            psProyecto.setBigDecimal(10, proyecto.getCostoFinal());
            psProyecto.setString(11, proyecto.getPrioridad() != null ? proyecto.getPrioridad().name() : null);
            psProyecto.setString(12, proyecto.getObservaciones());
            psProyecto.executeUpdate();

            // 2. Insertar Servicios
            if (servicios != null && !servicios.isEmpty()) {
                psServicio = conn.prepareStatement(sqlServicio);
                for (ProyectoServicio ps : servicios) {
                    psServicio.setString(1, proyecto.getCodigo()); // Aseguramos que tengan el código del proyecto recién creado
                    psServicio.setInt(2, ps.getIdServicio());
                    psServicio.setBigDecimal(3, ps.getCosto());
                    psServicio.setDate(4, ps.getFechaEjecucion() != null ? java.sql.Date.valueOf(ps.getFechaEjecucion()) : null);
                    psServicio.setString(5, ps.getEstado() != null ? ps.getEstado().name() : null);
                    psServicio.setString(6, ps.getFotografoDocumento() != null && !ps.getFotografoDocumento().trim().isEmpty() ? ps.getFotografoDocumento() : null);
                    psServicio.addBatch();
                }
                psServicio.executeBatch();
            }

            // 3. Insertar Pago Inicial
            if (pagoInicial != null) {
                psPago = conn.prepareStatement(sqlPago);
                psPago.setString(1, pagoInicial.getNumeroFactura());
                psPago.setString(2, proyecto.getCodigo()); // Vincular al proyecto
                psPago.setBigDecimal(3, pagoInicial.getMonto());
                psPago.setString(4, pagoInicial.getMetodo() != null ? pagoInicial.getMetodo().name() : null);
                psPago.setDate(5, pagoInicial.getFecha() != null ? java.sql.Date.valueOf(pagoInicial.getFecha()) : null);
                psPago.setString(6, pagoInicial.getTipo() != null ? pagoInicial.getTipo().name() : null);
                psPago.setString(7, pagoInicial.getEstado() != null ? pagoInicial.getEstado().name() : null);
                psPago.executeUpdate();
            }

            // Confirmar la transacción
            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Error en la transacción registrarProyectoCompleto: " + e.getMessage());
            if (conn != null) {
                try {
                    System.err.println("Haciendo ROLLBACK de la transacción...");
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            // Restaurar auto-commit y cerrar recursos
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    if (psProyecto != null) psProyecto.close();
                    if (psServicio != null) psServicio.close();
                    if (psPago != null) psPago.close();
                    conn.close();
                } catch (SQLException ex) {
                    System.err.println("Error al cerrar conexión en TransaccionDAO: " + ex.getMessage());
                }
            }
        }
    }
}
