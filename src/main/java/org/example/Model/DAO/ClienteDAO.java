package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Cliente;
import org.example.Model.Entity.enums.TipoCliente;
import org.example.Model.Entity.enums.TipoDocumento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> listarClientes(){
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT * FROM listar_clientes()";

        try (Connection conn = ConexionDB.obtenerConexion();
            CallableStatement stmt = conn.prepareCall(sql);
            ResultSet result = stmt.executeQuery()) {

            while( result.next()){
                Cliente c = new Cliente();
                c.setDocumento(result.getString("documento"));
                String tdStr = result.getString("tipo_documento");
                if (tdStr != null) {
                    try { c.setTipoDocumento(TipoDocumento.valueOf(tdStr.toUpperCase().replace("É", "E"))); }
                    catch (Exception e) { c.setTipoDocumento(TipoDocumento.CEDULA); }
                }
                c.setNombre(result.getString("nombre"));
                c.setApellido(result.getString("apellido"));
                String tcStr = result.getString("tipo_cliente");
                if (tcStr != null) {
                    try { c.setTipoCliente(TipoCliente.valueOf(tcStr)); }
                    catch (Exception e) { c.setTipoCliente(TipoCliente.Particular); }
                }
                c.setTelefono(result.getString("telefono"));
                c.setEmail(result.getString("email"));
                c.setCiudad(result.getString("ciudad"));
                c.setDireccion(result.getString("direccion"));
                Date fechaReg = result.getDate("fecha_registro");
                if (fechaReg != null) {
                    c.setFecha(fechaReg.toLocalDate());
                }
                clientes.add(c);
            }
        } catch (SQLException e){
            System.err.println("Error al listar clientes: " + e.getMessage());
        }
        return clientes;
    }

    public boolean insertarCliente(Cliente cliente) {
        String sql = "CALL insertar_cliente(?,?, ?, ?, ?::tipo_cliente_enum, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, cliente.getDocumento());
            stmt.setString(2, cliente.getTipoDocumento() != null ? cliente.getTipoDocumento().name() : TipoDocumento.CEDULA.name());
            stmt.setString(3, cliente.getNombre());
            stmt.setString(4, cliente.getApellido());
            stmt.setString(5, cliente.getTipoCliente() != null ? cliente.getTipoCliente().name() : TipoCliente.Particular.name());
            stmt.setString(6, cliente.getTelefono());
            stmt.setString(7, cliente.getEmail());
            stmt.setString(8, cliente.getCiudad());
            stmt.setString(9, cliente.getDireccion());
            stmt.setDate(10, cliente.getFecha() != null ? Date.valueOf(cliente.getFecha()) : new Date(System.currentTimeMillis()));

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al insertar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarCliente(Cliente cliente) {
        String sql = "CALL actualizar_cliente(?, ?, ?, ?, ?::tipo_cliente_enum, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, cliente.getDocumento());
            stmt.setString(2, cliente.getTipoDocumento() != null ? cliente.getTipoDocumento().name() : TipoDocumento.CEDULA.name());
            stmt.setString(3, cliente.getNombre());
            stmt.setString(4, cliente.getApellido());
            stmt.setObject(5, cliente.getTipoCliente() != null ? cliente.getTipoCliente().name() : TipoCliente.Particular.name());
            stmt.setString(6, cliente.getTelefono());
            stmt.setString(7, cliente.getEmail());
            stmt.setString(8, cliente.getCiudad());
            stmt.setString(9, cliente.getDireccion());
            stmt.setDate(10, cliente.getFecha() != null ? Date.valueOf(cliente.getFecha()) : new Date(System.currentTimeMillis()));

            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar cliente: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCliente(String documento) {
        String sql = "CALL eliminar_cliente(?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement stmt = conexion.prepareCall(sql)) {

            stmt.setString(1, documento);
            stmt.execute();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar cliente: " + e.getMessage());
            return false;
        }

    }
}