package org.example.Model.Entity;

import org.example.Model.Entity.enums.EstadoPropiedad;
import org.example.Model.Entity.enums.ObjetivoPropiedad;
import org.example.Model.Entity.enums.TipoPropiedad;

public class Propiedad {
    private int idPropiedad;
    private String direccion;
    private String ciudad;
    private String barrio;
    private TipoPropiedad tipo;
    private double m2;
    private int habitaciones;
    private int banos;
    private int estrato;
    private EstadoPropiedad estado;
    private boolean amoblada;
    private ObjetivoPropiedad objetivo;
    private long valorEstimado;
    private String clienteDocumento;

    public Propiedad() {
    }

    public Propiedad(int idPropiedad, String direccion, String ciudad, String barrio, TipoPropiedad tipo, double m2, int habitaciones, int banos, int estrato, EstadoPropiedad estado, boolean amoblada, ObjetivoPropiedad objetivo, long valorEstimado, String clienteDocumento) {
        this.idPropiedad = idPropiedad;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.barrio = barrio;
        this.tipo = tipo;
        this.m2 = m2;
        this.habitaciones = habitaciones;
        this.banos = banos;
        this.estrato = estrato;
        this.estado = estado;
        this.amoblada = amoblada;
        this.objetivo = objetivo;
        this.valorEstimado = valorEstimado;
        this.clienteDocumento = clienteDocumento;
    }

    public int getIdPropiedad() {
        return idPropiedad;
    }

    public void setIdPropiedad(int idPropiedad) {
        this.idPropiedad = idPropiedad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getBarrio() {
        return barrio;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }

    public TipoPropiedad getTipo() {
        return tipo;
    }

    public void setTipo(TipoPropiedad tipo) {
        this.tipo = tipo;
    }

    public double getM2() {
        return m2;
    }

    public void setM2(double m2) {
        this.m2 = m2;
    }

    public int getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(int habitaciones) {
        this.habitaciones = habitaciones;
    }

    public int getBanos() {
        return banos;
    }

    public void setBanos(int banos) {
        this.banos = banos;
    }

    public int getEstrato() {
        return estrato;
    }

    public void setEstrato(int estrato) {
        this.estrato = estrato;
    }

    public EstadoPropiedad getEstado() {
        return estado;
    }

    public void setEstado(EstadoPropiedad estado) {
        this.estado = estado;
    }

    public boolean isAmoblada() {
        return amoblada;
    }

    public void setAmoblada(boolean amoblada) {
        this.amoblada = amoblada;
    }

    public ObjetivoPropiedad getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(ObjetivoPropiedad objetivo) {
        this.objetivo = objetivo;
    }

    public long getValorEstimado() {
        return valorEstimado;
    }

    public void setValorEstimado(long valorEstimado) {
        this.valorEstimado = valorEstimado;
    }

    public String getClienteDocumento() {
        return clienteDocumento;
    }

    public void setClienteDocumento(String clienteDocumento) {
        this.clienteDocumento = clienteDocumento;
    }
}
