package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Proveedor;
import org.example.Model.Entity.enums.CategoriaProveedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO {

    public List<Proveedor> listarProveedor() {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM listar_proveedores()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Proveedor p = new Proveedor();
                p.setNit(result.getString("nit"));
                p.setNombre(result.getString("nombre"));

                String cat = result.getString("categoria");
                if (cat != null) {
                    try { p.setCategoria(CategoriaProveedor.valueOf(cat.trim().replace(" ", "_"))); }
                    catch (Exception e) { p.setCategoria(CategoriaProveedor.Muebles); }
                }

                p.setCiudad(result.getString("ciudad"));
                p.setTelefono(result.getString("telefono"));
                p.setEmail(result.getString("email"));
                p.setCalificacion(result.getShort("calificacion"));
                proveedores.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar proveedores: " + e.getMessage());
        }
        return proveedores;
    }

    public boolean insertarProveedor(Proveedor proveedor) {
        String sql = "CALL insertar_proveedor(?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, proveedor.getNit());
            stmt.setString(2, proveedor.getNombre());
            stmt.setString(3, proveedor.getCategoria() != null ? proveedor.getCategoria().toString() : CategoriaProveedor.Muebles.toString());
            stmt.setString(4, proveedor.getCiudad());
            stmt.setString(5, proveedor.getTelefono());
            stmt.setString(6, proveedor.getEmail());
            stmt.setShort(7, proveedor.getCalificacion());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar proveedor: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarProveedor(Proveedor proveedor) {
        String sql = "CALL actualizar_proveedor(?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, proveedor.getNit());
            stmt.setString(2, proveedor.getNombre());
            stmt.setString(3, proveedor.getCategoria() != null ? proveedor.getCategoria().toString() : CategoriaProveedor.Muebles.toString());
            stmt.setString(4, proveedor.getCiudad());
            stmt.setString(5, proveedor.getTelefono());
            stmt.setString(6, proveedor.getEmail());
            stmt.setShort(7, proveedor.getCalificacion());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar proveedor: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarProveedor(String nit) {
        String sql = "CALL eliminar_proveedor(?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, nit);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar proveedor: " + e.getMessage());
            return false;
        }
    }
}
