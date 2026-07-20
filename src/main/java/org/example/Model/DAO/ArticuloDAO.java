package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Articulo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArticuloDAO {

    public List<Articulo> listarArticulos() {
        List<Articulo> articulos = new ArrayList<>();
        String sql = "SELECT * FROM listar_articulos()";

        try (Connection conn = ConexionDB.obtenerConexion();
             CallableStatement stmt = conn.prepareCall(sql);
             ResultSet result = stmt.executeQuery()) {

            while (result.next()) {
                Articulo a = new Articulo();
                a.setIdArticulo(result.getInt("id_articulo"));
                a.setNombre(result.getString("nombre"));
                a.setCategoria(result.getString("categoria"));
                a.setAmbiente(result.getString("ambiente"));
                a.setCantidad(result.getInt("cantidad"));
                a.setPrecioUnitario(result.getBigDecimal("precio_unitario"));
                a.setEstadoCompra(result.getString("estado_compra"));
                a.setIdProyectoServicio(result.getInt("id_proyecto_servicio"));
                a.setProveedorNit(result.getString("proveedor_nit"));
                articulos.add(a);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar articulos: " + e.getMessage());
        }
        return articulos;
    }

    public boolean insertarArticulo(Articulo articulo) {
        String sql = "CALL insertar_articulo(?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, articulo.getNombre());
            stmt.setString(2, articulo.getCategoria());
            stmt.setString(3, articulo.getAmbiente());
            stmt.setInt(4, articulo.getCantidad());
            stmt.setBigDecimal(5, articulo.getPrecioUnitario());
            stmt.setString(6, articulo.getEstadoCompra());
            stmt.setInt(7, articulo.getIdProyectoServicio());
            stmt.setString(8, articulo.getProveedorNit());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar articulo: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarArticulo(Articulo articulo) {
        String sql = "CALL actualizar_articulo(?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, articulo.getIdArticulo());
            stmt.setString(2, articulo.getNombre());
            stmt.setString(3, articulo.getCategoria());
            stmt.setString(4, articulo.getAmbiente());
            stmt.setInt(5, articulo.getCantidad());
            stmt.setBigDecimal(6, articulo.getPrecioUnitario());
            stmt.setString(7, articulo.getEstadoCompra());
            stmt.setInt(8, articulo.getIdProyectoServicio());
            stmt.setString(9, articulo.getProveedorNit());

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar articulo: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarArticulo(int idArticulo) {
        String sql = "CALL eliminar_articulo(?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setInt(1, idArticulo);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar articulo: " + e.getMessage());
            return false;
        }
    }
}
