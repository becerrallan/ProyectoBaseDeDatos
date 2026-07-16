package org.example.Model.Entity;

public class Propiedad {
    private int id_propiedad;
    private String direcccion;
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
    private long valor_estimado;
    private String cliente_documento;

    public Propiedad(int id_propiedad, String direcccion, String ciudad, String barrio, String tipo, double m2, int habitaciones, int banos, int estrato, String estado, boolean amoblada, String objetivo, long valor_estimado, String cliente_documento) {
        this.id_propiedad = id_propiedad;
        this.direcccion = direcccion;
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
        this.valor_estimado = valor_estimado;
        this.cliente_documento = cliente_documento;
    }

    public int getId_propiedad() {
        return id_propiedad;
    }

    public void setId_propiedad(int id_propiedad) {
        this.id_propiedad = id_propiedad;
    }

    public String getDirecccion() {
        return direcccion;
    }

    public void setDirecccion(String direcccion) {
        this.direcccion = direcccion;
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

    public long getValor_estimado() {
        return valor_estimado;
    }

    public void setValor_estimado(long valor_estimado) {
        this.valor_estimado = valor_estimado;
    }

    public String getCliente_documento() {
        return cliente_documento;
    }

    public void setCliente_documento(String cliente_documento) {
        this.cliente_documento = cliente_documento;
    }
}
