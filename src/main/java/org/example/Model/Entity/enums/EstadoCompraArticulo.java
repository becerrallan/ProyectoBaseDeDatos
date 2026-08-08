package org.example.Model.Entity.enums;

public enum EstadoCompraArticulo {
    PENDIENTE("Pendiente"),
    COMPRADO("Comprado"),
    ALQUILADO("Alquilado"),
    DEVUELTO("Devuelto");

    private final String label;

    EstadoCompraArticulo(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
