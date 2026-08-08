package org.example.Model.Entity.enums;

public enum AmbienteArticulo {
    Sala("Sala"),
    Comedor("Comedor"),
    Cocina("Cocina"),
    Alcoba_Principal("Alcoba Principal"),
    Alcoba_Secundaria("Alcoba Secundaria"),
    Bano("Baño"),
    Terraza("Terraza"),
    Estudio("Estudio"),
    Jardin("Jardín");

    private final String label;

    AmbienteArticulo(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
