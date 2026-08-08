package org.example.Model.Entity.enums;

public enum EstadoPropiedad {
    Disponible("Disponible"),
    Ocupada("Ocupada"),
    En_Remodelacion("En Remodelación"),
    Vendida("Vendida");

    private final String label;

    EstadoPropiedad(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
