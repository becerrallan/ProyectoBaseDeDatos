package org.example.Model.DAO;

import org.example.Model.Entity.Disenadora;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;

public class DisenadoraDAO {
    private Connection conexion;

    public DisenadoraDAO(Connection conexion) {
        this.conexion = conexion;
    }

    public void insertarDisenadora(Disenadora disenadora ) throws SQLException {
        String sql = "call insertarDisenadora(?,?,?,?,?,?,?)";
        CallableStatement state = conexion.prepareCall(sql);

        state.setInt(1, disenadora.getDocumento());
        state.setString(2, disenadora.getNombre());
        state.setString(3,disenadora.getApellido());
        state.setString(4, disenadora.getTelefono());
        state.setString(5, disenadora.getEmail());
        state.setDate(6, Date.valueOf(disenadora.getFecha_ingreso()));
        state.setInt(7, disenadora.getTarifa_hora());

        state.execute();


    }

    public void eliminarDisenadora(){}

    public Connection getConexion() {
        return conexion;
    }

    public void setConexion(Connection conexion) {
        this.conexion = conexion;
    }
}
