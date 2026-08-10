package org.example.Model.DAO;

import org.example.Conexion.ConexionDB;
import org.example.Model.Entity.*;
import org.example.Model.Entity.enums.*;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Ejecuta las búsquedas de los módulos en PostgreSQL.
 * La interfaz no filtra colecciones en memoria: cada consulta llama a una
 * función fn_buscar_* definida en sql/04_funciones_busqueda.sql.
 */
public class BusquedaDAO {

    public List<Cliente> buscarClientes(String termino) {
        return consultar("fn_buscar_clientes", termino, result -> {
            Cliente cliente = new Cliente();
            cliente.setDocumento(result.getString("documento"));
            cliente.setTipoDocumento(parseEnum(TipoDocumento.class,
                    result.getString("tipo_documento"), TipoDocumento.CÉDULA));
            cliente.setNombre(result.getString("nombre"));
            cliente.setApellido(result.getString("apellido"));
            cliente.setTipoCliente(parseEnum(TipoCliente.class,
                    result.getString("tipo_cliente"), TipoCliente.Particular));
            cliente.setTelefono(result.getString("telefono"));
            cliente.setEmail(result.getString("email"));
            cliente.setCiudad(result.getString("ciudad"));
            cliente.setDireccion(result.getString("direccion"));
            Date fecha = result.getDate("fecha_registro");
            if (fecha != null) cliente.setFecha(fecha.toLocalDate());
            return cliente;
        });
    }

    public List<Propiedad> buscarPropiedades(String termino) {
        return consultar("fn_buscar_propiedades", termino, result -> {
            Propiedad propiedad = new Propiedad();
            propiedad.setIdPropiedad(result.getInt("id_propiedad"));
            propiedad.setDireccion(result.getString("direccion"));
            propiedad.setCiudad(result.getString("ciudad"));
            propiedad.setBarrio(result.getString("barrio"));
            propiedad.setTipo(parseEnum(TipoPropiedad.class,
                    result.getString("tipo"), TipoPropiedad.Casa));
            propiedad.setM2(result.getDouble("m2"));
            propiedad.setHabitaciones(result.getInt("habitaciones"));
            propiedad.setBanos(result.getInt("banos"));
            propiedad.setEstrato(result.getInt("estrato"));
            propiedad.setEstado(parseEnum(EstadoPropiedad.class,
                    result.getString("estado"), EstadoPropiedad.Disponible));
            propiedad.setAmoblada(result.getBoolean("amoblada"));
            propiedad.setObjetivo(parseEnum(ObjetivoPropiedad.class,
                    result.getString("objetivo"), ObjetivoPropiedad.Venta));
            propiedad.setValorEstimado(result.getLong("valor_estimado"));
            propiedad.setClienteDocumento(result.getString("cliente_documento"));
            return propiedad;
        });
    }

    public List<Proyecto> buscarProyectos(String termino) {
        return consultar("fn_buscar_proyectos", termino, result -> {
            Proyecto proyecto = new Proyecto();
            proyecto.setCodigo(result.getString("codigo"));
            proyecto.setIdPropiedad(result.getInt("id_propiedad"));
            proyecto.setDisenadoraDocumento(result.getString("disenadora_documento"));
            Date fechaSolicitud = result.getDate("fecha_solicitud");
            Date fechaVisita = result.getDate("fecha_visita");
            Date fechaInicio = result.getDate("fecha_inicio");
            Date fechaFin = result.getDate("fecha_fin");
            if (fechaSolicitud != null) proyecto.setFechaSolicitud(fechaSolicitud.toLocalDate());
            if (fechaVisita != null) proyecto.setFechaVisita(fechaVisita.toLocalDate());
            if (fechaInicio != null) proyecto.setFechaInicio(fechaInicio.toLocalDate());
            if (fechaFin != null) proyecto.setFechaFin(fechaFin.toLocalDate());
            proyecto.setEstado(parseEnum(EstadoProyecto.class,
                    result.getString("estado"), EstadoProyecto.SOLICITADO));
            proyecto.setPresupuesto(result.getBigDecimal("presupuesto"));
            proyecto.setCostoFinal(result.getBigDecimal("costo_final"));
            proyecto.setPrioridad(parseEnum(PrioridadProyecto.class,
                    result.getString("prioridad"), PrioridadProyecto.MEDIA));
            proyecto.setObservaciones(result.getString("observaciones"));
            return proyecto;
        });
    }

    public List<Servicio> buscarServicios(String termino) {
        return consultar("fn_buscar_servicios", termino, result -> {
            Servicio servicio = new Servicio();
            servicio.setIdServicio(result.getInt("id_servicio"));
            servicio.setNombre(result.getString("nombre"));
            servicio.setCategoria(parseEnum(CategoriaServicio.class,
                    result.getString("categoria"), CategoriaServicio.Diseno_Interior));
            servicio.setPrecioBase(result.getBigDecimal("precio_base"));
            servicio.setDuracionEstimadaDias(result.getInt("duracion_estimada_dias"));
            return servicio;
        });
    }

    public List<Articulo> buscarArticulos(String termino) {
        return consultar("fn_buscar_articulos", termino, result -> {
            Articulo articulo = new Articulo();
            articulo.setIdArticulo(result.getInt("id_articulo"));
            articulo.setNombre(result.getString("nombre"));
            articulo.setCategoria(parseEnum(CategoriaArticulo.class,
                    result.getString("categoria"), CategoriaArticulo.Mueble));
            articulo.setAmbiente(parseEnum(AmbienteArticulo.class,
                    result.getString("ambiente"), AmbienteArticulo.Sala));
            articulo.setCantidad(result.getInt("cantidad"));
            articulo.setPrecioUnitario(result.getBigDecimal("precio_unitario"));
            articulo.setEstadoCompra(parseEnum(EstadoCompraArticulo.class,
                    result.getString("estado_compra"), EstadoCompraArticulo.PENDIENTE));
            articulo.setIdProyectoServicio(result.getInt("id_proyecto_servicio"));
            articulo.setProveedorNit(result.getString("proveedor_nit"));
            return articulo;
        });
    }

    public List<Proveedor> buscarProveedores(String termino) {
        return consultar("fn_buscar_proveedores", termino, result -> {
            Proveedor proveedor = new Proveedor();
            proveedor.setNit(result.getString("nit"));
            proveedor.setNombre(result.getString("nombre"));
            proveedor.setCategoria(parseEnum(CategoriaProveedor.class,
                    result.getString("categoria"), CategoriaProveedor.Muebles));
            proveedor.setCiudad(result.getString("ciudad"));
            proveedor.setTelefono(result.getString("telefono"));
            proveedor.setEmail(result.getString("email"));
            proveedor.setCalificacion(result.getShort("calificacion"));
            return proveedor;
        });
    }

    public List<Fotografo> buscarFotografos(String termino) {
        return consultar("fn_buscar_fotografos", termino, result -> {
            Fotografo fotografo = new Fotografo();
            fotografo.setDocumento(result.getString("documento"));
            fotografo.setNombre(result.getString("nombre"));
            fotografo.setTelefono(result.getString("telefono"));
            fotografo.setEmail(result.getString("email"));
            fotografo.setTarifaSesion(result.getBigDecimal("tarifa_sesion"));
            fotografo.setPortafolioUrl(result.getString("portafolio_url"));
            return fotografo;
        });
    }

    public List<Disenadora> buscarDisenadoras(String termino) {
        return consultar("fn_buscar_disenadoras", termino, result -> {
            Disenadora disenadora = new Disenadora();
            disenadora.setDocumento(result.getString("documento"));
            disenadora.setNombre(result.getString("nombre"));
            disenadora.setApellido(result.getString("apellido"));
            disenadora.setEspecialidad(parseEnum(EspecialidadDisenadora.class,
                    result.getString("especialidad"), EspecialidadDisenadora.Minimalista));
            disenadora.setTelefono(result.getString("telefono"));
            disenadora.setEmail(result.getString("email"));
            Date fechaIngreso = result.getDate("fecha_ingreso");
            if (fechaIngreso != null) disenadora.setFechaIngreso(fechaIngreso.toLocalDate());
            disenadora.setTarifaHora(result.getInt("tarifa_hora"));
            return disenadora;
        });
    }

    public List<Pago> buscarPagos(String termino) {
        return consultar("fn_buscar_pagos", termino, result -> {
            Pago pago = new Pago();
            pago.setNumeroFactura(result.getString("numero_factura"));
            pago.setProyectoCodigo(result.getString("proyecto_codigo"));
            pago.setMonto(result.getBigDecimal("monto"));
            pago.setMetodo(parseEnum(MetodoPago.class,
                    result.getString("metodo"), MetodoPago.Efectivo));
            Date fecha = result.getDate("fecha");
            if (fecha != null) pago.setFecha(fecha.toLocalDate());
            pago.setTipo(parseEnum(TipoPago.class,
                    result.getString("tipo"), TipoPago.Abono));
            pago.setEstado(parseEnum(EstadoPago.class,
                    result.getString("estado"), EstadoPago.PENDIENTE));
            return pago;
        });
    }

    public List<ProyectoServicio> buscarProyectoServicios(String termino) {
        return consultar("fn_buscar_proyecto_servicios", termino, result -> {
            ProyectoServicio proyectoServicio = new ProyectoServicio();
            proyectoServicio.setIdProyectoServicio(result.getInt("id_proyecto_servicio"));
            proyectoServicio.setProyectoCodigo(result.getString("proyecto_codigo"));
            proyectoServicio.setIdServicio(result.getInt("id_servicio"));
            proyectoServicio.setCosto(result.getBigDecimal("costo"));
            Date fecha = result.getDate("fecha_ejecucion");
            if (fecha != null) proyectoServicio.setFechaEjecucion(fecha.toLocalDate());
            proyectoServicio.setEstado(parseEnum(EstadoProyectoServicio.class,
                    result.getString("estado"), EstadoProyectoServicio.PENDIENTE));
            proyectoServicio.setFotografoDocumento(result.getString("fotografo_documento"));
            return proyectoServicio;
        });
    }

    private <T> List<T> consultar(String funcion, String termino, RowMapper<T> mapper) {
        List<T> resultados = new ArrayList<>();
        String sql = "SELECT * FROM public." + funcion + "(?)";

        try (Connection connection = ConexionDB.obtenerConexion();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, termino == null ? "" : termino.trim());
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) resultados.add(mapper.map(result));
            }
        } catch (SQLException error) {
            throw new IllegalStateException(
                    "No se pudo ejecutar la búsqueda en PostgreSQL mediante " + funcion + ".", error);
        }

        return resultados;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> enumType, String value, E fallback) {
        if (value == null || value.isBlank()) return fallback;
        String normalizedValue = normalize(value);
        for (E constant : enumType.getEnumConstants()) {
            if (normalize(constant.name()).equals(normalizedValue)
                    || normalize(constant.toString()).equals(normalizedValue)) {
                return constant;
            }
        }
        return fallback;
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace(' ', '_')
                .replace('-', '_')
                .toUpperCase(Locale.ROOT);
    }

    @FunctionalInterface
    private interface RowMapper<T> {
        T map(ResultSet result) throws SQLException;
    }
}
