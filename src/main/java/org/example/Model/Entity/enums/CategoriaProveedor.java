package org.example.Model.Entity.enums;

public enum CategoriaProveedor {
    Muebles("Muebles"),
    Decoracion("Decoración"),
    Iluminacion("Iluminación"),
    Textiles("Textiles"),
    Electrodomesticos("Electrodomésticos"),
    Ferreteria("Ferretería"),
    Otros("Otros");

    private final String label;

    CategoriaProveedor(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
