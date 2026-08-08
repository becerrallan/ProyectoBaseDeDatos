package org.example.Model.Entity.enums;

public enum MetodoPago {
    Efectivo("Efectivo"),
    Transferencia("Transferencia"),
    Tarjeta_Credito("Tarjeta de Crédito"),
    Tarjeta_Debito("Tarjeta de Débito"),
    Cheque("Cheque");

    private final String label;

    MetodoPago(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
