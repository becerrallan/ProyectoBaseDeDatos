package org.example.Model.Entity.enums;

public enum EstadoProyectoServicio {
    PENDIENTE("Pendiente"),
    EN_PROGRESO("En Progreso"),
    COMPLETADO("Completado"),
    CANCELADO("Cancelado");

    private final String label;

    EstadoProyectoServicio(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
