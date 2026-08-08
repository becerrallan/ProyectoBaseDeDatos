package org.example.Model.Entity.enums;

public enum CategoriaArticulo {
    Mueble("Mueble"),
    Cuadro("Cuadro"),
    Alfombra("Alfombra"),
    Iluminacion("Iluminación"),
    Accesorio("Accesorio"),
    Textil("Textil"),
    Electrodomestico("Electrodoméstico");

    private final String label;

    CategoriaArticulo(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
