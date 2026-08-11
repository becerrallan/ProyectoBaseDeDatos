-- =====================================================================================
--  FUNCIONES DE BUSQUEDA Y CORRECCION DE NOMBRES DE PROCEDIMIENTOS
--  Base de datos: HomeStaging (PostgreSQL)
--
--  Este script cubre dos huecos entre el codigo Java y la base de datos:
--
--  1. BusquedaDAO invoca diez funciones fn_buscar_* (una por tabla de negocio) que no
--     estaban definidas en ningun script versionado. Sin ellas, el buscador de cada
--     modulo falla con "function does not exist".
--
--  2. DisenadoraDAO invoca insertar_disenadora y eliminar_disenadora, pero los
--     procedimientos estaban creados como insertardisenadora y eliminardisenadora,
--     sin guion bajo. Crear o borrar una disenadora fallaba.
--
--  Cada funcion de busqueda recibe un termino y devuelve las filas cuyo texto lo
--  contiene, sin distinguir mayusculas. Con termino vacio devuelve todas las filas, que
--  es el comportamiento que espera la interfaz al limpiar el cuadro de busqueda.
--
--  Se declaran como RETURNS SETOF <tabla> para que las columnas coincidan exactamente
--  con las de la tabla, que es lo que leen los mapeadores de BusquedaDAO.
-- =====================================================================================


-- -------------------------------------------------------------------------------------
--  1. CORRECCION DE NOMBRES: procedimientos de disenadora
-- -------------------------------------------------------------------------------------

CREATE OR REPLACE PROCEDURE public.insertar_disenadora(
    IN p_documento     character varying,
    IN p_nombre        character varying,
    IN p_apellido      character varying,
    IN p_especialidad  character varying,
    IN p_telefono      character varying,
    IN p_email         character varying,
    IN p_fecha_ingreso date,
    IN p_tarifa_hora   numeric
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO public.disenadora (documento, nombre, apellido, especialidad,
                                   telefono, email, fecha_ingreso, tarifa_hora)
    VALUES (p_documento, p_nombre, p_apellido,
            p_especialidad::public.especialidad_disenadora_enum,
            p_telefono, p_email, p_fecha_ingreso, p_tarifa_hora);
END;
$$;

CREATE OR REPLACE PROCEDURE public.eliminar_disenadora(IN p_documento character varying)
LANGUAGE plpgsql
AS $$
BEGIN
    DELETE FROM public.disenadora WHERE documento = p_documento;
END;
$$;


-- -------------------------------------------------------------------------------------
--  2. FUNCIONES DE BUSQUEDA
-- -------------------------------------------------------------------------------------

CREATE OR REPLACE FUNCTION public.fn_buscar_clientes(p_termino text)
RETURNS SETOF public.cliente
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT c.* FROM public.cliente c
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR c.documento             ILIKE v
        OR c.nombre                ILIKE v
        OR c.apellido              ILIKE v
        OR (c.nombre || ' ' || c.apellido) ILIKE v
        OR COALESCE(c.email, '')   ILIKE v
        OR COALESCE(c.telefono,'') ILIKE v
        OR COALESCE(c.ciudad, '')  ILIKE v
        OR COALESCE(c.direccion,'') ILIKE v
        OR c.tipo_documento::text  ILIKE v
        OR c.tipo_cliente::text    ILIKE v
     ORDER BY c.apellido, c.nombre;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_propiedades(p_termino text)
RETURNS SETOF public.propiedad
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT p.* FROM public.propiedad p
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR p.id_propiedad::text     ILIKE v
        OR p.direccion              ILIKE v
        OR p.ciudad                 ILIKE v
        OR COALESCE(p.barrio, '')   ILIKE v
        OR p.tipo::text             ILIKE v
        OR COALESCE(p.estado::text, '')    ILIKE v
        OR COALESCE(p.objetivo::text, '')  ILIKE v
        OR p.cliente_documento      ILIKE v
     ORDER BY p.id_propiedad;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_disenadoras(p_termino text)
RETURNS SETOF public.disenadora
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT d.* FROM public.disenadora d
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR d.documento              ILIKE v
        OR d.nombre                 ILIKE v
        OR d.apellido               ILIKE v
        OR (d.nombre || ' ' || d.apellido) ILIKE v
        OR COALESCE(d.especialidad::text, '') ILIKE v
        OR COALESCE(d.telefono, '') ILIKE v
        OR COALESCE(d.email, '')    ILIKE v
     ORDER BY d.apellido, d.nombre;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_fotografos(p_termino text)
RETURNS SETOF public.fotografo
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT f.* FROM public.fotografo f
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR f.documento                   ILIKE v
        OR f.nombre                      ILIKE v
        OR COALESCE(f.telefono, '')      ILIKE v
        OR COALESCE(f.email, '')         ILIKE v
        OR COALESCE(f.portafolio_url,'') ILIKE v
     ORDER BY f.nombre;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_proveedores(p_termino text)
RETURNS SETOF public.proveedor
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT pv.* FROM public.proveedor pv
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR pv.nit                        ILIKE v
        OR pv.nombre                     ILIKE v
        OR COALESCE(pv.categoria::text,'') ILIKE v
        OR COALESCE(pv.ciudad, '')       ILIKE v
        OR COALESCE(pv.telefono, '')     ILIKE v
        OR COALESCE(pv.email, '')        ILIKE v
     ORDER BY pv.nombre;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_servicios(p_termino text)
RETURNS SETOF public.servicio
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT s.* FROM public.servicio s
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR s.id_servicio::text            ILIKE v
        OR s.nombre                       ILIKE v
        OR COALESCE(s.categoria::text,'') ILIKE v
     ORDER BY s.nombre;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_proyectos(p_termino text)
RETURNS SETOF public.proyecto
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT p.* FROM public.proyecto p
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR p.codigo                        ILIKE v
        OR p.id_propiedad::text            ILIKE v
        OR p.disenadora_documento          ILIKE v
        OR p.estado::text                  ILIKE v
        OR COALESCE(p.prioridad::text, '') ILIKE v
        OR COALESCE(p.observaciones, '')   ILIKE v
     ORDER BY p.codigo;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_proyecto_servicios(p_termino text)
RETURNS SETOF public.proyecto_servicio
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT ps.* FROM public.proyecto_servicio ps
      LEFT JOIN public.servicio s ON s.id_servicio = ps.id_servicio
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR ps.id_proyecto_servicio::text        ILIKE v
        OR ps.proyecto_codigo                   ILIKE v
        OR COALESCE(s.nombre, '')               ILIKE v
        OR COALESCE(ps.estado::text, '')        ILIKE v
        OR COALESCE(ps.fotografo_documento, '') ILIKE v
     ORDER BY ps.id_proyecto_servicio;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_articulos(p_termino text)
RETURNS SETOF public.articulo
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT a.* FROM public.articulo a
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR a.id_articulo::text                ILIKE v
        OR a.nombre                           ILIKE v
        OR COALESCE(a.categoria::text, '')    ILIKE v
        OR COALESCE(a.ambiente::text, '')     ILIKE v
        OR COALESCE(a.estado_compra::text,'') ILIKE v
        OR COALESCE(a.proveedor_nit, '')      ILIKE v
     ORDER BY a.id_articulo;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_buscar_pagos(p_termino text)
RETURNS SETOF public.pago
LANGUAGE plpgsql
AS $$
DECLARE
    v text := '%' || COALESCE(TRIM(p_termino), '') || '%';
BEGIN
    RETURN QUERY
    SELECT pg.* FROM public.pago pg
     WHERE COALESCE(TRIM(p_termino), '') = ''
        OR pg.numero_factura            ILIKE v
        OR pg.proyecto_codigo           ILIKE v
        OR pg.monto::text               ILIKE v
        OR COALESCE(pg.metodo::text,'') ILIKE v
        OR COALESCE(pg.tipo::text, '')  ILIKE v
        OR COALESCE(pg.estado::text,'') ILIKE v
     ORDER BY pg.fecha DESC NULLS LAST, pg.numero_factura;
END;
$$;


-- -------------------------------------------------------------------------------------
--  VERIFICACION
-- -------------------------------------------------------------------------------------
--   SELECT count(*) FROM public.fn_buscar_clientes('');          -- todas las filas
--   SELECT count(*) FROM public.fn_buscar_clientes('Guayaquil'); -- filtradas
--   CALL public.insertar_disenadora('0000000000','Prueba','Prueba','Moderno',
--                                   '0990000000','p@p.com', CURRENT_DATE, 10);
--   CALL public.eliminar_disenadora('0000000000');
-- =====================================================================================
