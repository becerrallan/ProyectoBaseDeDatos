package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Carga masiva de los archivos derivados de la normalizacion (formato CSV) hacia la
 * base de datos.
 *
 * Los archivos se leen en el orden que imponen las claves foraneas y TODA la carga se
 * ejecuta dentro de una sola transaccion: si un solo registro falla, no queda nada a
 * medias en la base.
 *
 * Nota de diseño: a diferencia del resto de los DAO, aqui se usan sentencias INSERT
 * directas y no los procedimientos almacenados insertar_*. El motivo es que esos
 * procedimientos generan los identificadores automaticamente, y en una carga masiva hay
 * que conservar los ID que vienen en los archivos para que las claves foraneas entre
 * tablas sigan resolviendo. Al terminar se reajustan las secuencias.
 */
public class ImportacionDAO {

    /** Resultado de una importacion, para que la vista lo muestre. */
    public static class Resultado {
        public boolean exito = false;
        public String mensaje = "";
        public int totalInsertados = 0;
        public final Map<String, Integer> porTabla = new LinkedHashMap<>();
    }

    /** Definicion de cada archivo: orden, nombre y sentencia de insercion. */
    private static class Tabla {
        final String archivo;
        final String nombre;
        final String sql;
        Tabla(String archivo, String nombre, String sql) {
            this.archivo = archivo;
            this.nombre = nombre;
            this.sql = sql;
        }
    }

    /**
     * El orden de este arreglo ES el orden de carga. Cada '?' se envia como texto y se
     * convierte en la propia sentencia con ::tipo, que es la misma tecnica que usan los
     * demas DAO del proyecto para los tipos ENUM.
     */
    private static final Tabla[] TABLAS = {
        new Tabla("01_cliente.csv", "cliente",
            "INSERT INTO public.cliente (documento, tipo_documento, nombre, apellido, tipo_cliente, " +
            "telefono, email, ciudad, direccion, fecha_registro) VALUES " +
            "(?, ?::public.tipo_documento_enum, ?, ?, ?::public.tipo_cliente_enum, ?, ?, ?, ?, ?::date) " +
            "ON CONFLICT (documento) DO UPDATE SET tipo_documento = EXCLUDED.tipo_documento, " +
            "nombre = EXCLUDED.nombre, apellido = EXCLUDED.apellido, tipo_cliente = EXCLUDED.tipo_cliente, " +
            "telefono = EXCLUDED.telefono, email = EXCLUDED.email, ciudad = EXCLUDED.ciudad, " +
            "direccion = EXCLUDED.direccion, fecha_registro = EXCLUDED.fecha_registro"),

        new Tabla("02_propiedad.csv", "propiedad",
            "INSERT INTO public.propiedad (id_propiedad, direccion, ciudad, barrio, tipo, m2, " +
            "habitaciones, banos, estrato, estado, amoblada, objetivo, valor_estimado, cliente_documento) VALUES " +
            "(?::integer, ?, ?, ?, ?::public.tipo_propiedad_enum, ?::numeric, ?::smallint, ?::smallint, " +
            "?::smallint, ?::public.estado_propiedad_enum, ?::boolean, ?::public.objetivo_propiedad_enum, " +
            "?::numeric, ?) ON CONFLICT (id_propiedad) DO UPDATE SET direccion = EXCLUDED.direccion, " +
            "ciudad = EXCLUDED.ciudad, barrio = EXCLUDED.barrio, tipo = EXCLUDED.tipo, m2 = EXCLUDED.m2, " +
            "habitaciones = EXCLUDED.habitaciones, banos = EXCLUDED.banos, estrato = EXCLUDED.estrato, " +
            "estado = EXCLUDED.estado, amoblada = EXCLUDED.amoblada, objetivo = EXCLUDED.objetivo, " +
            "valor_estimado = EXCLUDED.valor_estimado, cliente_documento = EXCLUDED.cliente_documento"),

        new Tabla("03_disenadora.csv", "disenadora",
            "INSERT INTO public.disenadora (documento, nombre, apellido, especialidad, telefono, email, " +
            "fecha_ingreso, tarifa_hora) VALUES " +
            "(?, ?, ?, ?::public.especialidad_disenadora_enum, ?, ?, ?::date, ?::numeric) " +
            "ON CONFLICT (documento) DO UPDATE SET nombre = EXCLUDED.nombre, apellido = EXCLUDED.apellido, " +
            "especialidad = EXCLUDED.especialidad, telefono = EXCLUDED.telefono, email = EXCLUDED.email, " +
            "fecha_ingreso = EXCLUDED.fecha_ingreso, tarifa_hora = EXCLUDED.tarifa_hora"),

        new Tabla("04_fotografo.csv", "fotografo",
            "INSERT INTO public.fotografo (documento, nombre, telefono, email, tarifa_sesion, portafolio_url) " +
            "VALUES (?, ?, ?, ?, ?::numeric, ?) ON CONFLICT (documento) DO UPDATE SET " +
            "nombre = EXCLUDED.nombre, telefono = EXCLUDED.telefono, email = EXCLUDED.email, " +
            "tarifa_sesion = EXCLUDED.tarifa_sesion, portafolio_url = EXCLUDED.portafolio_url"),

        new Tabla("05_proveedor.csv", "proveedor",
            "INSERT INTO public.proveedor (nit, nombre, categoria, ciudad, telefono, email, calificacion) " +
            "VALUES (?, ?, ?::public.categoria_proveedor_enum, ?, ?, ?, ?::smallint) " +
            "ON CONFLICT (nit) DO UPDATE SET nombre = EXCLUDED.nombre, categoria = EXCLUDED.categoria, " +
            "ciudad = EXCLUDED.ciudad, telefono = EXCLUDED.telefono, email = EXCLUDED.email, " +
            "calificacion = EXCLUDED.calificacion"),

        new Tabla("06_servicio.csv", "servicio",
            "INSERT INTO public.servicio (id_servicio, nombre, categoria, precio_base, duracion_estimada_dias) " +
            "VALUES (?::integer, ?, ?::public.categoria_servicio_enum, ?::numeric, ?::smallint) " +
            "ON CONFLICT (id_servicio) DO UPDATE SET nombre = EXCLUDED.nombre, " +
            "categoria = EXCLUDED.categoria, precio_base = EXCLUDED.precio_base, " +
            "duracion_estimada_dias = EXCLUDED.duracion_estimada_dias"),

        new Tabla("07_proyecto.csv", "proyecto",
            "INSERT INTO public.proyecto (codigo, id_propiedad, disenadora_documento, fecha_solicitud, " +
            "fecha_visita, fecha_inicio, fecha_fin, estado, presupuesto, costo_final, prioridad, observaciones) VALUES " +
            "(?, ?::integer, ?, ?::date, ?::date, ?::date, ?::date, ?::public.estado_proyecto_enum, " +
            "?::numeric, ?::numeric, ?::public.prioridad_proyecto_enum, ?) " +
            "ON CONFLICT (codigo) DO UPDATE SET id_propiedad = EXCLUDED.id_propiedad, " +
            "disenadora_documento = EXCLUDED.disenadora_documento, fecha_solicitud = EXCLUDED.fecha_solicitud, " +
            "fecha_visita = EXCLUDED.fecha_visita, fecha_inicio = EXCLUDED.fecha_inicio, " +
            "fecha_fin = EXCLUDED.fecha_fin, estado = EXCLUDED.estado, presupuesto = EXCLUDED.presupuesto, " +
            "costo_final = EXCLUDED.costo_final, prioridad = EXCLUDED.prioridad, " +
            "observaciones = EXCLUDED.observaciones"),

        new Tabla("08_proyecto_servicio.csv", "proyecto_servicio",
            "INSERT INTO public.proyecto_servicio (id_proyecto_servicio, proyecto_codigo, id_servicio, costo, " +
            "fecha_ejecucion, estado, fotografo_documento) VALUES " +
            "(?::integer, ?, ?::integer, ?::numeric, ?::date, ?::public.estado_proyecto_servicio_enum, ?) " +
            "ON CONFLICT (id_proyecto_servicio) DO UPDATE SET proyecto_codigo = EXCLUDED.proyecto_codigo, " +
            "id_servicio = EXCLUDED.id_servicio, costo = EXCLUDED.costo, " +
            "fecha_ejecucion = EXCLUDED.fecha_ejecucion, estado = EXCLUDED.estado, " +
            "fotografo_documento = EXCLUDED.fotografo_documento"),

        new Tabla("09_articulo.csv", "articulo",
            "INSERT INTO public.articulo (id_articulo, nombre, categoria, ambiente, cantidad, precio_unitario, " +
            "estado_compra, id_proyecto_servicio, proveedor_nit) VALUES " +
            "(?::integer, ?, ?::public.categoria_articulo_enum, ?::public.ambiente_articulo_enum, ?::integer, " +
            "?::numeric, ?::public.estado_compra_articulo_enum, ?::integer, ?) " +
            "ON CONFLICT (id_articulo) DO UPDATE SET nombre = EXCLUDED.nombre, categoria = EXCLUDED.categoria, " +
            "ambiente = EXCLUDED.ambiente, cantidad = EXCLUDED.cantidad, " +
            "precio_unitario = EXCLUDED.precio_unitario, estado_compra = EXCLUDED.estado_compra, " +
            "id_proyecto_servicio = EXCLUDED.id_proyecto_servicio, proveedor_nit = EXCLUDED.proveedor_nit"),

        new Tabla("10_pago.csv", "pago",
            "INSERT INTO public.pago (numero_factura, proyecto_codigo, monto, metodo, fecha, tipo, estado) VALUES " +
            "(?, ?, ?::numeric, ?::public.metodo_pago_enum, ?::date, ?::public.tipo_pago_enum, " +
            "?::public.estado_pago_enum) ON CONFLICT (numero_factura) DO UPDATE SET " +
            "proyecto_codigo = EXCLUDED.proyecto_codigo, monto = EXCLUDED.monto, metodo = EXCLUDED.metodo, " +
            "fecha = EXCLUDED.fecha, tipo = EXCLUDED.tipo, estado = EXCLUDED.estado")
    };

    /** Borrado previo: orden inverso al de carga, para no violar las claves foraneas. */
    private static final String[] ORDEN_BORRADO = {
        "pago", "articulo", "proyecto_servicio", "proyecto", "servicio",
        "proveedor", "fotografo", "disenadora", "propiedad", "cliente"
    };

    /** Tablas con clave primaria autoincremental cuya secuencia hay que reajustar. */
    private static final String[][] SECUENCIAS = {
        {"propiedad", "id_propiedad"},
        {"servicio", "id_servicio"},
        {"proyecto_servicio", "id_proyecto_servicio"},
        {"articulo", "id_articulo"}
    };

    /**
     * Importa los diez archivos CSV de la carpeta indicada.
     *
     * @param carpeta       carpeta que contiene los archivos 01_cliente.csv ... 10_pago.csv
     * @param limpiarAntes  si es true, vacia las tablas de negocio antes de cargar
     * @param log           receptor de los mensajes de avance (puede ser null)
     */
    public Resultado importar(File carpeta, boolean limpiarAntes, Consumer<String> log) {
        Resultado resultado = new Resultado();
        Connection conn = null;

        try {
            // Se valida que esten los diez archivos ANTES de tocar la base
            List<String> faltantes = new ArrayList<>();
            for (Tabla t : TABLAS) {
                if (!new File(carpeta, t.archivo).isFile()) {
                    faltantes.add(t.archivo);
                }
            }
            if (!faltantes.isEmpty()) {
                resultado.mensaje = "Faltan archivos en la carpeta seleccionada: " + String.join(", ", faltantes);
                return resultado;
            }

            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);   // inicio de la transaccion

            if (limpiarAntes) {
                emitir(log, "Vaciando las tablas de negocio...");
                try (Statement st = conn.createStatement()) {
                    for (String tabla : ORDEN_BORRADO) {
                        int borrados = st.executeUpdate("DELETE FROM public." + tabla);
                        emitir(log, "   " + tabla + ": " + borrados + " registros eliminados");
                    }
                }
            }

            for (Tabla t : TABLAS) {
                File archivo = new File(carpeta, t.archivo);
                List<String[]> filas = leerCsv(archivo);

                if (filas.isEmpty()) {
                    emitir(log, "AVISO  " + t.archivo + " no tiene cabecera. Se omite.");
                    continue;
                }

                int columnasEsperadas = contarParametros(t.sql);
                String[] cabecera = filas.get(0);
                if (cabecera.length != columnasEsperadas) {
                    throw new SQLException("El archivo " + t.archivo + " tiene " + cabecera.length +
                            " columnas y se esperaban " + columnasEsperadas +
                            ". Revise que corresponda a la tabla " + t.nombre + ".");
                }

                int insertados = 0;
                try (PreparedStatement ps = conn.prepareStatement(t.sql)) {
                    for (int i = 1; i < filas.size(); i++) {   // se salta la cabecera
                        String[] fila = filas.get(i);
                        if (esFilaVacia(fila)) continue;

                        for (int c = 0; c < columnasEsperadas; c++) {
                            String valor = (c < fila.length) ? fila[c] : null;
                            if (valor != null && valor.trim().isEmpty()) valor = null;
                            ps.setString(c + 1, valor);
                        }
                        ps.addBatch();
                        insertados++;
                    }
                    ps.executeBatch();
                }

                resultado.porTabla.put(t.nombre, insertados);
                resultado.totalInsertados += insertados;
                emitir(log, "OK     " + t.nombre + ": " + insertados + " registros");
            }

            // Las secuencias deben quedar por encima del ultimo ID cargado, o el proximo
            // alta desde la aplicacion chocaria con una clave primaria ya existente.
            emitir(log, "Reajustando las secuencias de las claves autoincrementales...");
            try (Statement st = conn.createStatement()) {
                for (String[] s : SECUENCIAS) {
                    st.execute(
                        "SELECT setval(pg_get_serial_sequence('public." + s[0] + "', '" + s[1] + "'), " +
                        "COALESCE((SELECT MAX(" + s[1] + ") FROM public." + s[0] + "), 1))");
                }
            }

            conn.commit();               // confirma toda la carga
            resultado.exito = true;
            resultado.mensaje = "Importacion completada: " + resultado.totalInsertados +
                                " registros insertados o actualizados en " + resultado.porTabla.size() + " tablas.";
            emitir(log, resultado.mensaje);

        } catch (SQLException | IOException e) {
            resultado.exito = false;
            resultado.mensaje = mensajeAmigable(e);
            emitir(log, "ERROR  " + e.getMessage());
            if (conn != null) {
                try {
                    emitir(log, "Haciendo ROLLBACK: la base queda como estaba antes de importar.");
                    conn.rollback();
                } catch (SQLException ex) {
                    emitir(log, "ERROR  No se pudo revertir la transaccion: " + ex.getMessage());
                }
            }
            // Nada quedó cargado porque toda la operación se revierte.
            resultado.totalInsertados = 0;
            resultado.porTabla.clear();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    System.err.println("Error al cerrar conexion en ImportacionDAO: " + ex.getMessage());
                }
            }
        }
        return resultado;
    }

    private void emitir(Consumer<String> log, String mensaje) {
        if (log != null) log.accept(mensaje);
    }

    private String mensajeAmigable(Exception error) {
        if (error instanceof SQLException sqlError) {
            SQLException detalle = sqlError.getNextException();
            String estado = detalle != null ? detalle.getSQLState() : sqlError.getSQLState();
            String mensaje = detalle != null ? detalle.getMessage() : sqlError.getMessage();
            if ("23503".equals(estado)) {
                return "La carga contiene una relación inexistente. Revise el orden y las claves foráneas de los CSV.\n" + mensaje;
            }
            if ("23505".equals(estado)) {
                return "Se encontró una clave duplicada que no pudo combinarse. Revise la clave primaria indicada.\n" + mensaje;
            }
            if ("22P02".equals(estado) || "22007".equals(estado)) {
                return "Un archivo contiene un número, fecha o valor de catálogo inválido.\n" + mensaje;
            }
        }
        return "Error durante la importación: " + error.getMessage();
    }

    private boolean esFilaVacia(String[] fila) {
        for (String v : fila) {
            if (v != null && !v.trim().isEmpty()) return false;
        }
        return true;
    }

    /** Cuenta los marcadores de parametro de una sentencia. */
    private int contarParametros(String sql) {
        int n = 0;
        for (int i = 0; i < sql.length(); i++) {
            if (sql.charAt(i) == '?') n++;
        }
        return n;
    }

    /**
     * Lector de CSV. Soporta campos entre comillas dobles, comas dentro del campo y
     * comillas escapadas como "". Se implementa aqui para no agregar dependencias
     * nuevas al proyecto.
     */
    private List<String[]> leerCsv(File archivo) throws IOException {
        String contenido = new String(Files.readAllBytes(archivo.toPath()), StandardCharsets.UTF_8);
        if (contenido.startsWith("﻿")) {          // marca de orden de bytes
            contenido = contenido.substring(1);
        }

        List<String[]> filas = new ArrayList<>();
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreComillas = false;

        for (int i = 0; i < contenido.length(); i++) {
            char c = contenido.charAt(i);

            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < contenido.length() && contenido.charAt(i + 1) == '"') {
                        campo.append('"');
                        i++;
                    } else {
                        entreComillas = false;
                    }
                } else {
                    campo.append(c);
                }
                continue;
            }

            if (c == '"') {
                entreComillas = true;
            } else if (c == ',') {
                campos.add(campo.toString());
                campo.setLength(0);
            } else if (c == '\n') {
                campos.add(campo.toString());
                campo.setLength(0);
                filas.add(campos.toArray(new String[0]));
                campos.clear();
            } else if (c != '\r') {
                campo.append(c);
            }
        }

        if (campo.length() > 0 || !campos.isEmpty()) {
            campos.add(campo.toString());
            filas.add(campos.toArray(new String[0]));
        }
        return filas;
    }
}
