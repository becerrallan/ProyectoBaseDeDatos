package org.example.Model.Entity.enums;

public enum EspecialidadDisenadora {
    Minimalista("Minimalista"),
    Clasico("Clásico"),
    Moderno("Moderno"),
    Escandinavo("Escandinavo"),
    Industrial("Industrial"),
    Bohemio("Bohemio"),
    Contemporaneo("Contemporáneo"),
    Rustico("Rústico");

    private final String label;

    EspecialidadDisenadora(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
