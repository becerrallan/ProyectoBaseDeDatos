package org.example.Model.Entity;

import java.math.BigDecimal;

public class Fotografo {
    private String documento;
    private String nombre;
    private String telefono;
    private String email;
    private BigDecimal tarifaSesion;
    private String portafolioUrl;

    public Fotografo() {
    }

    public Fotografo(String documento, String nombre, String telefono, String email,
                     BigDecimal tarifaSesion, String portafolioUrl) {
        this.documento = documento;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.tarifaSesion = tarifaSesion;
        this.portafolioUrl = portafolioUrl;
    }

    @Override
    public String toString() {
        return "Fotografo{" +
                "documento='" + documento + '\'' +
                ", nombre='" + nombre + '\'' +
                ", telefono='" + telefono + '\'' +
                ", email='" + email + '\'' +
                ", tarifaSesion=" + tarifaSesion +
                ", portafolioUrl='" + portafolioUrl + '\'' +
                '}';
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public BigDecimal getTarifaSesion() {
        return tarifaSesion;
    }

    public void setTarifaSesion(BigDecimal tarifaSesion) {
        this.tarifaSesion = tarifaSesion;
    }

    public String getPortafolioUrl() {
        return portafolioUrl;
    }

    public void setPortafolioUrl(String portafolioUrl) {
        this.portafolioUrl = portafolioUrl;
    }
}
