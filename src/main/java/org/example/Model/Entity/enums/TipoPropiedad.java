package org.example.Model.Entity.enums;

public enum TipoPropiedad {
    Casa("Casa"),
    Apartamento("Apartamento"),
    Loft("Loft"),
    Penthouse("Penthouse"),
    Local_Comercial("Local Comercial"),
    Oficina("Oficina"),
    Finca("Finca");

    private final String label;

    TipoPropiedad(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
