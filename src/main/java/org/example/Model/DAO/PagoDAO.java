package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Pago;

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
                p.setMetodo(result.getString("metodo"));
                p.setFecha(result.getDate("fecha").toLocalDate());
                p.setTipo(result.getString("tipo"));
                p.setEstado(result.getString("estado"));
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
            stmt.setString(4, pago.getMetodo());
            stmt.setDate(5, Date.valueOf(pago.getFecha()));
            stmt.setString(6, pago.getTipo());
            stmt.setString(7, pago.getEstado());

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
            stmt.setString(4, pago.getMetodo());
            stmt.setDate(5, Date.valueOf(pago.getFecha()));
            stmt.setString(6, pago.getTipo());
            stmt.setString(7, pago.getEstado());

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
}
