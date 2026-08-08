package org.example.Model.Entity;

import org.example.Model.Entity.enums.EstadoProyectoServicio;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProyectoServicio {
    private int idProyectoServicio;
    private String proyectoCodigo;
    private int idServicio;
    private BigDecimal costo;
    private LocalDate fechaEjecucion;
    private EstadoProyectoServicio estado;
    private String fotografoDocumento;

    public ProyectoServicio() {
    }

    public ProyectoServicio(int idProyectoServicio, String proyectoCodigo, int idServicio,
                            BigDecimal costo, LocalDate fechaEjecucion, EstadoProyectoServicio estado,
                            String fotografoDocumento) {
        this.idProyectoServicio = idProyectoServicio;
        this.proyectoCodigo = proyectoCodigo;
        this.idServicio = idServicio;
        this.costo = costo;
        this.fechaEjecucion = fechaEjecucion;
        this.estado = estado;
        this.fotografoDocumento = fotografoDocumento;
    }

    @Override
    public String toString() {
        return "ProyectoServicio{" +
                "idProyectoServicio=" + idProyectoServicio +
                ", proyectoCodigo='" + proyectoCodigo + '\'' +
                ", idServicio=" + idServicio +
                ", costo=" + costo +
                ", fechaEjecucion=" + fechaEjecucion +
                ", estado=" + estado +
                ", fotografoDocumento='" + fotografoDocumento + '\'' +
                '}';
    }

    public int getIdProyectoServicio() {
        return idProyectoServicio;
    }

    public void setIdProyectoServicio(int idProyectoServicio) {
        this.idProyectoServicio = idProyectoServicio;
    }

    public String getProyectoCodigo() {
        return proyectoCodigo;
    }

    public void setProyectoCodigo(String proyectoCodigo) {
        this.proyectoCodigo = proyectoCodigo;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    public LocalDate getFechaEjecucion() {
        return fechaEjecucion;
    }

    public void setFechaEjecucion(LocalDate fechaEjecucion) {
        this.fechaEjecucion = fechaEjecucion;
    }

    public EstadoProyectoServicio getEstado() {
        return estado;
    }

    public void setEstado(EstadoProyectoServicio estado) {
        this.estado = estado;
    }

    public String getFotografoDocumento() {
        return fotografoDocumento;
    }

    public void setFotografoDocumento(String fotografoDocumento) {
        this.fotografoDocumento = fotografoDocumento;
    }
}
