package org.example.Model.Entity;

import org.example.Model.Entity.enums.EstadoProyecto;
import org.example.Model.Entity.enums.PrioridadProyecto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Proyecto {
    private String codigo;
    private int idPropiedad;
    private String disenadoraDocumento;
    private LocalDate fechaSolicitud;
    private LocalDate fechaVisita;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private EstadoProyecto estado;
    private BigDecimal presupuesto;
    private BigDecimal costoFinal;
    private PrioridadProyecto prioridad;
    private String observaciones;

    public Proyecto() {
    }

    public Proyecto(String codigo, int idPropiedad, String disenadoraDocumento, LocalDate fechaSolicitud,
                    LocalDate fechaVisita, LocalDate fechaInicio, LocalDate fechaFin, EstadoProyecto estado,
                    BigDecimal presupuesto, BigDecimal costoFinal, PrioridadProyecto prioridad, String observaciones) {
        this.codigo = codigo;
        this.idPropiedad = idPropiedad;
        this.disenadoraDocumento = disenadoraDocumento;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaVisita = fechaVisita;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
        this.presupuesto = presupuesto;
        this.costoFinal = costoFinal;
        this.prioridad = prioridad;
        this.observaciones = observaciones;
    }

    @Override
    public String toString() {
        return "Proyecto{" +
                "codigo='" + codigo + '\'' +
                ", idPropiedad=" + idPropiedad +
                ", disenadoraDocumento='" + disenadoraDocumento + '\'' +
                ", fechaSolicitud=" + fechaSolicitud +
                ", fechaVisita=" + fechaVisita +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", estado=" + estado +
                ", presupuesto=" + presupuesto +
                ", costoFinal=" + costoFinal +
                ", prioridad=" + prioridad +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getIdPropiedad() {
        return idPropiedad;
    }

    public void setIdPropiedad(int idPropiedad) {
        this.idPropiedad = idPropiedad;
    }

    public String getDisenadoraDocumento() {
        return disenadoraDocumento;
    }

    public void setDisenadoraDocumento(String disenadoraDocumento) {
        this.disenadoraDocumento = disenadoraDocumento;
    }

    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDate fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public LocalDate getFechaVisita() {
        return fechaVisita;
    }

    public void setFechaVisita(LocalDate fechaVisita) {
        this.fechaVisita = fechaVisita;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public EstadoProyecto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProyecto estado) {
        this.estado = estado;
    }

    public BigDecimal getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(BigDecimal presupuesto) {
        this.presupuesto = presupuesto;
    }

    public BigDecimal getCostoFinal() {
        return costoFinal;
    }

    public void setCostoFinal(BigDecimal costoFinal) {
        this.costoFinal = costoFinal;
    }

    public PrioridadProyecto getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(PrioridadProyecto prioridad) {
        this.prioridad = prioridad;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
