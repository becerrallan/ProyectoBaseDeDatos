-- =====================================================================
-- SCRIPT TOTAL DE ACTUALIZACIÓN DE TODAS LAS FUNCIONES Y PROCEDIMIENTOS
-- ALMACENADOS EN POSTGRESQL PARA COMPATIBILIDAD 100% CON ENUMS
-- Base de Datos: HomeStaging
-- =====================================================================

-- Eliminar funciones antes de recrear para evitar errores de cambio de firma/tipos
DROP FUNCTION IF EXISTS public.listar_clientes();
DROP FUNCTION IF EXISTS public.listar_propiedades();
DROP FUNCTION IF EXISTS public.listar_disenadoras();
DROP FUNCTION IF EXISTS public.listar_proyectos();
DROP FUNCTION IF EXISTS public.listar_servicios();
DROP FUNCTION IF EXISTS public.listar_proveedores();
DROP FUNCTION IF EXISTS public.listar_articulos();
DROP FUNCTION IF EXISTS public.listar_pagos();
DROP FUNCTION IF EXISTS public.listar_proyecto_servicios();
DROP FUNCTION IF EXISTS public.fn_reporte_balance_proyectos();
DROP FUNCTION IF EXISTS public.fn_reporte_inventario_articulos();
DROP FUNCTION IF EXISTS public.fn_reporte_clientes_propiedades();
DROP FUNCTION IF EXISTS public.fn_reporte_rendimiento_disenadoras(date, date);
DROP FUNCTION IF EXISTS public.fn_reporte_control_cambios(integer);

-- ---------------------------------------------------------------------
-- 1. FUNCIONES DE LISTADO (CRUD)
-- ---------------------------------------------------------------------

CREATE OR REPLACE FUNCTION public.listar_clientes()
RETURNS TABLE(documento character varying, tipo_documento character varying, nombre character varying, apellido character varying, tipo_cliente character varying, telefono character varying, email character varying, ciudad character varying, direccion character varying, fecha_registro date)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT c.documento, c.tipo_documento::character varying, c.nombre, c.apellido,
           c.tipo_cliente::character varying, c.telefono, c.email, c.ciudad, c.direccion, c.fecha_registro
    FROM cliente c;
END;
$$;

CREATE OR REPLACE FUNCTION public.listar_propiedades()
RETURNS TABLE(id_propiedad integer, direccion character varying, ciudad character varying, barrio character varying, tipo character varying, m2 numeric, habitaciones integer, banos integer, estrato integer, estado character varying, amoblada boolean, objetivo character varying, valor_estimado bigint, cliente_documento character varying)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT p.id_propiedad, p.direccion, p.ciudad, p.barrio, p.tipo::character varying,
           p.m2::numeric, p.habitaciones::integer, p.banos::integer, p.estrato::integer, p.estado::character varying,
           p.amoblada, p.objetivo::character varying, p.valor_estimado::bigint, p.cliente_documento
    FROM propiedad p;
END;
$$;

CREATE OR REPLACE FUNCTION public.listar_disenadoras()
RETURNS TABLE(documento character varying, nombre character varying, apellido character varying, especialidad character varying, telefono character varying, email character varying, fecha_ingreso date, tarifa_hora numeric)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT d.documento, d.nombre, d.apellido, d.especialidad::character varying,
           d.telefono, d.email, d.fecha_ingreso, d.tarifa_hora::numeric
    FROM disenadora d;
END;
$$;

CREATE OR REPLACE FUNCTION public.listar_proyectos()
RETURNS TABLE(codigo character varying, id_propiedad integer, disenadora_documento character varying, fecha_solicitud date, fecha_visita date, fecha_inicio date, fecha_fin date, estado character varying, presupuesto numeric, costo_final numeric, prioridad character varying, observaciones text)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT p.codigo, p.id_propiedad, p.disenadora_documento, p.fecha_solicitud, p.fecha_visita,
           p.fecha_inicio, p.fecha_fin, p.estado::character varying, p.presupuesto::numeric, p.costo_final::numeric,
           p.prioridad::character varying, p.observaciones
    FROM proyecto p;
END;
$$;

CREATE OR REPLACE FUNCTION public.listar_servicios()
RETURNS TABLE(id_servicio integer, nombre character varying, categoria character varying, precio_base numeric, duracion_estimada_dias integer)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT s.id_servicio, s.nombre, s.categoria::character varying, s.precio_base::numeric, s.duracion_estimada_dias::integer
    FROM servicio s;
END;
$$;

CREATE OR REPLACE FUNCTION public.listar_proveedores()
RETURNS TABLE(nit character varying, nombre character varying, categoria character varying, ciudad character varying, telefono character varying, email character varying, calificacion smallint)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT p.nit, p.nombre, p.categoria::character varying, p.ciudad, p.telefono, p.email, p.calificacion::smallint
    FROM proveedor p;
END;
$$;

CREATE OR REPLACE FUNCTION public.listar_articulos()
RETURNS TABLE(id_articulo integer, nombre character varying, categoria character varying, ambiente character varying, cantidad integer, precio_unitario numeric, estado_compra character varying, id_proyecto_servicio integer, proveedor_nit character varying)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT a.id_articulo, a.nombre, a.categoria::character varying, a.ambiente::character varying,
           a.cantidad::integer, a.precio_unitario::numeric, a.estado_compra::character varying,
           a.id_proyecto_servicio, a.proveedor_nit
    FROM articulo a;
END;
$$;

CREATE OR REPLACE FUNCTION public.listar_pagos()
RETURNS TABLE(numero_factura character varying, proyecto_codigo character varying, monto numeric, metodo character varying, fecha date, tipo character varying, estado character varying)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT p.numero_factura, p.proyecto_codigo, p.monto::numeric, p.metodo::character varying,
           p.fecha, p.tipo::character varying, p.estado::character varying
    FROM pago p;
END;
$$;

CREATE OR REPLACE FUNCTION public.listar_proyecto_servicios()
RETURNS TABLE(id_proyecto_servicio integer, proyecto_codigo character varying, id_servicio integer, costo numeric, fecha_ejecucion date, estado character varying, fotografo_documento character varying)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT p.id_proyecto_servicio, p.proyecto_codigo, p.id_servicio, p.costo::numeric,
           p.fecha_ejecucion, p.estado::character varying, p.fotografo_documento
    FROM proyecto_servicio p;
END;
$$;

-- ---------------------------------------------------------------------
-- 2. FUNCIONES DE REPORTES Y AUDITORÍA
-- ---------------------------------------------------------------------

CREATE OR REPLACE FUNCTION public.fn_reporte_balance_proyectos()
RETURNS TABLE(codigo_proyecto character varying, nombre_cliente text, presupuesto numeric, costo_final numeric, total_recaudado numeric, saldo_pendiente numeric, estado_proyecto character varying, porcentaje_desviacion numeric)
LANGUAGE plpgsql AS $$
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

CREATE OR REPLACE FUNCTION public.fn_reporte_inventario_articulos()
RETURNS TABLE(categoria character varying, ambiente character varying, total_articulos bigint, stock_unidades bigint, valor_total_inventario numeric, precio_promedio numeric)
LANGUAGE plpgsql AS $$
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

CREATE OR REPLACE FUNCTION public.fn_reporte_clientes_propiedades()
RETURNS TABLE(documento_cliente character varying, nombre_completo text, tipo_cliente character varying, cantidad_propiedades bigint, valor_total_inmuebles numeric, total_proyectos bigint)
LANGUAGE plpgsql AS $$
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

CREATE OR REPLACE FUNCTION public.fn_reporte_rendimiento_disenadoras(p_fecha_inicio date DEFAULT '2000-01-01'::date, p_fecha_fin date DEFAULT '2099-12-31'::date)
RETURNS TABLE(documento_disenadora character varying, nombre_disenadora text, total_proyectos bigint, proyectos_completados bigint, promedio_dias_ejecucion numeric, monto_total_gestionado numeric)
LANGUAGE plpgsql AS $$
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

CREATE OR REPLACE FUNCTION public.fn_reporte_control_cambios(p_limite integer DEFAULT 50)
RETURNS TABLE(id_cambio integer, usuario character varying, fecha_hora timestamp without time zone, accion character varying, objeto character varying)
LANGUAGE plpgsql AS $$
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

-- ---------------------------------------------------------------------
-- 3. PROCEDIMIENTOS ALMACENADOS (INSERCIÓN Y ACTUALIZACIÓN)
-- ---------------------------------------------------------------------

CREATE OR REPLACE PROCEDURE public.insertar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente character varying, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO cliente (documento, tipo_documento, nombre, apellido, tipo_cliente, telefono, email, ciudad, direccion, fecha_registro)
    VALUES (p_documento, p_tipo_documento::public.tipo_documento_enum, p_nombre, p_apellido, p_tipo_cliente::public.tipo_cliente_enum, p_telefono, p_email, p_ciudad, p_direccion, p_fecha_registro);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_cliente(IN p_documento character varying, IN p_tipo_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_tipo_cliente character varying, IN p_telefono character varying, IN p_email character varying, IN p_ciudad character varying, IN p_direccion character varying, IN p_fecha_registro date)
LANGUAGE plpgsql AS $$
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

CREATE OR REPLACE PROCEDURE public.insertar_propiedad(IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones integer, IN p_banos integer, IN p_estrato integer, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado bigint, IN p_cliente_documento character varying)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO propiedad (direccion, ciudad, barrio, tipo, m2, habitaciones, banos, estrato, estado, amoblada, objetivo, valor_estimado, cliente_documento)
    VALUES (p_direccion, p_ciudad, p_barrio, p_tipo::public.tipo_propiedad_enum, p_m2, p_habitaciones, p_banos, p_estrato, p_estado::public.estado_propiedad_enum, p_amoblada, p_objetivo::public.objetivo_propiedad_enum, p_valor_estimado, p_cliente_documento);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_propiedad(IN p_id_propiedad integer, IN p_direccion character varying, IN p_ciudad character varying, IN p_barrio character varying, IN p_tipo character varying, IN p_m2 numeric, IN p_habitaciones integer, IN p_banos integer, IN p_estrato integer, IN p_estado character varying, IN p_amoblada boolean, IN p_objetivo character varying, IN p_valor_estimado bigint, IN p_cliente_documento character varying)
LANGUAGE plpgsql AS $$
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

CREATE OR REPLACE PROCEDURE public.insertar_proyecto(IN p_codigo character varying, IN p_id_propiedad integer, IN p_disenadora_documento character varying, IN p_fecha_solicitud date, IN p_fecha_visita date, IN p_fecha_inicio date, IN p_fecha_fin date, IN p_estado character varying, IN p_presupuesto numeric, IN p_costo_final numeric, IN p_prioridad character varying, IN p_observaciones text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO proyecto (codigo, id_propiedad, disenadora_documento, fecha_solicitud, fecha_visita, fecha_inicio, fecha_fin, estado, presupuesto, costo_final, prioridad, observaciones)
    VALUES (p_codigo, p_id_propiedad, p_disenadora_documento, p_fecha_solicitud, p_fecha_visita, p_fecha_inicio, p_fecha_fin, p_estado::public.estado_proyecto_enum, p_presupuesto, p_costo_final, p_prioridad::public.prioridad_proyecto_enum, p_observaciones);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_proyecto(IN p_codigo character varying, IN p_id_propiedad integer, IN p_disenadora_documento character varying, IN p_fecha_solicitud date, IN p_fecha_visita date, IN p_fecha_inicio date, IN p_fecha_fin date, IN p_estado character varying, IN p_presupuesto numeric, IN p_costo_final numeric, IN p_prioridad character varying, IN p_observaciones text)
LANGUAGE plpgsql AS $$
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

CREATE OR REPLACE PROCEDURE public.insertar_servicio(IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias integer)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO servicio (nombre, categoria, precio_base, duracion_estimada_dias)
    VALUES (p_nombre, p_categoria::public.categoria_servicio_enum, p_precio_base, p_duracion_estimada_dias);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_servicio(IN p_id_servicio integer, IN p_nombre character varying, IN p_categoria character varying, IN p_precio_base numeric, IN p_duracion_estimada_dias integer)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE servicio
    SET nombre = p_nombre, categoria = p_categoria::public.categoria_servicio_enum,
        precio_base = p_precio_base, duracion_estimada_dias = p_duracion_estimada_dias
    WHERE id_servicio = p_id_servicio;
END;
$$;

CREATE OR REPLACE PROCEDURE public.insertar_proveedor(IN p_nit character varying, IN p_nombre character varying, IN p_categoria character varying, IN p_ciudad character varying, IN p_telefono character varying, IN p_email character varying, IN p_calificacion smallint)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO proveedor (nit, nombre, categoria, ciudad, telefono, email, calificacion)
    VALUES (p_nit, p_nombre, p_categoria::public.categoria_proveedor_enum, p_ciudad, p_telefono, p_email, p_calificacion);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_proveedor(IN p_nit character varying, IN p_nombre character varying, IN p_categoria character varying, IN p_ciudad character varying, IN p_telefono character varying, IN p_email character varying, IN p_calificacion smallint)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE proveedor
    SET nombre = p_nombre, categoria = p_categoria::public.categoria_proveedor_enum,
        ciudad = p_ciudad, telefono = p_telefono, email = p_email, calificacion = p_calificacion
    WHERE nit = p_nit;
END;
$$;

CREATE OR REPLACE PROCEDURE public.insertar_articulo(IN p_nombre character varying, IN p_categoria character varying, IN p_ambiente character varying, IN p_cantidad integer, IN p_precio_unitario numeric, IN p_estado_compra character varying, IN p_id_proyecto_servicio integer, IN p_proveedor_nit character varying)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO articulo (nombre, categoria, ambiente, cantidad, precio_unitario, estado_compra, id_proyecto_servicio, proveedor_nit)
    VALUES (p_nombre, p_categoria::public.categoria_articulo_enum, p_ambiente::public.ambiente_articulo_enum, p_cantidad, p_precio_unitario, p_estado_compra::public.estado_compra_articulo_enum, p_id_proyecto_servicio, p_proveedor_nit);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_articulo(IN p_id_articulo integer, IN p_nombre character varying, IN p_categoria character varying, IN p_ambiente character varying, IN p_cantidad integer, IN p_precio_unitario numeric, IN p_estado_compra character varying, IN p_id_proyecto_servicio integer, IN p_proveedor_nit character varying)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE articulo
    SET nombre = p_nombre, categoria = p_categoria::public.categoria_articulo_enum,
        ambiente = p_ambiente::public.ambiente_articulo_enum, cantidad = p_cantidad,
        precio_unitario = p_precio_unitario, estado_compra = p_estado_compra::public.estado_compra_articulo_enum,
        id_proyecto_servicio = p_id_proyecto_servicio, proveedor_nit = p_proveedor_nit
    WHERE id_articulo = p_id_articulo;
END;
$$;

CREATE OR REPLACE PROCEDURE public.insertar_pago(IN p_numero_factura character varying, IN p_proyecto_codigo character varying, IN p_monto numeric, IN p_metodo character varying, IN p_fecha date, IN p_tipo character varying, IN p_estado character varying)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO pago (numero_factura, proyecto_codigo, monto, metodo, fecha, tipo, estado)
    VALUES (p_numero_factura, p_proyecto_codigo, p_monto, p_metodo::public.metodo_pago_enum, p_fecha, p_tipo::public.tipo_pago_enum, p_estado::public.estado_pago_enum);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_pago(IN p_numero_factura character varying, IN p_proyecto_codigo character varying, IN p_monto numeric, IN p_metodo character varying, IN p_fecha date, IN p_tipo character varying, IN p_estado character varying)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE pago
    SET proyecto_codigo = p_proyecto_codigo, monto = p_monto,
        metodo = p_metodo::public.metodo_pago_enum, fecha = p_fecha,
        tipo = p_tipo::public.tipo_pago_enum, estado = p_estado::public.estado_pago_enum
    WHERE numero_factura = p_numero_factura;
END;
$$;

CREATE OR REPLACE PROCEDURE public.insertar_proyecto_servicio(IN p_proyecto_codigo character varying, IN p_id_servicio integer, IN p_costo numeric, IN p_fecha_ejecucion date, IN p_estado character varying, IN p_fotografo_documento character varying)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO proyecto_servicio (proyecto_codigo, id_servicio, costo, fecha_ejecucion, estado, fotografo_documento)
    VALUES (p_proyecto_codigo, p_id_servicio, p_costo, p_fecha_ejecucion, p_estado::public.estado_proyecto_servicio_enum, p_fotografo_documento);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_proyecto_servicio(IN p_id_proyecto_servicio integer, IN p_proyecto_codigo character varying, IN p_id_servicio integer, IN p_costo numeric, IN p_fecha_ejecucion date, IN p_estado character varying, IN p_fotografo_documento character varying)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE proyecto_servicio
    SET proyecto_codigo = p_proyecto_codigo, id_servicio = p_id_servicio,
        costo = p_costo, fecha_ejecucion = p_fecha_ejecucion,
        estado = p_estado::public.estado_proyecto_servicio_enum, fotografo_documento = p_fotografo_documento
    WHERE id_proyecto_servicio = p_id_proyecto_servicio;
END;
$$;

CREATE OR REPLACE PROCEDURE public.insertardisenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO disenadora (documento, nombre, apellido, especialidad, telefono, email, fecha_ingreso, tarifa_hora)
    VALUES (p_documento, p_nombre, p_apellido, p_especialidad::public.especialidad_disenadora_enum, p_telefono, p_email, p_fecha_ingreso, p_tarifa_hora);
END;
$$;

CREATE OR REPLACE PROCEDURE public.actualizar_disenadora(IN p_documento character varying, IN p_nombre character varying, IN p_apellido character varying, IN p_especialidad character varying, IN p_telefono character varying, IN p_email character varying, IN p_fecha_ingreso date, IN p_tarifa_hora numeric)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE disenadora
    SET nombre = p_nombre, apellido = p_apellido,
        especialidad = p_especialidad::public.especialidad_disenadora_enum,
        telefono = p_telefono, email = p_email, fecha_ingreso = p_fecha_ingreso, tarifa_hora = p_tarifa_hora
    WHERE documento = p_documento;
END;
$$;
