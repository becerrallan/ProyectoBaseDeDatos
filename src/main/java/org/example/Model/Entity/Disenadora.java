package org.example.Model.Entity;

import java.time.LocalDate;

public class Disenadora {
    private String documento;
    private String nombre;
    private String apellido;
    private String especialidad;
    private String telefono;
    private String email;
    private LocalDate fecha_ingreso;
    private int tarifa_hora;

    public Disenadora(){
    }


    public Disenadora(String documento, String nombre, String apellido, String especialidad, String telefono, String email, LocalDate fecha_ingreso, int tarifa_hora) {
        this.documento = documento;
        this.nombre = nombre;
        this.apellido = apellido;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.email = email;
        this.fecha_ingreso = fecha_ingreso;
        this.tarifa_hora = tarifa_hora;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getFecha_ingreso() {
        return fecha_ingreso;
    }

    public void setFecha_ingreso(LocalDate fecha_ingreso) {
        this.fecha_ingreso = fecha_ingreso;
    }

    public int getTarifa_hora() {
        return tarifa_hora;
    }

    public void setTarifa_hora(int tarifa_hora) {
        this.tarifa_hora = tarifa_hora;
    }
}
