--
-- PostgreSQL database dump
--

\restrict aQS6DO6xLJ6OZAVS16kNvVwXFYuzwcYYl1jiaaTx6gtrEnmbc2hDLcPt49ost70

-- Dumped from database version 18.4
-- Dumped by pg_dump version 18.4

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
    SET nombre        = p_nombre,
        apellido      = p_apellido,
        especialidad  = p_especialidad,
        telefono      = p_telefono,
        email         = p_email,
        fecha_ingreso = p_fecha_ingreso,
        tarifa_hora   = p_tarifa_hora
    WHERE documento = p_documento;
END;
$$;


ALTER PROCEDURE public.actualizar_disenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric) OWNER TO postgres;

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
        p.presupuesto,
        p.costo_final,
        COALESCE(SUM(pg.monto), 0) AS total_recaudado,
        (p.costo_final - COALESCE(SUM(pg.monto), 0)) AS saldo_pendiente,
        p.estado AS estado_proyecto,
        ROUND(((p.costo_final - p.presupuesto) / NULLIF(p.presupuesto, 0)) * 100, 2) AS porcentaje_desviacion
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
        c.tipo_cliente::VARCHAR AS tipo_cliente,
        COUNT(DISTINCT pr.id_propiedad) AS cantidad_propiedades,
        COALESCE(SUM(DISTINCT pr.valor_estimado), 0) AS valor_total_inmuebles,
        COUNT(DISTINCT p.codigo) AS total_proyectos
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
        a.categoria,
        a.ambiente,
        COUNT(a.id_articulo) AS total_articulos,
        SUM(a.cantidad)::BIGINT AS stock_unidades,
        SUM(a.cantidad * a.precio_unitario) AS valor_total_inventario,
        ROUND(AVG(a.precio_unitario), 2) AS precio_promedio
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
        COUNT(p.codigo) AS total_proyectos,
        COUNT(CASE WHEN UPPER(p.estado) = 'FINALIZADO' THEN 1 END) AS proyectos_completados,
        ROUND(COALESCE(AVG(p.fecha_fin - p.fecha_inicio), 0), 1) AS promedio_dias_ejecucion,
        COALESCE(SUM(p.costo_final), 0) AS monto_total_gestionado
    FROM disenadora d
    LEFT JOIN proyecto p ON d.documento = p.disenadora_documento
        AND (p.fecha_solicitud BETWEEN p_fecha_inicio AND p_fecha_fin OR p.fecha_solicitud IS NULL)
    GROUP BY d.documento, d.nombre, d.apellido;
END;
$$;


ALTER FUNCTION public.fn_reporte_rendimiento_disenadoras(p_fecha_inicio date, p_fecha_fin date) OWNER TO postgres;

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
-- Name: insertardisenadora(character varying, character varying, character varying, character varying, character varying, character varying, date, numeric); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.insertardisenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    INSERT INTO disenadora (documento, nombre, apellido, especialidad,
                            telefono, email, fecha_ingreso, tarifa_hora)
    VALUES (p_documento, p_nombre, p_apellido, p_especialidad,
            p_telefono, p_email, p_fecha_ingreso, p_tarifa_hora);
END;
$$;


ALTER PROCEDURE public.insertardisenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric) OWNER TO postgres;

--
-- Name: listar_clientes(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_clientes() RETURNS TABLE(documento character varying, tipo_documento character varying, nombre character varying, apellido character varying, tipo_cliente character varying, telefono character varying, email character varying, ciudad character varying, direccion character varying, fecha_registro date)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT c.documento, c.tipo_documento, c.nombre, c.apellido,
           c.tipo_cliente, c.telefono, c.email, c.ciudad, c.direccion, c.fecha_registro
    FROM cliente c;
END;
$$;


ALTER FUNCTION public.listar_clientes() OWNER TO postgres;

--
-- Name: listar_disenadoras(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.listar_disenadoras() RETURNS TABLE(documento character varying, nombre character varying, apellido character varying, especialidad character varying, telefono character varying, email character varying, fecha_ingreso date, tarifa_hora numeric)
    LANGUAGE plpgsql
    AS $$
BEGIN
    RETURN QUERY
    SELECT d.documento, d.nombre, d.apellido, d.especialidad,
           d.telefono, d.email, d.fecha_ingreso, d.tarifa_hora
    FROM disenadora d;
END;
$$;


ALTER FUNCTION public.listar_disenadoras() OWNER TO postgres;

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
    categoria character varying(30),
    ambiente character varying(50),
    cantidad integer DEFAULT 1 NOT NULL,
    precio_unitario numeric(12,0),
    estado_compra character varying(20),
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
    tipo_documento character varying(10) NOT NULL,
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
    especialidad character varying(50),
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
    metodo character varying(20),
    fecha date,
    tipo character varying(15),
    estado character varying(15)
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
    tipo character varying(30) NOT NULL,
    m2 numeric(8,2),
    habitaciones smallint,
    banos smallint,
    estrato smallint,
    estado character varying(20),
    amoblada boolean,
    objetivo character varying(20),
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
    categoria character varying(50),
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
    estado character varying(20) NOT NULL,
    presupuesto numeric(15,0),
    costo_final numeric(15,0),
    prioridad character varying(10),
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
    estado character varying(20),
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
    categoria character varying(30),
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

\unrestrict aQS6DO6xLJ6OZAVS16kNvVwXFYuzwcYYl1jiaaTx6gtrEnmbc2hDLcPt49ost70

