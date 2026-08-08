package org.example.Model.Entity.enums;

public enum EstadoProyecto {
    SOLICITADO("Solicitado"),
    EN_VISITA("En Visita"),
    EN_EJECUCION("En Ejecución"),
    FINALIZADO("Finalizado"),
    CANCELADO("Cancelado");

    private final String label;

    EstadoProyecto(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
