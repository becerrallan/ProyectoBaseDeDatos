package org.example.Model.Entity.enums;

public enum TipoPago {
    Abono("Abono"),
    Pago_Total("Pago Total"),
    Anticipo("Anticipo");

    private final String label;

    TipoPago(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
