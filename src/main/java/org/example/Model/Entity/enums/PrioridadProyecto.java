package org.example.Model.Entity.enums;

public enum PrioridadProyecto {
    BAJA("Baja"),
    MEDIA("Media"),
    ALTA("Alta"),
    URGENTE("Urgente");

    private final String label;

    PrioridadProyecto(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
