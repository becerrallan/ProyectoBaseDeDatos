package org.example.Model.Entity.enums;

public enum EstadoPago {
    PENDIENTE("Pendiente"),
    PAGADO("Pagado"),
    ANULADO("Anulado");

    private final String label;

    EstadoPago(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
