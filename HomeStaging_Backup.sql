--
-- PostgreSQL database dump
--

-- Dumped from database version 17.5
-- Dumped by pg_dump version 17.5

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

DROP DATABASE IF EXISTS "HomeStaging";
--
-- Name: HomeStaging; Type: DATABASE; Schema: -; Owner: postgres
--

CREATE DATABASE "HomeStaging" WITH TEMPLATE = template0 ENCODING = 'UTF8' LOCALE_PROVIDER = libc LOCALE = 'Spanish_Ecuador.1252';


ALTER DATABASE "HomeStaging" OWNER TO postgres;

\connect "HomeStaging"

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: ambiente_articulo_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.ambiente_articulo_enum AS ENUM (
    'Sala',
    'Comedor',
    'Cocina',
    'Alcoba Principal',
    'Alcoba Secundaria',
    'Baño',
    'Terraza',
    'Estudio',
    'Jardín'
);


ALTER TYPE public.ambiente_articulo_enum OWNER TO postgres;

--
-- Name: categoria_articulo_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.categoria_articulo_enum AS ENUM (
    'Mueble',
    'Cuadro',
    'Alfombra',
    'Iluminación',
    'Accesorio',
    'Textil',
    'Electrodoméstico'
);


ALTER TYPE public.categoria_articulo_enum OWNER TO postgres;

--
-- Name: categoria_proveedor_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.categoria_proveedor_enum AS ENUM (
    'Muebles',
    'Decoración',
    'Iluminación',
    'Textiles',
    'Electrodomésticos',
    'Ferretería',
    'Otros'
);


ALTER TYPE public.categoria_proveedor_enum OWNER TO postgres;

--
-- Name: categoria_servicio_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.categoria_servicio_enum AS ENUM (
    'Diseño Interior',
    'Fotografía',
    'Limpieza',
    'Pintura',
    'Transporte',
    'Jardinería',
    'Plomería',
    'Electricidad'
);


ALTER TYPE public.categoria_servicio_enum OWNER TO postgres;

--
-- Name: especialidad_disenadora_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.especialidad_disenadora_enum AS ENUM (
    'Minimalista',
    'Clásico',
    'Moderno',
    'Escandinavo',
    'Industrial',
    'Bohemio',
    'Contemporáneo',
    'Rústico'
);


ALTER TYPE public.especialidad_disenadora_enum OWNER TO postgres;

--
-- Name: estado_compra_articulo_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.estado_compra_articulo_enum AS ENUM (
    'PENDIENTE',
    'COMPRADO',
    'ALQUILADO',
    'DEVUELTO'
);


ALTER TYPE public.estado_compra_articulo_enum OWNER TO postgres;

--
-- Name: estado_pago_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.estado_pago_enum AS ENUM (
    'PENDIENTE',
    'PAGADO',
    'ANULADO'
);


ALTER TYPE public.estado_pago_enum OWNER TO postgres;

--
-- Name: estado_propiedad_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.estado_propiedad_enum AS ENUM (
    'Disponible',
    'Ocupada',
    'En Remodelación',
    'Vendida'
);


ALTER TYPE public.estado_propiedad_enum OWNER TO postgres;

--
-- Name: estado_proyecto_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.estado_proyecto_enum AS ENUM (
    'SOLICITADO',
    'EN_VISITA',
    'EN_EJECUCION',
    'FINALIZADO',
    'CANCELADO'
);


ALTER TYPE public.estado_proyecto_enum OWNER TO postgres;

--
-- Name: estado_proyecto_servicio_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.estado_proyecto_servicio_enum AS ENUM (
    'PENDIENTE',
    'EN_PROGRESO',
    'COMPLETADO',
    'CANCELADO'
);


ALTER TYPE public.estado_proyecto_servicio_enum OWNER TO postgres;

--
-- Name: metodo_pago_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.metodo_pago_enum AS ENUM (
    'Efectivo',
    'Transferencia',
    'Tarjeta Crédito',
    'Tarjeta Débito',
    'Cheque'
);


ALTER TYPE public.metodo_pago_enum OWNER TO postgres;

--
-- Name: objetivo_propiedad_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.objetivo_propiedad_enum AS ENUM (
    'Venta',
    'Arriendo',
    'Airbnb',
    'Vitrinismo'
);


ALTER TYPE public.objetivo_propiedad_enum OWNER TO postgres;

--
-- Name: prioridad_proyecto_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.prioridad_proyecto_enum AS ENUM (
    'BAJA',
    'MEDIA',
    'ALTA',
    'URGENTE'
);


ALTER TYPE public.prioridad_proyecto_enum OWNER TO postgres;

--
-- Name: tipo_cliente_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.tipo_cliente_enum AS ENUM (
    'Inmobiliaria',
    'Particular',
    'Propietario',
    'Inversionista'
);


ALTER TYPE public.tipo_cliente_enum OWNER TO postgres;

--
-- Name: tipo_documento_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.tipo_documento_enum AS ENUM (
    'CÉDULA',
    'RUC',
    'PASAPORTE'
);


ALTER TYPE public.tipo_documento_enum OWNER TO postgres;

--
-- Name: tipo_pago_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.tipo_pago_enum AS ENUM (
    'Abono',
    'Pago Total',
    'Anticipo'
);


ALTER TYPE public.tipo_pago_enum OWNER TO postgres;

--
-- Name: tipo_propiedad_enum; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.tipo_propiedad_enum AS ENUM (
    'Casa',
    'Apartamento',
    'Loft',
    'Penthouse',
    'Local Comercial',
    'Oficina',
    'Finca'
);


ALTER TYPE public.tipo_propiedad_enum OWNER TO postgres;

--
-- Name: actualizar_articulo(integer, character varying, character varying, character varying, integer, numeric, character varying, integer, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_articulo(IN p_id_articulo integer, IN p_nombre character varying, IN p_categoria character varying, IN p_ambiente character varying, IN p_cantidad integer, IN p_precio_unitario numeric, IN p_estado_compra character varying, IN p_id_proyecto_servicio integer, IN p_proveedor_nit character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE articulo
    SET nombre = p_nombre, categoria = p_categoria::public.categoria_articulo_enum,
        ambiente = p_ambiente::public.ambiente_articulo_enum, cantidad = p_cantidad,
        precio_unitario = p_precio_unitario, estado_compra = p_estado_compra::public.estado_compra_articulo_enum,
        id_proyecto_servicio = p_id_proyecto_servicio, proveedor_nit = p_proveedor_nit
    WHERE id_articulo = p_id_articulo;
END;
$$;


ALTER PROCEDURE public.actualizar_articulo(IN p_id_articulo integer, IN p_nombre character varying, IN p_categoria character varying, IN p_ambiente character varying, IN p_cantidad integer, IN p_precio_unitario numeric, IN p_estado_compra character varying, IN p_id_proyecto_servicio integer, IN p_proveedor_nit character varying) OWNER TO postgres;

--
-- Name: actualizar_cliente(character varying, character varying, character varying, character varying, character varying, character varying, character varying, character varying, character varying, date); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente character varying, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE cliente
    SET tipo_documento = p_tipo_documento::public.tipo_documento_enum,
        nombre         = p_nombre,
        apellido       = p_apellido,
        tipo_cliente   = p_tipo_cliente::public.tipo_cliente_enum,
        telefono       = p_telefono,
        email          = p_email,
        ciudad         = p_ciudad,
        direccion      = p_direccion,
        fecha_registro = p_fecha_registro
    WHERE documento = p_documento;
END;
$$;


ALTER PROCEDURE public.actualizar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente character varying, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date) OWNER TO postgres;

--
-- Name: actualizar_cliente(character varying, character varying, character varying, character varying, public.tipo_cliente_enum, character varying, character varying, character varying, character varying, date); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente public.tipo_cliente_enum, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE cliente
    SET tipo_documento = p_tipo_documento,
        nombre         = p_nombre,
        apellido       = p_apellido,
        tipo_cliente   = p_tipo_cliente::varchar,
        telefono       = p_telefono,
        email          = p_email,
        ciudad         = p_ciudad,
        direccion      = p_direccion,
        fecha_registro = p_fecha_registro
    WHERE documento = p_documento;
END;
$$;


ALTER PROCEDURE public.actualizar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente public.tipo_cliente_enum, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date) OWNER TO postgres;

--
-- Name: actualizar_disenadora(character varying, character varying, character varying, character varying, character varying, character varying, date, numeric); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_disenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE disenadora
    SET nombre = p_nombre, apellido = p_apellido,
        especialidad = p_especialidad::public.especialidad_disenadora_enum,
        telefono = p_telefono, email = p_email, fecha_ingreso = p_fecha_ingreso, tarifa_hora = p_tarifa_hora
    WHERE documento = p_documento;
END;
$$;


ALTER PROCEDURE public.actualizar_disenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric) OWNER TO postgres;

--
-- Name: actualizar_fotografo(character varying, character varying, character varying, character varying, numeric, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_fotografo(IN p_documento character varying, IN p_nombre character varying, IN p_telefono character varying, IN p_email character varying, IN p_tarifa_sesion numeric, IN p_portafolio_url character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE fotografo SET nombre = p_nombre, telefono = p_telefono, email = p_email, tarifa_sesion = p_tarifa_sesion, portafolio_url = p_portafolio_url WHERE documento = p_documento;
END;
$$;


ALTER PROCEDURE public.actualizar_fotografo(IN p_documento character varying, IN p_nombre character varying, IN p_telefono character varying, IN p_email character varying, IN p_tarifa_sesion numeric, IN p_portafolio_url character varying) OWNER TO postgres;

--
-- Name: actualizar_pago(character varying, character varying, numeric, character varying, date, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_pago(IN p_numero_factura character varying, IN p_proyecto_codigo character varying, IN p_monto numeric, IN p_metodo character varying, IN p_fecha date, IN p_tipo character varying, IN p_estado character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE pago
    SET proyecto_codigo = p_proyecto_codigo, monto = p_monto,
        metodo = p_metodo::public.metodo_pago_enum, fecha = p_fecha,
        tipo = p_tipo::public.tipo_pago_enum, estado = p_estado::public.estado_pago_enum
    WHERE numero_factura = p_numero_factura;
END;
$$;


ALTER PROCEDURE public.actualizar_pago(IN p_numero_factura character varying, IN p_proyecto_codigo character varying, IN p_monto numeric, IN p_metodo character varying, IN p_fecha date, IN p_tipo character varying, IN p_estado character varying) OWNER TO postgres;

--
-- Name: actualizar_propiedad(integer, character varying, character varying, character varying, character varying, numeric, smallint, smallint, smallint, character varying, boolean, character varying, numeric); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_propiedad(IN p_id_propiedad integer, IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones smallint, IN p_banos smallint, IN p_estrato smallint, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE propiedad SET direccion = p_direccion, ciudad = p_ciudad, barrio = p_barrio, tipo = p_tipo, m2 = p_m2, habitaciones = p_habitaciones, banos = p_banos, estrato = p_estrato, estado = p_estado, amoblada = p_amoblada, objetivo = p_objetivo, valor_estimado = p_valor_estimado WHERE id_propiedad = p_id_propiedad;
END;
$$;


ALTER PROCEDURE public.actualizar_propiedad(IN p_id_propiedad integer, IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones smallint, IN p_banos smallint, IN p_estrato smallint, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado numeric) OWNER TO postgres;

--
-- Name: actualizar_propiedad(integer, character varying, character varying, character varying, character varying, numeric, integer, integer, integer, character varying, boolean, character varying, bigint, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_propiedad(IN p_id_propiedad integer, IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones integer, IN p_banos integer, IN p_estrato integer, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado bigint, IN p_cliente_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE propiedad
    SET direccion = p_direccion, ciudad = p_ciudad, barrio = p_barrio,
        tipo = p_tipo::public.tipo_propiedad_enum, m2 = p_m2, habitaciones = p_habitaciones,
        banos = p_banos, estrato = p_estrato, estado = p_estado::public.estado_propiedad_enum,
        amoblada = p_amoblada, objetivo = p_objetivo::public.objetivo_propiedad_enum,
        valor_estimado = p_valor_estimado, cliente_documento = p_cliente_documento
    WHERE id_propiedad = p_id_propiedad;
END;
$$;


ALTER PROCEDURE public.actualizar_propiedad(IN p_id_propiedad integer, IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones integer, IN p_banos integer, IN p_estrato integer, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado bigint, IN p_cliente_documento character varying) OWNER TO postgres;

--
-- Name: actualizar_proveedor(character varying, character varying, character varying, character varying, character varying, character varying, smallint); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_proveedor(IN p_nit character varying, IN p_nombre character varying, IN p_categoria character varying, IN p_ciudad character varying, IN p_telefono character varying, IN p_email character varying, IN p_calificacion smallint)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE proveedor
    SET nombre = p_nombre, categoria = p_categoria::public.categoria_proveedor_enum,
        ciudad = p_ciudad, telefono = p_telefono, email = p_email, calificacion = p_calificacion
    WHERE nit = p_nit;
END;
$$;


ALTER PROCEDURE public.actualizar_proveedor(IN p_nit character varying, IN p_nombre character varying, IN p_categoria character varying, IN p_ciudad character varying, IN p_telefono character varying, IN p_email character varying, IN p_calificacion smallint) OWNER TO postgres;

--
-- Name: actualizar_proyecto(character varying, integer, character varying, date, date, date, date, character varying, numeric, numeric, character varying, text); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_proyecto(IN p_codigo character varying, IN p_id_propiedad integer, IN p_disenadora_documento character varying, IN p_fecha_solicitud date, IN p_fecha_visita date, IN p_fecha_inicio date, IN p_fecha_fin date, IN p_estado character varying, IN p_presupuesto numeric, IN p_costo_final numeric, IN p_prioridad character varying, IN p_observaciones text)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE proyecto
    SET id_propiedad = p_id_propiedad, disenadora_documento = p_disenadora_documento,
        fecha_solicitud = p_fecha_solicitud, fecha_visita = p_fecha_visita,
        fecha_inicio = p_fecha_inicio, fecha_fin = p_fecha_fin,
        estado = p_estado::public.estado_proyecto_enum, presupuesto = p_presupuesto,
        costo_final = p_costo_final, prioridad = p_prioridad::public.prioridad_proyecto_enum,
        observaciones = p_observaciones
    WHERE codigo = p_codigo;
END;
$$;


ALTER PROCEDURE public.actualizar_proyecto(IN p_codigo character varying, IN p_id_propiedad integer, IN p_disenadora_documento character varying, IN p_fecha_solicitud date, IN p_fecha_visita date, IN p_fecha_inicio date, IN p_fecha_fin date, IN p_estado character varying, IN p_presupuesto numeric, IN p_costo_final numeric, IN p_prioridad character varying, IN p_observaciones text) OWNER TO postgres;

--
-- Name: actualizar_proyecto_servicio(integer, character varying, integer, numeric, date, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_proyecto_servicio(IN p_id_proyecto_servicio integer, IN p_proyecto_codigo character varying, IN p_id_servicio integer, IN p_costo numeric, IN p_fecha_ejecucion date, IN p_estado character varying, IN p_fotografo_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE proyecto_servicio
    SET proyecto_codigo = p_proyecto_codigo, id_servicio = p_id_servicio,
        costo = p_costo, fecha_ejecucion = p_fecha_ejecucion,
        estado = p_estado::public.estado_proyecto_servicio_enum, fotografo_documento = p_fotografo_documento
    WHERE id_proyecto_servicio = p_id_proyecto_servicio;
END;
$$;


ALTER PROCEDURE public.actualizar_proyecto_servicio(IN p_id_proyecto_servicio integer, IN p_proyecto_codigo character varying, IN p_id_servicio integer, IN p_costo numeric, IN p_fecha_ejecucion date, IN p_estado character varying, IN p_fotografo_documento character varying) OWNER TO postgres;

--
-- Name: actualizar_servicio(integer, character varying, character varying, numeric, smallint); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_servicio(IN p_id_servicio integer, IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias smallint)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE servicio SET nombre = p_nombre, categoria = p_categoria, precio_base = p_precio_base, duracion_estimada_dias = p_duracion_estimada_dias WHERE id_servicio = p_id_servicio;
END;
$$;


ALTER PROCEDURE public.actualizar_servicio(IN p_id_servicio integer, IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias smallint) OWNER TO postgres;

--
-- Name: actualizar_servicio(integer, character varying, character varying, numeric, integer); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.actualizar_servicio(IN p_id_servicio integer, IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias integer)
    LANGUAGE plpgsql
    AS $$
BEGIN
    UPDATE servicio
    SET nombre = p_nombre, categoria = p_categoria::public.categoria_servicio_enum,
        precio_base = p_precio_base, duracion_estimada_dias = p_duracion_estimada_dias
    WHERE id_servicio = p_id_servicio;
END;
$$;


ALTER PROCEDURE public.actualizar_servicio(IN p_id_servicio integer, IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias integer) OWNER TO postgres;

--
-- Name: contar_clientes(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.contar_clientes() RETURNS integer
    LANGUAGE plpgsql
    AS $$
DECLARE 
    total_clientes integer;
BEGIN
    SELECT COUNT(documento) INTO total_clientes FROM cliente;
    RETURN total_clientes;
END;
$$;


ALTER FUNCTION public.contar_clientes() OWNER TO postgres;

--
-- Name: contar_propiedades(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.contar_propiedades() RETURNS integer
    LANGUAGE plpgsql
    AS $$
DECLARE 
    total_propiedades integer;
BEGIN
    SELECT COUNT(id_propiedad) INTO total_propiedades FROM propiedad;
    RETURN total_propiedades;
END;
$$;


ALTER FUNCTION public.contar_propiedades() OWNER TO postgres;

--
-- Name: contar_proyectos_en_progreso(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.contar_proyectos_en_progreso() RETURNS integer
    LANGUAGE plpgsql
    AS $$
DECLARE 
    total_proyectos integer;
BEGIN
    SELECT COUNT(codigo) INTO total_proyectos 
    FROM proyecto
    WHERE UPPER(estado::text) IN ('EN_PROCESO', 'EN_EJECUCION', 'EN_VISITA', 'PLANIFICACION', 'SOLICITADO');
    RETURN total_proyectos;
END;
$$;


ALTER FUNCTION public.contar_proyectos_en_progreso() OWNER TO postgres;

--
-- Name: eliminar_articulo(integer); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_articulo(IN p_id_articulo integer)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM articulo WHERE id_articulo = p_id_articulo;
END;
$$;


ALTER PROCEDURE public.eliminar_articulo(IN p_id_articulo integer) OWNER TO postgres;

--
-- Name: eliminar_cliente(character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_cliente(IN p_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM cliente WHERE documento = p_documento;
END;
$$;


ALTER PROCEDURE public.eliminar_cliente(IN p_documento character varying) OWNER TO postgres;

--
-- Name: eliminar_fotografo(character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_fotografo(IN p_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM fotografo WHERE documento = p_documento;
END;
$$;


ALTER PROCEDURE public.eliminar_fotografo(IN p_documento character varying) OWNER TO postgres;

--
-- Name: eliminar_pago(character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_pago(IN p_numero_factura character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM pago WHERE numero_factura = p_numero_factura;
END;
$$;


ALTER PROCEDURE public.eliminar_pago(IN p_numero_factura character varying) OWNER TO postgres;

--
-- Name: eliminar_propiedad(integer); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_propiedad(IN p_id_propiedad integer)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM propiedad WHERE id_propiedad = p_id_propiedad;
END;
$$;


ALTER PROCEDURE public.eliminar_propiedad(IN p_id_propiedad integer) OWNER TO postgres;

--
-- Name: eliminar_proveedor(character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_proveedor(IN p_nit character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM proveedor WHERE nit = p_nit;
END;
$$;


ALTER PROCEDURE public.eliminar_proveedor(IN p_nit character varying) OWNER TO postgres;

--
-- Name: eliminar_proyecto(character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_proyecto(IN p_codigo character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM proyecto WHERE codigo = p_codigo;
END;
$$;


ALTER PROCEDURE public.eliminar_proyecto(IN p_codigo character varying) OWNER TO postgres;

--
-- Name: eliminar_proyecto_servicio(integer); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_proyecto_servicio(IN p_id_proyecto_servicio integer)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM proyecto_servicio WHERE id_proyecto_servicio = p_id_proyecto_servicio;
END;
$$;


ALTER PROCEDURE public.eliminar_proyecto_servicio(IN p_id_proyecto_servicio integer) OWNER TO postgres;

--
-- Name: eliminar_servicio(integer); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminar_servicio(IN p_id_servicio integer)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM servicio WHERE id_servicio = p_id_servicio;
END;
$$;


ALTER PROCEDURE public.eliminar_servicio(IN p_id_servicio integer) OWNER TO postgres;

--
-- Name: eliminardisenadora(character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.eliminardisenadora(IN p_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    DELETE FROM disenadora WHERE documento = p_documento;
END;
$$;


ALTER PROCEDURE public.eliminardisenadora(IN p_documento character varying) OWNER TO postgres;

--
-- Name: fn_reporte_balance_proyectos(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.fn_reporte_balance_proyectos() RETURNS TABLE(codigo_proyecto character varying, nombre_cliente text, presupuesto numeric, costo_final numeric, total_recaudado numeric, saldo_pendiente numeric, estado_proyecto character varying, porcentaje_desviacion numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT 
        p.codigo AS codigo_proyecto,
        (c.nombre || ' ' || c.apellido)::TEXT AS nombre_cliente,
        p.presupuesto::numeric,
        p.costo_final::numeric,
        COALESCE(SUM(pg.monto), 0)::numeric AS total_recaudado,
        (p.costo_final - COALESCE(SUM(pg.monto), 0))::numeric AS saldo_pendiente,
        p.estado::character varying AS estado_proyecto,
        ROUND(((p.costo_final - p.presupuesto) / NULLIF(p.presupuesto, 0)) * 100, 2)::numeric AS porcentaje_desviacion
    FROM proyecto p
    JOIN propiedad pr ON p.id_propiedad = pr.id_propiedad
    JOIN cliente c ON pr.cliente_documento = c.documento
    LEFT JOIN pago pg ON pg.proyecto_codigo = p.codigo
    GROUP BY p.codigo, c.nombre, c.apellido, p.presupuesto, p.costo_final, p.estado;
END;
$$;


ALTER FUNCTION public.fn_reporte_balance_proyectos() OWNER TO postgres;

--
-- Name: fn_reporte_clientes_propiedades(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.fn_reporte_clientes_propiedades() RETURNS TABLE(documento_cliente character varying, nombre_completo text, tipo_cliente character varying, cantidad_propiedades bigint, valor_total_inmuebles numeric, total_proyectos bigint)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT 
        c.documento AS documento_cliente,
        (c.nombre || ' ' || c.apellido)::TEXT AS nombre_completo,
        c.tipo_cliente::character varying AS tipo_cliente,
        COUNT(DISTINCT pr.id_propiedad)::bigint AS cantidad_propiedades,
        COALESCE(SUM(DISTINCT pr.valor_estimado), 0)::numeric AS valor_total_inmuebles,
        COUNT(DISTINCT p.codigo)::bigint AS total_proyectos
    FROM cliente c
    LEFT JOIN propiedad pr ON c.documento = pr.cliente_documento
    LEFT JOIN proyecto p ON pr.id_propiedad = p.id_propiedad
    GROUP BY c.documento, c.nombre, c.apellido, c.tipo_cliente;
END;
$$;


ALTER FUNCTION public.fn_reporte_clientes_propiedades() OWNER TO postgres;

--
-- Name: fn_reporte_control_cambios(integer); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.fn_reporte_control_cambios(p_limite integer DEFAULT 50) RETURNS TABLE(id_cambio integer, usuario character varying, fecha_hora timestamp without time zone, accion character varying, objeto character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT 
        cc.id_cambio,
        cc.usuario,
        cc.fecha AS fecha_hora,
        cc.accion,
        cc.objeto
    FROM control_cambio cc
    ORDER BY cc.fecha DESC
    LIMIT p_limite;
END;
$$;


ALTER FUNCTION public.fn_reporte_control_cambios(p_limite integer) OWNER TO postgres;

--
-- Name: fn_reporte_inventario_articulos(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.fn_reporte_inventario_articulos() RETURNS TABLE(categoria character varying, ambiente character varying, total_articulos bigint, stock_unidades bigint, valor_total_inventario numeric, precio_promedio numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT 
        a.categoria::character varying,
        a.ambiente::character varying,
        COUNT(a.id_articulo)::bigint AS total_articulos,
        SUM(a.cantidad)::BIGINT AS stock_unidades,
        SUM(a.cantidad * a.precio_unitario)::numeric AS valor_total_inventario,
        ROUND(AVG(a.precio_unitario), 2)::numeric AS precio_promedio
    FROM articulo a
    GROUP BY a.categoria, a.ambiente
    ORDER BY valor_total_inventario DESC;
END;
$$;


ALTER FUNCTION public.fn_reporte_inventario_articulos() OWNER TO postgres;

--
-- Name: fn_reporte_rendimiento_disenadoras(date, date); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.fn_reporte_rendimiento_disenadoras(p_fecha_inicio date DEFAULT '2000-01-01'::date, p_fecha_fin date DEFAULT '2099-12-31'::date) RETURNS TABLE(documento_disenadora character varying, nombre_disenadora text, total_proyectos bigint, proyectos_completados bigint, promedio_dias_ejecucion numeric, monto_total_gestionado numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT 
        d.documento AS documento_disenadora,
        (d.nombre || ' ' || d.apellido)::TEXT AS nombre_disenadora,
        COUNT(p.codigo)::bigint AS total_proyectos,
        COUNT(CASE WHEN UPPER(p.estado::text) IN ('FINALIZADO', 'COMPLETADO') THEN 1 END)::bigint AS proyectos_completados,
        ROUND(COALESCE(AVG(p.fecha_fin - p.fecha_inicio), 0), 1)::numeric AS promedio_dias_ejecucion,
        COALESCE(SUM(p.costo_final), 0)::numeric AS monto_total_gestionado
    FROM disenadora d
    LEFT JOIN proyecto p ON d.documento = p.disenadora_documento
        AND (p.fecha_solicitud BETWEEN p_fecha_inicio AND p_fecha_fin OR p.fecha_solicitud IS NULL)
    GROUP BY d.documento, d.nombre, d.apellido;
END;
$$;


ALTER FUNCTION public.fn_reporte_rendimiento_disenadoras(p_fecha_inicio date, p_fecha_fin date) OWNER TO postgres;

--
-- Name: insertar_articulo(character varying, character varying, character varying, integer, numeric, character varying, integer, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_articulo(IN p_nombre character varying, IN p_categoria character varying, IN p_ambiente character varying, IN p_cantidad integer, IN p_precio_unitario numeric, IN p_estado_compra character varying, IN p_id_proyecto_servicio integer, IN p_proveedor_nit character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO articulo (nombre, categoria, ambiente, cantidad, precio_unitario, estado_compra, id_proyecto_servicio, proveedor_nit)
    VALUES (p_nombre, p_categoria::public.categoria_articulo_enum, p_ambiente::public.ambiente_articulo_enum, p_cantidad, p_precio_unitario, p_estado_compra::public.estado_compra_articulo_enum, p_id_proyecto_servicio, p_proveedor_nit);
END;
$$;


ALTER PROCEDURE public.insertar_articulo(IN p_nombre character varying, IN p_categoria character varying, IN p_ambiente character varying, IN p_cantidad integer, IN p_precio_unitario numeric, IN p_estado_compra character varying, IN p_id_proyecto_servicio integer, IN p_proveedor_nit character varying) OWNER TO postgres;

--
-- Name: insertar_cliente(character varying, character varying, character varying, character varying, character varying, character varying, character varying, character varying, character varying, date); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente character varying, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO cliente (documento, tipo_documento, nombre, apellido, tipo_cliente, telefono, email, ciudad, direccion, fecha_registro)
    VALUES (p_documento, p_tipo_documento::public.tipo_documento_enum, p_nombre, p_apellido, p_tipo_cliente::public.tipo_cliente_enum, p_telefono, p_email, p_ciudad, p_direccion, p_fecha_registro);
END;
$$;


ALTER PROCEDURE public.insertar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente character varying, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date) OWNER TO postgres;

--
-- Name: insertar_cliente(character varying, character varying, character varying, character varying, public.tipo_cliente_enum, character varying, character varying, character varying, character varying, date); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente public.tipo_cliente_enum, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO cliente (documento, tipo_documento, nombre, apellido,
                         tipo_cliente, telefono, email, ciudad, direccion, fecha_registro)
    VALUES (p_documento, p_tipo_documento, p_nombre, p_apellido,
            p_tipo_cliente::varchar, p_telefono, p_email, p_ciudad, p_direccion, p_fecha_registro);
END;
$$;


ALTER PROCEDURE public.insertar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente public.tipo_cliente_enum, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date) OWNER TO postgres;

--
-- Name: insertar_fotografo(character varying, character varying, character varying, character varying, numeric, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_fotografo(IN p_documento character varying, IN p_nombre character varying, IN p_telefono character varying, IN p_email character varying, IN p_tarifa_sesion numeric, IN p_portafolio_url character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO fotografo (documento, nombre, telefono, email, tarifa_sesion, portafolio_url)
    VALUES (p_documento, p_nombre, p_telefono, p_email, p_tarifa_sesion, p_portafolio_url);
END;
$$;


ALTER PROCEDURE public.insertar_fotografo(IN p_documento character varying, IN p_nombre character varying, IN p_telefono character varying, IN p_email character varying, IN p_tarifa_sesion numeric, IN p_portafolio_url character varying) OWNER TO postgres;

--
-- Name: insertar_pago(character varying, character varying, numeric, character varying, date, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_pago(IN p_numero_factura character varying, IN p_proyecto_codigo character varying, IN p_monto numeric, IN p_metodo character varying, IN p_fecha date, IN p_tipo character varying, IN p_estado character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO pago (numero_factura, proyecto_codigo, monto, metodo, fecha, tipo, estado)
    VALUES (p_numero_factura, p_proyecto_codigo, p_monto, p_metodo::public.metodo_pago_enum, p_fecha, p_tipo::public.tipo_pago_enum, p_estado::public.estado_pago_enum);
END;
$$;


ALTER PROCEDURE public.insertar_pago(IN p_numero_factura character varying, IN p_proyecto_codigo character varying, IN p_monto numeric, IN p_metodo character varying, IN p_fecha date, IN p_tipo character varying, IN p_estado character varying) OWNER TO postgres;

--
-- Name: insertar_propiedad(character varying, character varying, character varying, character varying, numeric, smallint, smallint, smallint, character varying, boolean, character varying, numeric, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_propiedad(IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones smallint, IN p_banos smallint, IN p_estrato smallint, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado numeric, IN p_cliente_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO propiedad (direccion, ciudad, barrio, tipo, m2, habitaciones, banos, estrato, estado, amoblada, objetivo, valor_estimado, cliente_documento)
    VALUES (p_direccion, p_ciudad, p_barrio, p_tipo, p_m2, p_habitaciones, p_banos, p_estrato, p_estado, p_amoblada, p_objetivo, p_valor_estimado, p_cliente_documento);
END;
$$;


ALTER PROCEDURE public.insertar_propiedad(IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones smallint, IN p_banos smallint, IN p_estrato smallint, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado numeric, IN p_cliente_documento character varying) OWNER TO postgres;

--
-- Name: insertar_propiedad(character varying, character varying, character varying, character varying, numeric, integer, integer, integer, character varying, boolean, character varying, bigint, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_propiedad(IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones integer, IN p_banos integer, IN p_estrato integer, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado bigint, IN p_cliente_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO propiedad (direccion, ciudad, barrio, tipo, m2, habitaciones, banos, estrato, estado, amoblada, objetivo, valor_estimado, cliente_documento)
    VALUES (p_direccion, p_ciudad, p_barrio, p_tipo::public.tipo_propiedad_enum, p_m2, p_habitaciones, p_banos, p_estrato, p_estado::public.estado_propiedad_enum, p_amoblada, p_objetivo::public.objetivo_propiedad_enum, p_valor_estimado, p_cliente_documento);
END;
$$;


ALTER PROCEDURE public.insertar_propiedad(IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones integer, IN p_banos integer, IN p_estrato integer, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado bigint, IN p_cliente_documento character varying) OWNER TO postgres;

--
-- Name: insertar_proveedor(character varying, character varying, character varying, character varying, character varying, character varying, smallint); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_proveedor(IN p_nit character varying, IN p_nombre character varying, IN p_categoria character varying, IN p_ciudad character varying, IN p_telefono character varying, IN p_email character varying, IN p_calificacion smallint)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO proveedor (nit, nombre, categoria, ciudad, telefono, email, calificacion)
    VALUES (p_nit, p_nombre, p_categoria::public.categoria_proveedor_enum, p_ciudad, p_telefono, p_email, p_calificacion);
END;
$$;


ALTER PROCEDURE public.insertar_proveedor(IN p_nit character varying, IN p_nombre character varying, IN p_categoria character varying, IN p_ciudad character varying, IN p_telefono character varying, IN p_email character varying, IN p_calificacion smallint) OWNER TO postgres;

--
-- Name: insertar_proyecto(character varying, integer, character varying, date, date, date, date, character varying, numeric, numeric, character varying, text); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_proyecto(IN p_codigo character varying, IN p_id_propiedad integer, IN p_disenadora_documento character varying, IN p_fecha_solicitud date, IN p_fecha_visita date, IN p_fecha_inicio date, IN p_fecha_fin date, IN p_estado character varying, IN p_presupuesto numeric, IN p_costo_final numeric, IN p_prioridad character varying, IN p_observaciones text)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO proyecto (codigo, id_propiedad, disenadora_documento, fecha_solicitud, fecha_visita, fecha_inicio, fecha_fin, estado, presupuesto, costo_final, prioridad, observaciones)
    VALUES (p_codigo, p_id_propiedad, p_disenadora_documento, p_fecha_solicitud, p_fecha_visita, p_fecha_inicio, p_fecha_fin, p_estado::public.estado_proyecto_enum, p_presupuesto, p_costo_final, p_prioridad::public.prioridad_proyecto_enum, p_observaciones);
END;
$$;


ALTER PROCEDURE public.insertar_proyecto(IN p_codigo character varying, IN p_id_propiedad integer, IN p_disenadora_documento character varying, IN p_fecha_solicitud date, IN p_fecha_visita date, IN p_fecha_inicio date, IN p_fecha_fin date, IN p_estado character varying, IN p_presupuesto numeric, IN p_costo_final numeric, IN p_prioridad character varying, IN p_observaciones text) OWNER TO postgres;

--
-- Name: insertar_proyecto_servicio(character varying, integer, numeric, date, character varying, character varying); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_proyecto_servicio(IN p_proyecto_codigo character varying, IN p_id_servicio integer, IN p_costo numeric, IN p_fecha_ejecucion date, IN p_estado character varying, IN p_fotografo_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO proyecto_servicio (proyecto_codigo, id_servicio, costo, fecha_ejecucion, estado, fotografo_documento)
    VALUES (p_proyecto_codigo, p_id_servicio, p_costo, p_fecha_ejecucion, p_estado::public.estado_proyecto_servicio_enum, p_fotografo_documento);
END;
$$;


ALTER PROCEDURE public.insertar_proyecto_servicio(IN p_proyecto_codigo character varying, IN p_id_servicio integer, IN p_costo numeric, IN p_fecha_ejecucion date, IN p_estado character varying, IN p_fotografo_documento character varying) OWNER TO postgres;

--
-- Name: insertar_servicio(character varying, character varying, numeric, smallint); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_servicio(IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias smallint)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO servicio (nombre, categoria, precio_base, duracion_estimada_dias)
    VALUES (p_nombre, p_categoria, p_precio_base, p_duracion_estimada_dias);
END;
$$;


ALTER PROCEDURE public.insertar_servicio(IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias smallint) OWNER TO postgres;

--
-- Name: insertar_servicio(character varying, character varying, numeric, integer); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertar_servicio(IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias integer)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO servicio (nombre, categoria, precio_base, duracion_estimada_dias)
    VALUES (p_nombre, p_categoria::public.categoria_servicio_enum, p_precio_base, p_duracion_estimada_dias);
END;
$$;


ALTER PROCEDURE public.insertar_servicio(IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias integer) OWNER TO postgres;

--
-- Name: insertardisenadora(character varying, character varying, character varying, character varying, character varying, character varying, date, numeric); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertardisenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO disenadora (documento, nombre, apellido, especialidad, telefono, email, fecha_ingreso, tarifa_hora)
    VALUES (p_documento, p_nombre, p_apellido, p_especialidad::public.especialidad_disenadora_enum, p_telefono, p_email, p_fecha_ingreso, p_tarifa_hora);
END;
$$;


ALTER PROCEDURE public.insertardisenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric) OWNER TO postgres;

--
-- Name: listar_articulos(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_articulos() RETURNS TABLE(id_articulo integer, nombre character varying, categoria character varying, ambiente character varying, cantidad integer, precio_unitario numeric, estado_compra character varying, id_proyecto_servicio integer, proveedor_nit character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT a.id_articulo, a.nombre, a.categoria::character varying, a.ambiente::character varying,
           a.cantidad::integer, a.precio_unitario::numeric, a.estado_compra::character varying,
           a.id_proyecto_servicio, a.proveedor_nit
    FROM articulo a;
END;
$$;


ALTER FUNCTION public.listar_articulos() OWNER TO postgres;

--
-- Name: listar_clientes(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_clientes() RETURNS TABLE(documento character varying, tipo_documento character varying, nombre character varying, apellido character varying, tipo_cliente character varying, telefono character varying, email character varying, ciudad character varying, direccion character varying, fecha_registro date)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT c.documento, c.tipo_documento::character varying, c.nombre, c.apellido,
           c.tipo_cliente::character varying, c.telefono, c.email, c.ciudad, c.direccion, c.fecha_registro
    FROM cliente c;
END;
$$;


ALTER FUNCTION public.listar_clientes() OWNER TO postgres;

--
-- Name: listar_control_cambios(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_control_cambios() RETURNS TABLE(id_cambio integer, usuario character varying, fecha timestamp without time zone, accion character varying, objeto character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY SELECT c.id_cambio, c.usuario, c.fecha, c.accion, c.objeto FROM control_cambio c;
END;
$$;


ALTER FUNCTION public.listar_control_cambios() OWNER TO postgres;

--
-- Name: listar_disenadoras(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_disenadoras() RETURNS TABLE(documento character varying, nombre character varying, apellido character varying, especialidad character varying, telefono character varying, email character varying, fecha_ingreso date, tarifa_hora numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT d.documento, d.nombre, d.apellido, d.especialidad::character varying,
           d.telefono, d.email, d.fecha_ingreso, d.tarifa_hora::numeric
    FROM disenadora d;
END;
$$;


ALTER FUNCTION public.listar_disenadoras() OWNER TO postgres;

--
-- Name: listar_fotografos(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_fotografos() RETURNS TABLE(documento character varying, nombre character varying, telefono character varying, email character varying, tarifa_sesion numeric, portafolio_url character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY SELECT f.documento, f.nombre, f.telefono, f.email, f.tarifa_sesion, f.portafolio_url FROM fotografo f;
END;
$$;


ALTER FUNCTION public.listar_fotografos() OWNER TO postgres;

--
-- Name: listar_pagos(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_pagos() RETURNS TABLE(numero_factura character varying, proyecto_codigo character varying, monto numeric, metodo character varying, fecha date, tipo character varying, estado character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT p.numero_factura, p.proyecto_codigo, p.monto::numeric, p.metodo::character varying,
           p.fecha, p.tipo::character varying, p.estado::character varying
    FROM pago p;
END;
$$;


ALTER FUNCTION public.listar_pagos() OWNER TO postgres;

--
-- Name: listar_propiedades(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_propiedades() RETURNS TABLE(id_propiedad integer, direccion character varying, ciudad character varying, barrio character varying, tipo character varying, m2 numeric, habitaciones integer, banos integer, estrato integer, estado character varying, amoblada boolean, objetivo character varying, valor_estimado bigint, cliente_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT p.id_propiedad, p.direccion, p.ciudad, p.barrio, p.tipo::character varying,
           p.m2::numeric, p.habitaciones::integer, p.banos::integer, p.estrato::integer, p.estado::character varying,
           p.amoblada, p.objetivo::character varying, p.valor_estimado::bigint, p.cliente_documento
    FROM propiedad p;
END;
$$;


ALTER FUNCTION public.listar_propiedades() OWNER TO postgres;

--
-- Name: listar_proveedores(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_proveedores() RETURNS TABLE(nit character varying, nombre character varying, categoria character varying, ciudad character varying, telefono character varying, email character varying, calificacion smallint)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT p.nit, p.nombre, p.categoria::character varying, p.ciudad, p.telefono, p.email, p.calificacion::smallint
    FROM proveedor p;
END;
$$;


ALTER FUNCTION public.listar_proveedores() OWNER TO postgres;

--
-- Name: listar_proyecto_servicios(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_proyecto_servicios() RETURNS TABLE(id_proyecto_servicio integer, proyecto_codigo character varying, id_servicio integer, costo numeric, fecha_ejecucion date, estado character varying, fotografo_documento character varying)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT p.id_proyecto_servicio, p.proyecto_codigo, p.id_servicio, p.costo::numeric,
           p.fecha_ejecucion, p.estado::character varying, p.fotografo_documento
    FROM proyecto_servicio p;
END;
$$;


ALTER FUNCTION public.listar_proyecto_servicios() OWNER TO postgres;

--
-- Name: listar_proyectos(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_proyectos() RETURNS TABLE(codigo character varying, id_propiedad integer, disenadora_documento character varying, fecha_solicitud date, fecha_visita date, fecha_inicio date, fecha_fin date, estado character varying, presupuesto numeric, costo_final numeric, prioridad character varying, observaciones text)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT p.codigo, p.id_propiedad, p.disenadora_documento, p.fecha_solicitud, p.fecha_visita,
           p.fecha_inicio, p.fecha_fin, p.estado::character varying, p.presupuesto::numeric, p.costo_final::numeric,
           p.prioridad::character varying, p.observaciones
    FROM proyecto p;
END;
$$;


ALTER FUNCTION public.listar_proyectos() OWNER TO postgres;

--
-- Name: listar_servicios(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_servicios() RETURNS TABLE(id_servicio integer, nombre character varying, categoria character varying, precio_base numeric, duracion_estimada_dias integer)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT s.id_servicio, s.nombre, s.categoria::character varying, s.precio_base::numeric, s.duracion_estimada_dias::integer
    FROM servicio s;
END;
$$;


ALTER FUNCTION public.listar_servicios() OWNER TO postgres;

--
-- Name: registrar_cambio(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.registrar_cambio() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
	INSERT INTO control_cambio(usuario, fecha, accion, objeto)
	VALUES (
		current_user,
		NOW(),
		TG_OP,
		'Tabla' || TG_TABLE_NAME
	);
	RETURN NEW;
END;
$$;


ALTER FUNCTION public.registrar_cambio() OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: articulo; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.articulo (
    id_articulo integer NOT NULL,
    nombre character varying(100) NOT NULL,
    categoria public.categoria_articulo_enum,
    ambiente public.ambiente_articulo_enum,
    cantidad integer DEFAULT 1 NOT NULL,
    precio_unitario numeric(12,0),
    estado_compra public.estado_compra_articulo_enum,
    id_proyecto_servicio integer NOT NULL,
    proveedor_nit character varying(20)
);


ALTER TABLE public.articulo OWNER TO postgres;

--
-- Name: articulo_id_articulo_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.articulo_id_articulo_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.articulo_id_articulo_seq OWNER TO postgres;

--
-- Name: articulo_id_articulo_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.articulo_id_articulo_seq OWNED BY public.articulo.id_articulo;


--
-- Name: cliente; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cliente (
    documento character varying(20) NOT NULL,
    tipo_documento public.tipo_documento_enum NOT NULL,
    nombre character varying(50) NOT NULL,
    apellido character varying(50) NOT NULL,
    tipo_cliente character varying(20) NOT NULL,
    telefono character varying(15),
    email character varying(100),
    ciudad character varying(50),
    direccion character varying(100),
    fecha_registro date
);


ALTER TABLE public.cliente OWNER TO postgres;

--
-- Name: control_cambio; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.control_cambio (
    id_cambio integer NOT NULL,
    usuario character varying(60) NOT NULL,
    fecha timestamp without time zone DEFAULT now() NOT NULL,
    accion character varying(80) NOT NULL,
    objeto character varying(80) NOT NULL
);


ALTER TABLE public.control_cambio OWNER TO postgres;

--
-- Name: control_cambio_id_cambio_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.control_cambio_id_cambio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.control_cambio_id_cambio_seq OWNER TO postgres;

--
-- Name: control_cambio_id_cambio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.control_cambio_id_cambio_seq OWNED BY public.control_cambio.id_cambio;


--
-- Name: disenadora; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disenadora (
    documento character varying(20) NOT NULL,
    nombre character varying(50) NOT NULL,
    apellido character varying(50) NOT NULL,
    especialidad public.especialidad_disenadora_enum,
    telefono character varying(15),
    email character varying(100),
    fecha_ingreso date,
    tarifa_hora numeric(10,0)
);


ALTER TABLE public.disenadora OWNER TO postgres;

--
-- Name: fotografo; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.fotografo (
    documento character varying(20) NOT NULL,
    nombre character varying(100) NOT NULL,
    telefono character varying(15),
    email character varying(100),
    tarifa_sesion numeric(12,0),
    portafolio_url character varying(100)
);


ALTER TABLE public.fotografo OWNER TO postgres;

--
-- Name: pago; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.pago (
    numero_factura character varying(20) NOT NULL,
    proyecto_codigo character varying(20) NOT NULL,
    monto numeric(15,0) NOT NULL,
    metodo public.metodo_pago_enum,
    fecha date,
    tipo public.tipo_pago_enum,
    estado public.estado_pago_enum
);


ALTER TABLE public.pago OWNER TO postgres;

--
-- Name: propiedad; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.propiedad (
    id_propiedad integer NOT NULL,
    direccion character varying(100) NOT NULL,
    ciudad character varying(50) NOT NULL,
    barrio character varying(50),
    tipo public.tipo_propiedad_enum NOT NULL,
    m2 numeric(8,2),
    habitaciones smallint,
    banos smallint,
    estrato smallint,
    estado public.estado_propiedad_enum,
    amoblada boolean,
    objetivo public.objetivo_propiedad_enum,
    valor_estimado numeric(15,0),
    cliente_documento character varying(20) NOT NULL
);


ALTER TABLE public.propiedad OWNER TO postgres;

--
-- Name: propiedad_id_propiedad_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.propiedad_id_propiedad_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.propiedad_id_propiedad_seq OWNER TO postgres;

--
-- Name: propiedad_id_propiedad_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.propiedad_id_propiedad_seq OWNED BY public.propiedad.id_propiedad;


--
-- Name: proveedor; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.proveedor (
    nit character varying(20) NOT NULL,
    nombre character varying(100) NOT NULL,
    categoria public.categoria_proveedor_enum,
    ciudad character varying(50),
    telefono character varying(15),
    email character varying(100),
    calificacion smallint,
    CONSTRAINT proveedor_calificacion_check CHECK (((calificacion >= 1) AND (calificacion <= 5)))
);


ALTER TABLE public.proveedor OWNER TO postgres;

--
-- Name: proyecto; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.proyecto (
    codigo character varying(20) NOT NULL,
    id_propiedad integer NOT NULL,
    disenadora_documento character varying(20) NOT NULL,
    fecha_solicitud date,
    fecha_visita date,
    fecha_inicio date,
    fecha_fin date,
    estado public.estado_proyecto_enum NOT NULL,
    presupuesto numeric(15,0),
    costo_final numeric(15,0),
    prioridad public.prioridad_proyecto_enum,
    observaciones text
);


ALTER TABLE public.proyecto OWNER TO postgres;

--
-- Name: proyecto_servicio; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.proyecto_servicio (
    id_proyecto_servicio integer NOT NULL,
    proyecto_codigo character varying(20) NOT NULL,
    id_servicio integer NOT NULL,
    costo numeric(12,0),
    fecha_ejecucion date,
    estado public.estado_proyecto_servicio_enum,
    fotografo_documento character varying(20)
);


ALTER TABLE public.proyecto_servicio OWNER TO postgres;

--
-- Name: proyecto_servicio_id_proyecto_servicio_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.proyecto_servicio_id_proyecto_servicio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.proyecto_servicio_id_proyecto_servicio_seq OWNER TO postgres;

--
-- Name: proyecto_servicio_id_proyecto_servicio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.proyecto_servicio_id_proyecto_servicio_seq OWNED BY public.proyecto_servicio.id_proyecto_servicio;


--
-- Name: servicio; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.servicio (
    id_servicio integer NOT NULL,
    nombre character varying(50) NOT NULL,
    categoria public.categoria_servicio_enum,
    precio_base numeric(12,0) NOT NULL,
    duracion_estimada_dias smallint
);


ALTER TABLE public.servicio OWNER TO postgres;

--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.servicio_id_servicio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.servicio_id_servicio_seq OWNER TO postgres;

--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.servicio_id_servicio_seq OWNED BY public.servicio.id_servicio;


--
-- Name: articulo id_articulo; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.articulo ALTER COLUMN id_articulo SET DEFAULT nextval('public.articulo_id_articulo_seq'::regclass);


--
-- Name: control_cambio id_cambio; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.control_cambio ALTER COLUMN id_cambio SET DEFAULT nextval('public.control_cambio_id_cambio_seq'::regclass);


--
-- Name: propiedad id_propiedad; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.propiedad ALTER COLUMN id_propiedad SET DEFAULT nextval('public.propiedad_id_propiedad_seq'::regclass);


--
-- Name: proyecto_servicio id_proyecto_servicio; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto_servicio ALTER COLUMN id_proyecto_servicio SET DEFAULT nextval('public.proyecto_servicio_id_proyecto_servicio_seq'::regclass);


--
-- Name: servicio id_servicio; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.servicio ALTER COLUMN id_servicio SET DEFAULT nextval('public.servicio_id_servicio_seq'::regclass);


--
-- Data for Name: articulo; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.articulo (id_articulo, nombre, categoria, ambiente, cantidad, precio_unitario, estado_compra, id_proyecto_servicio, proveedor_nit) FROM stdin;
1	Sofá Minimalista 3 Cuerpos	Mueble	Sala	5	450	COMPRADO	1	0991234567001
2	Mesa de Comedor Vidrio	Mueble	Comedor	3	220	COMPRADO	1	0991234567001
3	Alfombra Geométrica	Textil	Sala	10	85	COMPRADO	3	1791234567001
\.


--
-- Data for Name: cliente; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.cliente (documento, tipo_documento, nombre, apellido, tipo_cliente, telefono, email, ciudad, direccion, fecha_registro) FROM stdin;
0912345678	CÉDULA	Carlos	Mendoza	Propietario	0991234567	carlos.mendoza@email.com	Guayaquil	Samanes 7 Mz 400	2026-07-01
1712345678	CÉDULA	María	López	Inmobiliaria	0987654321	maria.inmuebles@email.com	Quito	Av. Amazonas y Naciones Unidas	2026-07-11
0102345678	CÉDULA	Juan	Pérez	Inversionista	0971122334	juan.perez@email.com	Cuenca	Calle Larga 10-20	2026-07-21
0909987976	CÉDULA	Rafaella	BJGVCJHBHKD	Particular	0987809	ebehgvjchabcjvkAN	Cuenca	Coknewjnvwjvpo	2026-07-31
0954733200	CÉDULA	Allan	Becerra	Particular	0987808877	becerraallan2005@gmail.com	Cuenca	Coop. 7 lagos	2026-07-31
\.


--
-- Data for Name: control_cambio; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.control_cambio (id_cambio, usuario, fecha, accion, objeto) FROM stdin;
31	postgres	2026-07-31 13:48:00.170544	INSERT	Tablacliente
32	postgres	2026-07-31 13:48:00.170544	INSERT	Tablacliente
33	postgres	2026-07-31 13:48:00.170544	INSERT	Tablacliente
34	postgres	2026-07-31 13:48:00.176008	INSERT	Tablapropiedad
35	postgres	2026-07-31 13:48:00.176008	INSERT	Tablapropiedad
36	postgres	2026-07-31 13:48:00.176008	INSERT	Tablapropiedad
37	postgres	2026-07-31 13:48:00.179443	INSERT	Tabladisenadora
38	postgres	2026-07-31 13:48:00.179443	INSERT	Tabladisenadora
39	postgres	2026-07-31 13:48:00.182169	INSERT	Tablafotografo
40	postgres	2026-07-31 13:48:00.182169	INSERT	Tablafotografo
41	postgres	2026-07-31 13:48:00.184685	INSERT	Tablaproveedor
42	postgres	2026-07-31 13:48:00.184685	INSERT	Tablaproveedor
43	postgres	2026-07-31 13:48:00.187051	INSERT	Tablaservicio
44	postgres	2026-07-31 13:48:00.187051	INSERT	Tablaservicio
45	postgres	2026-07-31 13:48:00.187051	INSERT	Tablaservicio
46	postgres	2026-07-31 13:48:00.189326	INSERT	Tablaproyecto
47	postgres	2026-07-31 13:48:00.189326	INSERT	Tablaproyecto
48	postgres	2026-07-31 13:48:00.189326	INSERT	Tablaproyecto
49	postgres	2026-07-31 13:48:00.192122	INSERT	Tablaproyecto_servicio
50	postgres	2026-07-31 13:48:00.192122	INSERT	Tablaproyecto_servicio
51	postgres	2026-07-31 13:48:00.192122	INSERT	Tablaproyecto_servicio
52	postgres	2026-07-31 13:48:00.194682	INSERT	Tablaarticulo
53	postgres	2026-07-31 13:48:00.194682	INSERT	Tablaarticulo
54	postgres	2026-07-31 13:48:00.194682	INSERT	Tablaarticulo
55	postgres	2026-07-31 13:48:00.197233	INSERT	Tablapago
56	postgres	2026-07-31 13:48:00.197233	INSERT	Tablapago
57	postgres	2026-07-31 13:48:00.197233	INSERT	Tablapago
58	postgres	2026-07-31 17:43:51.102151	INSERT	Tablacliente
59	postgres	2026-07-31 17:44:44.067323	INSERT	Tablacliente
\.


--
-- Data for Name: disenadora; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disenadora (documento, nombre, apellido, especialidad, telefono, email, fecha_ingreso, tarifa_hora) FROM stdin;
0923456781	Ana	García	Minimalista	0981112222	ana.diseno@email.com	2025-07-31	45
1723456782	Sofía	Ramírez	Clásico	0993334444	sofia.r@email.com	2026-01-12	50
\.


--
-- Data for Name: fotografo; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.fotografo (documento, nombre, telefono, email, tarifa_sesion, portafolio_url) FROM stdin;
0934567812	David Suárez	0975556666	david.foto@email.com	150	www.davidsfoto.com
1734567823	Luis Torres	0967778888	luis.t@email.com	120	www.ltorresphoto.com
\.


--
-- Data for Name: pago; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.pago (numero_factura, proyecto_codigo, monto, metodo, fecha, tipo, estado) FROM stdin;
FAC-001	PRJ-2023-001	400	Transferencia	2026-07-19	Anticipo	PAGADO
FAC-002	PRJ-2023-003	1000	Tarjeta Crédito	2026-06-21	Anticipo	PAGADO
FAC-003	PRJ-2023-003	1100	Transferencia	2026-07-11	Abono	PAGADO
\.


--
-- Data for Name: propiedad; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.propiedad (id_propiedad, direccion, ciudad, barrio, tipo, m2, habitaciones, banos, estrato, estado, amoblada, objetivo, valor_estimado, cliente_documento) FROM stdin;
101	Samanes 7 Mz 400 Villa 1	Guayaquil	Samanes	Casa	120.50	3	2	4	Disponible	f	Venta	85000	0912345678
102	Av. Amazonas Edificio Zafiro Piso 4	Quito	La Carolina	Apartamento	85.00	2	2	5	Disponible	f	Arriendo	110000	1712345678
103	Challuabamba Sector Centro	Cuenca	Challuabamba	Finca	350.00	4	4	5	Disponible	t	Venta	250000	0102345678
\.


--
-- Data for Name: proveedor; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.proveedor (nit, nombre, categoria, ciudad, telefono, email, calificacion) FROM stdin;
0991234567001	Muebles Express	Muebles	Guayaquil	042123456	ventas@muebles.com	4
1791234567001	DecoHogar	Decoración	Quito	022987654	info@decohogar.com	5
\.


--
-- Data for Name: proyecto; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.proyecto (codigo, id_propiedad, disenadora_documento, fecha_solicitud, fecha_visita, fecha_inicio, fecha_fin, estado, presupuesto, costo_final, prioridad, observaciones) FROM stdin;
PRJ-2023-001	101	0923456781	2026-07-16	2026-07-21	2026-07-26	2026-08-02	EN_EJECUCION	800	0	ALTA	Cliente urgente por vender.
PRJ-2023-002	102	1723456782	2026-07-26	2026-07-29	\N	\N	EN_EJECUCION	1500	0	MEDIA	Esperando confirmación de presupuesto.
PRJ-2023-003	103	0923456781	2026-06-16	2026-06-21	2026-06-26	2026-07-11	FINALIZADO	2000	2100	ALTA	Se vendió en 2 semanas.
\.


--
-- Data for Name: proyecto_servicio; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.proyecto_servicio (id_proyecto_servicio, proyecto_codigo, id_servicio, costo, fecha_ejecucion, estado, fotografo_documento) FROM stdin;
1	PRJ-2023-001	1	500	2026-07-27	COMPLETADO	\N
2	PRJ-2023-001	3	150	2026-07-31	PENDIENTE	0934567812
3	PRJ-2023-003	2	1300	2026-07-01	COMPLETADO	\N
\.


--
-- Data for Name: servicio; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.servicio (id_servicio, nombre, categoria, precio_base, duracion_estimada_dias) FROM stdin;
1	Staging Básico	Diseño Interior	500	3
2	Staging Completo	Diseño Interior	1200	7
3	Fotografía Pro	Fotografía	150	2
\.


--
-- Name: articulo_id_articulo_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.articulo_id_articulo_seq', 4, true);


--
-- Name: control_cambio_id_cambio_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.control_cambio_id_cambio_seq', 59, true);


--
-- Name: propiedad_id_propiedad_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.propiedad_id_propiedad_seq', 104, true);


--
-- Name: proyecto_servicio_id_proyecto_servicio_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.proyecto_servicio_id_proyecto_servicio_seq', 4, true);


--
-- Name: servicio_id_servicio_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.servicio_id_servicio_seq', 4, true);


--
-- Name: articulo articulo_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.articulo
    ADD CONSTRAINT articulo_pkey PRIMARY KEY (id_articulo);


--
-- Name: cliente cliente_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cliente
    ADD CONSTRAINT cliente_pkey PRIMARY KEY (documento);


--
-- Name: control_cambio control_cambio_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.control_cambio
    ADD CONSTRAINT control_cambio_pkey PRIMARY KEY (id_cambio);


--
-- Name: disenadora disenadora_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disenadora
    ADD CONSTRAINT disenadora_pkey PRIMARY KEY (documento);


--
-- Name: fotografo fotografo_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.fotografo
    ADD CONSTRAINT fotografo_pkey PRIMARY KEY (documento);


--
-- Name: pago pago_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pago
    ADD CONSTRAINT pago_pkey PRIMARY KEY (numero_factura);


--
-- Name: propiedad propiedad_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.propiedad
    ADD CONSTRAINT propiedad_pkey PRIMARY KEY (id_propiedad);


--
-- Name: proveedor proveedor_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proveedor
    ADD CONSTRAINT proveedor_pkey PRIMARY KEY (nit);


--
-- Name: proyecto proyecto_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto
    ADD CONSTRAINT proyecto_pkey PRIMARY KEY (codigo);


--
-- Name: proyecto_servicio proyecto_servicio_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto_servicio
    ADD CONSTRAINT proyecto_servicio_pkey PRIMARY KEY (id_proyecto_servicio);


--
-- Name: servicio servicio_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.servicio
    ADD CONSTRAINT servicio_pkey PRIMARY KEY (id_servicio);


--
-- Name: articulo trg_articulo; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_articulo AFTER INSERT OR DELETE OR UPDATE ON public.articulo FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: cliente trg_cliente; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_cliente AFTER INSERT OR DELETE OR UPDATE ON public.cliente FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: disenadora trg_disenadora; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_disenadora AFTER INSERT OR DELETE OR UPDATE ON public.disenadora FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: fotografo trg_fotografo; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_fotografo AFTER INSERT OR DELETE OR UPDATE ON public.fotografo FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: pago trg_pago; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_pago AFTER INSERT OR DELETE OR UPDATE ON public.pago FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: propiedad trg_propiedad; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_propiedad AFTER INSERT OR DELETE OR UPDATE ON public.propiedad FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: proveedor trg_proveedor; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_proveedor AFTER INSERT OR DELETE OR UPDATE ON public.proveedor FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: proyecto trg_proyecto; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_proyecto AFTER INSERT OR DELETE OR UPDATE ON public.proyecto FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: proyecto_servicio trg_proyecto_servicio; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_proyecto_servicio AFTER INSERT OR DELETE OR UPDATE ON public.proyecto_servicio FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: servicio trg_servicio; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_servicio AFTER INSERT OR DELETE OR UPDATE ON public.servicio FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();


--
-- Name: articulo articulo_id_proyecto_servicio_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.articulo
    ADD CONSTRAINT articulo_id_proyecto_servicio_fkey FOREIGN KEY (id_proyecto_servicio) REFERENCES public.proyecto_servicio(id_proyecto_servicio);


--
-- Name: articulo articulo_proveedor_nit_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.articulo
    ADD CONSTRAINT articulo_proveedor_nit_fkey FOREIGN KEY (proveedor_nit) REFERENCES public.proveedor(nit);


--
-- Name: pago pago_proyecto_codigo_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pago
    ADD CONSTRAINT pago_proyecto_codigo_fkey FOREIGN KEY (proyecto_codigo) REFERENCES public.proyecto(codigo);


--
-- Name: propiedad propiedad_cliente_documento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.propiedad
    ADD CONSTRAINT propiedad_cliente_documento_fkey FOREIGN KEY (cliente_documento) REFERENCES public.cliente(documento);


--
-- Name: proyecto proyecto_disenadora_documento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto
    ADD CONSTRAINT proyecto_disenadora_documento_fkey FOREIGN KEY (disenadora_documento) REFERENCES public.disenadora(documento);


--
-- Name: proyecto proyecto_id_propiedad_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto
    ADD CONSTRAINT proyecto_id_propiedad_fkey FOREIGN KEY (id_propiedad) REFERENCES public.propiedad(id_propiedad);


--
-- Name: proyecto_servicio proyecto_servicio_fotografo_documento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto_servicio
    ADD CONSTRAINT proyecto_servicio_fotografo_documento_fkey FOREIGN KEY (fotografo_documento) REFERENCES public.fotografo(documento);


--
-- Name: proyecto_servicio proyecto_servicio_id_servicio_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto_servicio
    ADD CONSTRAINT proyecto_servicio_id_servicio_fkey FOREIGN KEY (id_servicio) REFERENCES public.servicio(id_servicio);


--
-- Name: proyecto_servicio proyecto_servicio_proyecto_codigo_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proyecto_servicio
    ADD CONSTRAINT proyecto_servicio_proyecto_codigo_fkey FOREIGN KEY (proyecto_codigo) REFERENCES public.proyecto(codigo);


--
-- PostgreSQL database dump complete
--

