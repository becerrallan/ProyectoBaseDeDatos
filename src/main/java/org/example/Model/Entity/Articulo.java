package org.example.Model.Entity;

import java.math.BigDecimal;

public class Articulo {
    private int idArticulo;
    private String nombre;
    private String categoria;
    private String ambiente;
    private int cantidad;
    private BigDecimal precioUnitario;
    private String estadoCompra;
    private int idProyectoServicio;
    private String proveedorNit;

    public Articulo() {
    }

    public Articulo(int idArticulo, String nombre, String categoria, String ambiente, int cantidad,
                    BigDecimal precioUnitario, String estadoCompra, int idProyectoServicio, String proveedorNit) {
        this.idArticulo = idArticulo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.ambiente = ambiente;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.estadoCompra = estadoCompra;
        this.idProyectoServicio = idProyectoServicio;
        this.proveedorNit = proveedorNit;
    }

    @Override
    public String toString() {
        return "Articulo{" +
                "idArticulo=" + idArticulo +
                ", nombre='" + nombre + '\'' +
                ", categoria='" + categoria + '\'' +
                ", ambiente='" + ambiente + '\'' +
                ", cantidad=" + cantidad +
                ", precioUnitario=" + precioUnitario +
                ", estadoCompra='" + estadoCompra + '\'' +
                ", idProyectoServicio=" + idProyectoServicio +
                ", proveedorNit='" + proveedorNit + '\'' +
                '}';
    }

    public int getIdArticulo() {
        return idArticulo;
    }

    public void setIdArticulo(int idArticulo) {
        this.idArticulo = idArticulo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getAmbiente() {
        return ambiente;
    }

    public void setAmbiente(String ambiente) {
        this.ambiente = ambiente;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public String getEstadoCompra() {
        return estadoCompra;
    }

    public void setEstadoCompra(String estadoCompra) {
        this.estadoCompra = estadoCompra;
    }

    public int getIdProyectoServicio() {
        return idProyectoServicio;
    }

    public void setIdProyectoServicio(int idProyectoServicio) {
        this.idProyectoServicio = idProyectoServicio;
    }

    public String getProveedorNit() {
        return proveedorNit;
    }

    public void setProveedorNit(String proveedorNit) {
        this.proveedorNit = proveedorNit;
    }
}
