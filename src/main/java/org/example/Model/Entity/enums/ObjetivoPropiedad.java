package org.example.Model.Entity.enums;

public enum ObjetivoPropiedad {
    Venta("Venta"),
    Arriendo("Arriendo"),
    Airbnb("Airbnb"),
    Vitrinismo("Vitrinismo");

    private final String label;

    ObjetivoPropiedad(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
