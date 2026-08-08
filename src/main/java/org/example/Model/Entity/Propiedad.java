package org.example.Model.Entity;

public class Propiedad {
    private int idPropiedad;
    private String direccion;
    private String ciudad;
    private String barrio;
    private String tipo;
    private double m2;
    private int habitaciones;
    private int banos;
    private int estrato;
    private String estado;
    private boolean amoblada;
    private String objetivo;
    private long valorEstimado;
    private String clienteDocumento;

    public Propiedad() {
    }

    public Propiedad(int idPropiedad, String direccion, String ciudad, String barrio, String tipo, double m2, int habitaciones, int banos, int estrato, String estado, boolean amoblada, String objetivo, long valorEstimado, String clienteDocumento) {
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isAmoblada() {
        return amoblada;
    }

    public void setAmoblada(boolean amoblada) {
        this.amoblada = amoblada;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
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
