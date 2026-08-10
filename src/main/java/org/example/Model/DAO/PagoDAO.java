package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Pago;
import org.example.Model.Entity.enums.EstadoPago;
import org.example.Model.Entity.enums.MetodoPago;
import org.example.Model.Entity.enums.TipoPago;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PagoDAO {

    public List<Pago> listarPagos() {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM listar_pagos()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Pago p = new Pago();
                p.setNumeroFactura(result.getString("numero_factura"));
                p.setProyectoCodigo(result.getString("proyecto_codigo"));
                p.setMonto(result.getBigDecimal("monto"));

                String met = result.getString("metodo");
                if (met != null) {
                    try { p.setMetodo(MetodoPago.valueOf(met.trim().replace(" ", "_"))); }
                    catch (Exception e) { p.setMetodo(MetodoPago.Efectivo); }
                }

                Date fecha = result.getDate("fecha");
                if (fecha != null) {
                    p.setFecha(fecha.toLocalDate());
                }

                String tip = result.getString("tipo");
                if (tip != null) {
                    try { p.setTipo(TipoPago.valueOf(tip.trim().replace(" ", "_"))); }
                    catch (Exception e) { p.setTipo(TipoPago.Abono); }
                }

                String est = result.getString("estado");
                if (est != null) {
                    try { p.setEstado(EstadoPago.valueOf(est.trim().toUpperCase())); }
                    catch (Exception e) { p.setEstado(EstadoPago.PENDIENTE); }
                }

                pagos.add(p);
            }

        } catch (SQLException e) {
            System.err.println("Error al listar pagos: " + e.getMessage());
        }
        return pagos;
    }

    public boolean insertarPago(Pago pago) {
        String sql = "CALL insertar_pago(?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, pago.getNumeroFactura());
            stmt.setString(2, pago.getProyectoCodigo());
            stmt.setBigDecimal(3, pago.getMonto());
            stmt.setString(4, valorMetodoPago(pago.getMetodo()));
            stmt.setDate(5, pago.getFecha() != null ? Date.valueOf(pago.getFecha()) : new Date(System.currentTimeMillis()));
            stmt.setString(6, pago.getTipo() != null ? pago.getTipo().toString() : TipoPago.Abono.toString());
            stmt.setString(7, pago.getEstado() != null ? pago.getEstado().name() : EstadoPago.PENDIENTE.name());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar pago: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarPago(Pago pago) {
        String sql = "CALL actualizar_pago(?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, pago.getNumeroFactura());
            stmt.setString(2, pago.getProyectoCodigo());
            stmt.setBigDecimal(3, pago.getMonto());
            stmt.setString(4, valorMetodoPago(pago.getMetodo()));
            stmt.setDate(5, pago.getFecha() != null ? Date.valueOf(pago.getFecha()) : new Date(System.currentTimeMillis()));
            stmt.setString(6, pago.getTipo() != null ? pago.getTipo().toString() : TipoPago.Abono.toString());
            stmt.setString(7, pago.getEstado() != null ? pago.getEstado().name() : EstadoPago.PENDIENTE.name());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar pago: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarPago(String numeroFactura) {
        String sql = "CALL eliminar_pago(?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, numeroFactura);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar pago: " + e.getMessage());
            return false;
        }
    }

    private String valorMetodoPago(MetodoPago metodo) {
        if (metodo == null) return "Efectivo";
        return switch (metodo) {
            case Tarjeta_Credito -> "Tarjeta Crédito";
            case Tarjeta_Debito -> "Tarjeta Débito";
            default -> metodo.toString();
        };
    }
}
