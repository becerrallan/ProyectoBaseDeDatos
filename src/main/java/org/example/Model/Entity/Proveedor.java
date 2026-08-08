package org.example.Model.Entity;

import org.example.Model.Entity.enums.CategoriaProveedor;

public class Proveedor {
    private String nit;
    private String nombre;
    private CategoriaProveedor categoria;
    private String ciudad;
    private String telefono;
    private String email;
    private short calificacion;

    public Proveedor() {
    }

    public Proveedor(String nit, String nombre, CategoriaProveedor categoria, String ciudad,
                     String telefono, String email, short calificacion) {
        this.nit = nit;
        this.nombre = nombre;
        this.categoria = categoria;
        this.ciudad = ciudad;
        this.telefono = telefono;
        this.email = email;
        this.calificacion = calificacion;
    }

    @Override
    public String toString() {
        return "Proveedor{" +
                "nit='" + nit + '\'' +
                ", nombre='" + nombre + '\'' +
                ", categoria=" + categoria +
                ", ciudad='" + ciudad + '\'' +
                ", telefono='" + telefono + '\'' +
                ", email='" + email + '\'' +
                ", calificacion=" + calificacion +
                '}';
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public CategoriaProveedor getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaProveedor categoria) {
        this.categoria = categoria;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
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

    public short getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(short calificacion) {
        this.calificacion = calificacion;
    }
}
