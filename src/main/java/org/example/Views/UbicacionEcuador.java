package org.example.Views;

import java.util.LinkedHashMap;
import java.util.Map;

public final class UbicacionEcuador {

    private UbicacionEcuador() {}

    private static final Map<String, String[]> PROVINCIAS_CIUDADES = new LinkedHashMap<>();

    static {
        PROVINCIAS_CIUDADES.put("Azuay", new String[]{"Cuenca", "Gualaceo", "Paute", "Santa Isabel", "Sígsig", "Girón"});
        PROVINCIAS_CIUDADES.put("Bolívar", new String[]{"Guaranda", "San Miguel", "Chimbo", "Caluma", "Echeandía"});
        PROVINCIAS_CIUDADES.put("Cañar", new String[]{"Azogues", "La Troncal", "Cañar", "El Tambo", "Déleg"});
        PROVINCIAS_CIUDADES.put("Carchi", new String[]{"Tulcán", "San Gabriel", "El Ángel", "Mira", "Bolívar"});
        PROVINCIAS_CIUDADES.put("Chimborazo", new String[]{"Riobamba", "Alausí", "Guamote", "Guano", "Colta"});
        PROVINCIAS_CIUDADES.put("Cotopaxi", new String[]{"Latacunga", "La Maná", "Salcedo", "Pujilí", "Saquisilí"});
        PROVINCIAS_CIUDADES.put("El Oro", new String[]{"Machala", "Pasaje", "Santa Rosa", "Huaquillas", "Piñas", "Zaruma"});
        PROVINCIAS_CIUDADES.put("Esmeraldas", new String[]{"Esmeraldas", "Atacames", "Quinindé", "Muisne", "Rioverde"});
        PROVINCIAS_CIUDADES.put("Galápagos", new String[]{"Puerto Ayora", "Puerto Baquerizo Moreno", "Puerto Villamil"});
        PROVINCIAS_CIUDADES.put("Guayas", new String[]{"Guayaquil", "Durán", "Samborondón", "Milagro", "Daule", "Naranjal", "Playas", "Balzar", "Yaguachi", "El Triunfo"});
        PROVINCIAS_CIUDADES.put("Imbabura", new String[]{"Ibarra", "Otavalo", "Cotacachi", "Atuntaqui", "Pimampiro"});
        PROVINCIAS_CIUDADES.put("Loja", new String[]{"Loja", "Catamayo", "Macará", "Saraguro", "Cariamanga"});
        PROVINCIAS_CIUDADES.put("Los Ríos", new String[]{"Babahoyo", "Quevedo", "Vinces", "Ventanas", "Puebloviejo", "Mocache"});
        PROVINCIAS_CIUDADES.put("Manabí", new String[]{"Portoviejo", "Manta", "Chone", "Jipijapa", "Montecristi", "El Carmen", "Pedernales", "Bahía de Caráquez"});
        PROVINCIAS_CIUDADES.put("Morona Santiago", new String[]{"Macas", "Sucúa", "Gualaquiza", "Limón Indanza", "Santiago"});
        PROVINCIAS_CIUDADES.put("Napo", new String[]{"Tena", "Archidona", "El Chaco", "Baeza"});
        PROVINCIAS_CIUDADES.put("Orellana", new String[]{"El Coca", "La Joya de los Sachas", "Loreto", "Dayuma"});
        PROVINCIAS_CIUDADES.put("Pastaza", new String[]{"Puyo", "Mera", "Santa Clara", "Arajuno"});
        PROVINCIAS_CIUDADES.put("Pichincha", new String[]{"Quito", "Sangolquí", "Cayambe", "Machachi", "Tabacundo"});
        PROVINCIAS_CIUDADES.put("Santa Elena", new String[]{"Santa Elena", "La Libertad", "Salinas", "Manglaralto"});
        PROVINCIAS_CIUDADES.put("Santo Domingo de los Tsáchilas", new String[]{"Santo Domingo", "Alluriquín", "Luz de América"});
        PROVINCIAS_CIUDADES.put("Sucumbíos", new String[]{"Nueva Loja", "Shushufindi", "Cascales", "Lumbaquí"});
        PROVINCIAS_CIUDADES.put("Tungurahua", new String[]{"Ambato", "Baños de Agua Santa", "Pelileo", "Píllaro", "Quero"});
        PROVINCIAS_CIUDADES.put("Zamora Chinchipe", new String[]{"Zamora", "Yantzaza", "Zumbi", "El Pangui", "Yacuambi"});
    }

    public static String[] getProvincias() {
        return PROVINCIAS_CIUDADES.keySet().toArray(new String[0]);
    }

    public static String[] getCiudadesPorProvincia(String provincia) {
        String[] ciudades = PROVINCIAS_CIUDADES.get(provincia);
        return ciudades != null ? ciudades : new String[0];
    }
}
