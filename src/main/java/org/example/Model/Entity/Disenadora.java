package org.example.Model.Entity;

import org.example.Model.Entity.enums.EspecialidadDisenadora;

import java.time.LocalDate;

public class Disenadora {
    private String documento;
    private String nombre;
    private String apellido;
    private EspecialidadDisenadora especialidad;
    private String telefono;
    private String email;
    private LocalDate fechaIngreso;
    private int tarifaHora;

    public Disenadora() {
    }

    public Disenadora(String documento, String nombre, String apellido, EspecialidadDisenadora especialidad, String telefono, String email, LocalDate fechaIngreso, int tarifaHora) {
        this.documento = documento;
        this.nombre = nombre;
        this.apellido = apellido;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.email = email;
        this.fechaIngreso = fechaIngreso;
        this.tarifaHora = tarifaHora;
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

    public EspecialidadDisenadora getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(EspecialidadDisenadora especialidad) {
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

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public int getTarifaHora() {
        return tarifaHora;
    }

    public void setTarifaHora(int tarifaHora) {
        this.tarifaHora = tarifaHora;
    }
}
