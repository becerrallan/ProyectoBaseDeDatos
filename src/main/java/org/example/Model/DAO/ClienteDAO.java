package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Cliente;
import org.example.Model.Entity.TipoCliente;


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
                c.setTipo_documento(result.getString("tipo_documento"));
                c.setNombre(result.getString("nombre"));
                c.setApellido(result.getString("apellido"));
                c.setTipo_cliente(TipoCliente.valueOf(result.getString("tipo_cliente")));
                c.setTelefono(result.getString("telefono"));
                c.setEmail(result.getString("email"));
                c.setCiudad(result.getString("ciudad"));
                c.setDireccion(result.getString("direccion"));
                c.setFecha(result.getDate("fecha_registro").toLocalDate());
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
            stmt.setString(2, cliente.getTipo_documento());
            stmt.setString(3, cliente.getNombre());
            stmt.setString(4, cliente.getApellido());
            stmt.setString(5, cliente.getTipo_cliente().name());
            stmt.setString(6, cliente.getTelefono());
            stmt.setString(7, cliente.getEmail());
            stmt.setString(8, cliente.getCiudad());
            stmt.setString(9, cliente.getDireccion());
            stmt.setDate(10, Date.valueOf(cliente.getFecha()));

            // Ejecutamos el procedimiento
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

            // Asignamos los parámetros respetando el orden del procedimiento
            stmt.setString(1, cliente.getDocumento());
            stmt.setString(2, cliente.getTipo_documento());
            stmt.setString(3, cliente.getNombre());
            stmt.setString(4, cliente.getApellido());


            stmt.setObject(5, cliente.getTipo_cliente().name());

            stmt.setString(6, cliente.getTelefono());
            stmt.setString(7, cliente.getEmail());
            stmt.setString(8, cliente.getCiudad());
            stmt.setString(9, cliente.getDireccion());

            // PASAR LA FECHA:
            // Convertimos el LocalDate moderno de Java a un java.sql.Date nativo de JDBC
            stmt.setDate(10, Date.valueOf(cliente.getFecha()));

            // Ejecutamos el procedimiento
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