package org.example.Model.Entity;

import org.example.Model.Entity.enums.CategoriaServicio;

import java.math.BigDecimal;

public class Servicio {
    private int idServicio;
    private String nombre;
    private CategoriaServicio categoria;
    private BigDecimal precioBase;
    private int duracionEstimadaDias;

    public Servicio() {
    }

    public Servicio(int idServicio, String nombre, CategoriaServicio categoria, BigDecimal precioBase, int duracionEstimadaDias) {
        this.idServicio = idServicio;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioBase = precioBase;
        this.duracionEstimadaDias = duracionEstimadaDias;
    }

    @Override
    public String toString() {
        return "Servicio{" +
                "idServicio=" + idServicio +
                ", nombre='" + nombre + '\'' +
                ", categoria=" + categoria +
                ", precioBase=" + precioBase +
                ", duracionEstimadaDias=" + duracionEstimadaDias +
                '}';
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public CategoriaServicio getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaServicio categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    public int getDuracionEstimadaDias() {
        return duracionEstimadaDias;
    }

    public void setDuracionEstimadaDias(int duracionEstimadaDias) {
        this.duracionEstimadaDias = duracionEstimadaDias;
    }
}
