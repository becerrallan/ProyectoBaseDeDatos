package org.example.Model.Entity.enums;

public enum CategoriaServicio {
    Diseno_Interior("Diseño Interior"),
    Fotografia("Fotografía"),
    Limpieza("Limpieza"),
    Pintura("Pintura"),
    Transporte("Transporte"),
    Jardineria("Jardinería"),
    Plomeria("Plomería"),
    Electricidad("Electricidad");

    private final String label;

    CategoriaServicio(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
