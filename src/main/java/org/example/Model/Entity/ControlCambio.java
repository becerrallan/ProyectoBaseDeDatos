package org.example.Model.Entity;

import java.time.LocalDateTime;

public class ControlCambio {
    private int idCambio;
    private String usuario;
    private LocalDateTime fecha;
    private String accion;
    private String objeto;

    public ControlCambio() {
    }

    public ControlCambio(int idCambio, String usuario, LocalDateTime fecha, String accion, String objeto) {
        this.idCambio = idCambio;
        this.usuario = usuario;
        this.fecha = fecha;
        this.accion = accion;
        this.objeto = objeto;
    }

    @Override
    public String toString() {
        return "ControlCambio{" +
                "idCambio=" + idCambio +
                ", usuario='" + usuario + '\'' +
                ", fecha=" + fecha +
                ", accion='" + accion + '\'' +
                ", objeto='" + objeto + '\'' +
                '}';
    }

    public int getIdCambio() {
        return idCambio;
    }

    public void setIdCambio(int idCambio) {
        this.idCambio = idCambio;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getObjeto() {
        return objeto;
    }

    public void setObjeto(String objeto) {
        this.objeto = objeto;
    }
}
