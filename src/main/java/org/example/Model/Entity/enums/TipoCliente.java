package org.example.Model.Entity.enums;

public enum TipoCliente {
    Particular("Particular"),
    Inmobiliaria("Inmobiliaria"),
    Propietario("Propietario"),
    Inversionista("Inversionista");

    private final String label;

    TipoCliente(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
