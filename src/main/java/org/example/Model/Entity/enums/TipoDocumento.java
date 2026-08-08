package org.example.Model.Entity.enums;

public enum TipoDocumento {
    CEDULA("Cédula"),
    RUC("RUC"),
    PASAPORTE("Pasaporte");

    private final String label;

    TipoDocumento(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
