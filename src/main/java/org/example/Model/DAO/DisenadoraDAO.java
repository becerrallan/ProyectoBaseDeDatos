package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.Disenadora;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;

public class DisenadoraDAO {

    public boolean insertarDisenadora(Disenadora disenadora ) {
        String sql = "call insertarDisenadora(?,?,?,?,?,?,?)";
        try (Connection conexion = ConexionDB.obtenerConexion();
             CallableStatement state = conexion.prepareCall(sql)) {

            state.setInt(1, disenadora.getDocumento());
            state.setString(2, disenadora.getNombre());
            state.setString(3, disenadora.getApellido());
            state.setString(4, disenadora.getTelefono());
            state.setString(5, disenadora.getEmail());
            state.setDate(6, Date.valueOf(disenadora.getFecha_ingreso()));
            state.setInt(7, disenadora.getTarifa_hora());

            state.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Ocurrio un error al insertar disenadora: " + e.getMessage());
            return false;
        }
    }

    public void eliminarDisenadora( int id){
        }



}
