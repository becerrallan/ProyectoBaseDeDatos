package org.example.Model.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Pago {
    private String numeroFactura;
    private String proyectoCodigo;
    private BigDecimal monto;
    private String metodo;
    private LocalDate fecha;
    private String tipo;
    private String estado;

    public Pago() {
    }

    public Pago(String numeroFactura, String proyectoCodigo, BigDecimal monto, String metodo,
                LocalDate fecha, String tipo, String estado) {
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
                ", metodo='" + metodo + '\'' +
                ", fecha=" + fecha +
                ", tipo='" + tipo + '\'' +
                ", estado='" + estado + '\'' +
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

    public String getMetodo() {
        return metodo;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
