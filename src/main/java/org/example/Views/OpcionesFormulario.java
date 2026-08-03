package org.example.Views;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Clase utilitaria centralizada con todas las opciones predefinidas
 * para formularios de la interfaz gráfica.
 * Garantiza la integridad y limpieza de los datos antes de enviarlos a PostgreSQL.
 */
public final class OpcionesFormulario {

    private OpcionesFormulario() {} // No instanciable

    // =====================================================================
    // CLIENTE
    // =====================================================================
    public static final String[] TIPOS_DOCUMENTO = {"CÉDULA", "RUC", "PASAPORTE"};

    // =====================================================================
    // PROPIEDAD
    // =====================================================================
    public static final String[] TIPOS_PROPIEDAD = {
        "Casa", "Apartamento", "Loft", "Penthouse", "Local Comercial", "Oficina", "Finca"
    };

    public static final String[] ESTADOS_PROPIEDAD = {
        "Disponible", "Ocupada", "En Remodelación", "Vendida"
    };

    public static final String[] OBJETIVOS_PROPIEDAD = {
        "Venta", "Arriendo", "Airbnb", "Vitrinismo"
    };

    public static final String[] ESTRATOS = {"1", "2", "3", "4", "5", "6"};

    public static final String[] SI_NO = {"Sí", "No"};

    // =====================================================================
    // PROYECTO
    // =====================================================================
    public static final String[] ESTADOS_PROYECTO = {
        "SOLICITADO", "EN_VISITA", "EN_EJECUCION", "FINALIZADO", "CANCELADO"
    };

    public static final String[] PRIORIDADES_PROYECTO = {
        "BAJA", "MEDIA", "ALTA", "URGENTE"
    };

    // =====================================================================
    // SERVICIO
    // =====================================================================
    public static final String[] CATEGORIAS_SERVICIO = {
        "Diseño Interior", "Fotografía", "Limpieza", "Pintura",
        "Transporte", "Jardinería", "Plomería", "Electricidad"
    };

    // =====================================================================
    // PROVEEDOR
    // =====================================================================
    public static final String[] CATEGORIAS_PROVEEDOR = {
        "Muebles", "Decoración", "Iluminación", "Textiles",
        "Electrodomésticos", "Ferretería", "Otros"
    };

    public static final String[] CALIFICACIONES = {"1", "2", "3", "4", "5"};

    // =====================================================================
    // ARTÍCULO
    // =====================================================================
    public static final String[] CATEGORIAS_ARTICULO = {
        "Mueble", "Cuadro", "Alfombra", "Iluminación",
        "Accesorio", "Textil", "Electrodoméstico"
    };

    public static final String[] AMBIENTES_ARTICULO = {
        "Sala", "Comedor", "Cocina", "Alcoba Principal",
        "Alcoba Secundaria", "Baño", "Terraza", "Estudio", "Jardín"
    };

    public static final String[] ESTADOS_COMPRA_ARTICULO = {
        "PENDIENTE", "COMPRADO", "ALQUILADO", "DEVUELTO"
    };

    // =====================================================================
    // PAGO
    // =====================================================================
    public static final String[] METODOS_PAGO = {
        "Efectivo", "Transferencia", "Tarjeta Crédito", "Tarjeta Débito", "Cheque"
    };

    public static final String[] TIPOS_PAGO = {
        "Abono", "Pago Total", "Anticipo"
    };

    public static final String[] ESTADOS_PAGO = {
        "PENDIENTE", "PAGADO", "ANULADO"
    };

    // =====================================================================
    // PROYECTO - SERVICIO
    // =====================================================================
    public static final String[] ESTADOS_PROYECTO_SERVICIO = {
        "PENDIENTE", "EN_PROGRESO", "COMPLETADO", "CANCELADO"
    };

    // =====================================================================
    // DISEÑADORA
    // =====================================================================
    public static final String[] ESPECIALIDADES_DISENADORA = {
        "Minimalista", "Clásico", "Moderno", "Escandinavo",
        "Industrial", "Bohemio", "Contemporáneo", "Rústico"
    };

    // =====================================================================
    // PROVINCIAS Y CIUDADES DE ECUADOR
    // =====================================================================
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

    /**
     * Retorna un array con los nombres de todas las provincias de Ecuador.
     */
    public static String[] getProvincias() {
        return PROVINCIAS_CIUDADES.keySet().toArray(new String[0]);
    }

    /**
     * Retorna las ciudades correspondientes a la provincia proporcionada.
     * Si la provincia no existe, retorna un array vacío.
     */
    public static String[] getCiudadesPorProvincia(String provincia) {
        String[] ciudades = PROVINCIAS_CIUDADES.get(provincia);
        return ciudades != null ? ciudades : new String[0];
    }

    /**
     * @deprecated Usar getProvincias() en su lugar.
     */
    public static String[] getDepartamentos() {
        return getProvincias();
    }

    /**
     * @deprecated Usar getCiudadesPorProvincia() en su lugar.
     */
    public static String[] getCiudadesPorDepartamento(String departamento) {
        return getCiudadesPorProvincia(departamento);
    }
}
