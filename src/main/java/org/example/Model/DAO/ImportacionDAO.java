package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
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
 * Reparto de responsabilidades: esta clase se encarga unicamente de leer los archivos,
 * recorrer sus filas y llamar al procedimiento correspondiente. La conversion de tipos,
 * el manejo de nulos, la logica de insertar o actualizar, el vaciado de las tablas y el
 * reajuste de las secuencias viven en la base de datos, en el script
 * sql/05_procedimientos_importacion.sql.
 *
 * Se usan procedimientos propios (importar_*) y no los de alta habituales (insertar_*)
 * porque estos ultimos generan los identificadores automaticamente, y en una carga masiva
 * hay que conservar los que vienen en los archivos para que las claves foraneas entre
 * tablas sigan resolviendo.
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

    
    private static final Tabla[] TABLAS = {
        new Tabla("01_cliente.csv",           "cliente",           "CALL public.importar_cliente(?,?,?,?,?,?,?,?,?,?)"),
        new Tabla("02_propiedad.csv",         "propiedad",         "CALL public.importar_propiedad(?,?,?,?,?,?,?,?,?,?,?,?,?,?)"),
        new Tabla("03_disenadora.csv",        "disenadora",        "CALL public.importar_disenadora(?,?,?,?,?,?,?,?)"),
        new Tabla("04_fotografo.csv",         "fotografo",         "CALL public.importar_fotografo(?,?,?,?,?,?)"),
        new Tabla("05_proveedor.csv",         "proveedor",         "CALL public.importar_proveedor(?,?,?,?,?,?,?)"),
        new Tabla("06_servicio.csv",          "servicio",          "CALL public.importar_servicio(?,?,?,?,?)"),
        new Tabla("07_proyecto.csv",          "proyecto",          "CALL public.importar_proyecto(?,?,?,?,?,?,?,?,?,?,?,?)"),
        new Tabla("08_proyecto_servicio.csv", "proyecto_servicio", "CALL public.importar_proyecto_servicio(?,?,?,?,?,?,?)"),
        new Tabla("09_articulo.csv",          "articulo",          "CALL public.importar_articulo(?,?,?,?,?,?,?,?,?)"),
        new Tabla("10_pago.csv",              "pago",              "CALL public.importar_pago(?,?,?,?,?,?,?)")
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
                try (CallableStatement cs = conn.prepareCall("CALL public.vaciar_tablas_negocio()")) {
                    cs.execute();
                }
                emitir(log, "   Tablas vaciadas en orden inverso al de las claves foraneas.");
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
            try (CallableStatement cs = conn.prepareCall("CALL public.reajustar_secuencias()")) {
                cs.execute();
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
