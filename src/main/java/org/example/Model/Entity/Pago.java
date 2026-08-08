package org.example.Model.Entity;

import org.example.Model.Entity.enums.EstadoPago;
import org.example.Model.Entity.enums.MetodoPago;
import org.example.Model.Entity.enums.TipoPago;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Pago {
    private String numeroFactura;
    private String proyectoCodigo;
    private BigDecimal monto;
    private MetodoPago metodo;
    private LocalDate fecha;
    private TipoPago tipo;
    private EstadoPago estado;

    public Pago() {
    }

    public Pago(String numeroFactura, String proyectoCodigo, BigDecimal monto, MetodoPago metodo,
                LocalDate fecha, TipoPago tipo, EstadoPago estado) {
        this.numeroFactura = numeroFactura;
        this.proyectoCodigo = proyectoCodigo;
        this.monto = monto;
        this.metodo = metodo;
        this.fecha = fecha;
        this.tipo = tipo;
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Pago{" +
                "numeroFactura='" + numeroFactura + '\'' +
                ", proyectoCodigo='" + proyectoCodigo + '\'' +
                ", monto=" + monto +
                ", metodo=" + metodo +
                ", fecha=" + fecha +
                ", tipo=" + tipo +
                ", estado=" + estado +
                '}';
    }

    public String getNumeroFactura() {
        return numeroFactura;
    }

    public void setNumeroFactura(String numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    public String getProyectoCodigo() {
        return proyectoCodigo;
    }

    public void setProyectoCodigo(String proyectoCodigo) {
        this.proyectoCodigo = proyectoCodigo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public MetodoPago getMetodo() {
        return metodo;
    }

    public void setMetodo(MetodoPago metodo) {
        this.metodo = metodo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public TipoPago getTipo() {
        return tipo;
    }

    public void setTipo(TipoPago tipo) {
        this.tipo = tipo;
    }

    public EstadoPago getEstado() {
        return estado;
    }

    public void setEstado(EstadoPago estado) {
        this.estado = estado;
    }
}
