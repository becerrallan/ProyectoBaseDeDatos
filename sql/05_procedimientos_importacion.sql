-- =====================================================================================
--  PROCEDIMIENTOS DE CARGA MASIVA
--  Base de datos: HomeStaging (PostgreSQL)
--
--  Traslada al motor la logica de insercion del modulo de importacion, que hasta ahora
--  vivia como sentencias SQL escritas dentro de ImportacionDAO.java. Con esto el modulo
--  de carga queda alineado con el resto del proyecto, donde la aplicacion nunca ejecuta
--  INSERT sueltos sino que invoca procedimientos almacenados mediante CALL.
--
--  Reparto de responsabilidades tras este cambio:
--    - Java  : leer el archivo, recorrer las filas y llamar al procedimiento.
--    - SQL   : convertir los tipos, insertar o actualizar, vaciar y reajustar.
--
--  Todos los parametros se reciben como texto porque asi es como llegan desde un
--  archivo CSV. La conversion a fecha, numero o tipo enumerado se hace aqui dentro, de
--  modo que la aplicacion no necesita conocer los tipos de la base.
--
--  Una cadena vacia se trata como nula: NULLIF(p_x, '') antes de cada conversion.
--
--  Cada procedimiento hace INSERT ... ON CONFLICT DO UPDATE, de manera que la carga se
--  puede repetir sin vaciar las tablas: lo que existe se actualiza y lo nuevo se inserta.
-- =====================================================================================


-- -------------------------------------------------------------------------------------
--  1. CLIENTE  (10 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_cliente(
    p_documento text, p_tipo_documento text, p_nombre text, p_apellido text,
    p_tipo_cliente text, p_telefono text, p_email text, p_ciudad text,
    p_direccion text, p_fecha_registro text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.cliente (documento, tipo_documento, nombre, apellido, tipo_cliente,
                                telefono, email, ciudad, direccion, fecha_registro)
    VALUES (p_documento,
            NULLIF(p_tipo_documento,'')::public.tipo_documento_enum,
            p_nombre, p_apellido,
            NULLIF(p_tipo_cliente,'')::public.tipo_cliente_enum,
            NULLIF(p_telefono,''), NULLIF(p_email,''), NULLIF(p_ciudad,''),
            NULLIF(p_direccion,''), NULLIF(p_fecha_registro,'')::date)
    ON CONFLICT (documento) DO UPDATE SET
        tipo_documento = EXCLUDED.tipo_documento, nombre = EXCLUDED.nombre,
        apellido = EXCLUDED.apellido, tipo_cliente = EXCLUDED.tipo_cliente,
        telefono = EXCLUDED.telefono, email = EXCLUDED.email, ciudad = EXCLUDED.ciudad,
        direccion = EXCLUDED.direccion, fecha_registro = EXCLUDED.fecha_registro;
END;
$$;


-- -------------------------------------------------------------------------------------
--  2. PROPIEDAD  (14 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_propiedad(
    p_id_propiedad text, p_direccion text, p_ciudad text, p_barrio text, p_tipo text,
    p_m2 text, p_habitaciones text, p_banos text, p_estrato text, p_estado text,
    p_amoblada text, p_objetivo text, p_valor_estimado text, p_cliente_documento text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.propiedad (id_propiedad, direccion, ciudad, barrio, tipo, m2,
                                  habitaciones, banos, estrato, estado, amoblada,
                                  objetivo, valor_estimado, cliente_documento)
    VALUES (NULLIF(p_id_propiedad,'')::integer, p_direccion, p_ciudad,
            NULLIF(p_barrio,''),
            NULLIF(p_tipo,'')::public.tipo_propiedad_enum,
            NULLIF(p_m2,'')::numeric,
            NULLIF(p_habitaciones,'')::smallint, NULLIF(p_banos,'')::smallint,
            NULLIF(p_estrato,'')::smallint,
            NULLIF(p_estado,'')::public.estado_propiedad_enum,
            NULLIF(p_amoblada,'')::boolean,
            NULLIF(p_objetivo,'')::public.objetivo_propiedad_enum,
            NULLIF(p_valor_estimado,'')::numeric, p_cliente_documento)
    ON CONFLICT (id_propiedad) DO UPDATE SET
        direccion = EXCLUDED.direccion, ciudad = EXCLUDED.ciudad, barrio = EXCLUDED.barrio,
        tipo = EXCLUDED.tipo, m2 = EXCLUDED.m2, habitaciones = EXCLUDED.habitaciones,
        banos = EXCLUDED.banos, estrato = EXCLUDED.estrato, estado = EXCLUDED.estado,
        amoblada = EXCLUDED.amoblada, objetivo = EXCLUDED.objetivo,
        valor_estimado = EXCLUDED.valor_estimado,
        cliente_documento = EXCLUDED.cliente_documento;
END;
$$;


-- -------------------------------------------------------------------------------------
--  3. DISENADORA  (8 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_disenadora(
    p_documento text, p_nombre text, p_apellido text, p_especialidad text,
    p_telefono text, p_email text, p_fecha_ingreso text, p_tarifa_hora text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.disenadora (documento, nombre, apellido, especialidad,
                                   telefono, email, fecha_ingreso, tarifa_hora)
    VALUES (p_documento, p_nombre, p_apellido,
            NULLIF(p_especialidad,'')::public.especialidad_disenadora_enum,
            NULLIF(p_telefono,''), NULLIF(p_email,''),
            NULLIF(p_fecha_ingreso,'')::date, NULLIF(p_tarifa_hora,'')::numeric)
    ON CONFLICT (documento) DO UPDATE SET
        nombre = EXCLUDED.nombre, apellido = EXCLUDED.apellido,
        especialidad = EXCLUDED.especialidad, telefono = EXCLUDED.telefono,
        email = EXCLUDED.email, fecha_ingreso = EXCLUDED.fecha_ingreso,
        tarifa_hora = EXCLUDED.tarifa_hora;
END;
$$;


-- -------------------------------------------------------------------------------------
--  4. FOTOGRAFO  (6 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_fotografo(
    p_documento text, p_nombre text, p_telefono text, p_email text,
    p_tarifa_sesion text, p_portafolio_url text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.fotografo (documento, nombre, telefono, email,
                                  tarifa_sesion, portafolio_url)
    VALUES (p_documento, p_nombre, NULLIF(p_telefono,''), NULLIF(p_email,''),
            NULLIF(p_tarifa_sesion,'')::numeric, NULLIF(p_portafolio_url,''))
    ON CONFLICT (documento) DO UPDATE SET
        nombre = EXCLUDED.nombre, telefono = EXCLUDED.telefono, email = EXCLUDED.email,
        tarifa_sesion = EXCLUDED.tarifa_sesion, portafolio_url = EXCLUDED.portafolio_url;
END;
$$;


-- -------------------------------------------------------------------------------------
--  5. PROVEEDOR  (7 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_proveedor(
    p_nit text, p_nombre text, p_categoria text, p_ciudad text,
    p_telefono text, p_email text, p_calificacion text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.proveedor (nit, nombre, categoria, ciudad, telefono, email, calificacion)
    VALUES (p_nit, p_nombre,
            NULLIF(p_categoria,'')::public.categoria_proveedor_enum,
            NULLIF(p_ciudad,''), NULLIF(p_telefono,''), NULLIF(p_email,''),
            NULLIF(p_calificacion,'')::smallint)
    ON CONFLICT (nit) DO UPDATE SET
        nombre = EXCLUDED.nombre, categoria = EXCLUDED.categoria, ciudad = EXCLUDED.ciudad,
        telefono = EXCLUDED.telefono, email = EXCLUDED.email,
        calificacion = EXCLUDED.calificacion;
END;
$$;


-- -------------------------------------------------------------------------------------
--  6. SERVICIO  (5 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_servicio(
    p_id_servicio text, p_nombre text, p_categoria text,
    p_precio_base text, p_duracion_estimada_dias text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.servicio (id_servicio, nombre, categoria, precio_base,
                                 duracion_estimada_dias)
    VALUES (NULLIF(p_id_servicio,'')::integer, p_nombre,
            NULLIF(p_categoria,'')::public.categoria_servicio_enum,
            NULLIF(p_precio_base,'')::numeric,
            NULLIF(p_duracion_estimada_dias,'')::smallint)
    ON CONFLICT (id_servicio) DO UPDATE SET
        nombre = EXCLUDED.nombre, categoria = EXCLUDED.categoria,
        precio_base = EXCLUDED.precio_base,
        duracion_estimada_dias = EXCLUDED.duracion_estimada_dias;
END;
$$;


-- -------------------------------------------------------------------------------------
--  7. PROYECTO  (12 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_proyecto(
    p_codigo text, p_id_propiedad text, p_disenadora_documento text,
    p_fecha_solicitud text, p_fecha_visita text, p_fecha_inicio text, p_fecha_fin text,
    p_estado text, p_presupuesto text, p_costo_final text, p_prioridad text,
    p_observaciones text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.proyecto (codigo, id_propiedad, disenadora_documento,
                                 fecha_solicitud, fecha_visita, fecha_inicio, fecha_fin,
                                 estado, presupuesto, costo_final, prioridad, observaciones)
    VALUES (p_codigo, NULLIF(p_id_propiedad,'')::integer, p_disenadora_documento,
            NULLIF(p_fecha_solicitud,'')::date, NULLIF(p_fecha_visita,'')::date,
            NULLIF(p_fecha_inicio,'')::date, NULLIF(p_fecha_fin,'')::date,
            NULLIF(p_estado,'')::public.estado_proyecto_enum,
            NULLIF(p_presupuesto,'')::numeric, NULLIF(p_costo_final,'')::numeric,
            NULLIF(p_prioridad,'')::public.prioridad_proyecto_enum,
            NULLIF(p_observaciones,''))
    ON CONFLICT (codigo) DO UPDATE SET
        id_propiedad = EXCLUDED.id_propiedad,
        disenadora_documento = EXCLUDED.disenadora_documento,
        fecha_solicitud = EXCLUDED.fecha_solicitud, fecha_visita = EXCLUDED.fecha_visita,
        fecha_inicio = EXCLUDED.fecha_inicio, fecha_fin = EXCLUDED.fecha_fin,
        estado = EXCLUDED.estado, presupuesto = EXCLUDED.presupuesto,
        costo_final = EXCLUDED.costo_final, prioridad = EXCLUDED.prioridad,
        observaciones = EXCLUDED.observaciones;
END;
$$;


-- -------------------------------------------------------------------------------------
--  8. PROYECTO_SERVICIO  (7 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_proyecto_servicio(
    p_id_proyecto_servicio text, p_proyecto_codigo text, p_id_servicio text,
    p_costo text, p_fecha_ejecucion text, p_estado text, p_fotografo_documento text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.proyecto_servicio (id_proyecto_servicio, proyecto_codigo,
                                          id_servicio, costo, fecha_ejecucion, estado,
                                          fotografo_documento)
    VALUES (NULLIF(p_id_proyecto_servicio,'')::integer, p_proyecto_codigo,
            NULLIF(p_id_servicio,'')::integer, NULLIF(p_costo,'')::numeric,
            NULLIF(p_fecha_ejecucion,'')::date,
            NULLIF(p_estado,'')::public.estado_proyecto_servicio_enum,
            NULLIF(p_fotografo_documento,''))
    ON CONFLICT (id_proyecto_servicio) DO UPDATE SET
        proyecto_codigo = EXCLUDED.proyecto_codigo, id_servicio = EXCLUDED.id_servicio,
        costo = EXCLUDED.costo, fecha_ejecucion = EXCLUDED.fecha_ejecucion,
        estado = EXCLUDED.estado, fotografo_documento = EXCLUDED.fotografo_documento;
END;
$$;


-- -------------------------------------------------------------------------------------
--  9. ARTICULO  (9 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_articulo(
    p_id_articulo text, p_nombre text, p_categoria text, p_ambiente text,
    p_cantidad text, p_precio_unitario text, p_estado_compra text,
    p_id_proyecto_servicio text, p_proveedor_nit text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.articulo (id_articulo, nombre, categoria, ambiente, cantidad,
                                 precio_unitario, estado_compra, id_proyecto_servicio,
                                 proveedor_nit)
    VALUES (NULLIF(p_id_articulo,'')::integer, p_nombre,
            NULLIF(p_categoria,'')::public.categoria_articulo_enum,
            NULLIF(p_ambiente,'')::public.ambiente_articulo_enum,
            NULLIF(p_cantidad,'')::integer, NULLIF(p_precio_unitario,'')::numeric,
            NULLIF(p_estado_compra,'')::public.estado_compra_articulo_enum,
            NULLIF(p_id_proyecto_servicio,'')::integer, NULLIF(p_proveedor_nit,''))
    ON CONFLICT (id_articulo) DO UPDATE SET
        nombre = EXCLUDED.nombre, categoria = EXCLUDED.categoria,
        ambiente = EXCLUDED.ambiente, cantidad = EXCLUDED.cantidad,
        precio_unitario = EXCLUDED.precio_unitario,
        estado_compra = EXCLUDED.estado_compra,
        id_proyecto_servicio = EXCLUDED.id_proyecto_servicio,
        proveedor_nit = EXCLUDED.proveedor_nit;
END;
$$;


-- -------------------------------------------------------------------------------------
--  10. PAGO  (7 columnas)
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.importar_pago(
    p_numero_factura text, p_proyecto_codigo text, p_monto text, p_metodo text,
    p_fecha text, p_tipo text, p_estado text)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO public.pago (numero_factura, proyecto_codigo, monto, metodo,
                             fecha, tipo, estado)
    VALUES (p_numero_factura, p_proyecto_codigo, NULLIF(p_monto,'')::numeric,
            NULLIF(p_metodo,'')::public.metodo_pago_enum,
            NULLIF(p_fecha,'')::date,
            NULLIF(p_tipo,'')::public.tipo_pago_enum,
            NULLIF(p_estado,'')::public.estado_pago_enum)
    ON CONFLICT (numero_factura) DO UPDATE SET
        proyecto_codigo = EXCLUDED.proyecto_codigo, monto = EXCLUDED.monto,
        metodo = EXCLUDED.metodo, fecha = EXCLUDED.fecha, tipo = EXCLUDED.tipo,
        estado = EXCLUDED.estado;
END;
$$;


-- -------------------------------------------------------------------------------------
--  11. VACIADO DE LAS TABLAS DE NEGOCIO
--      El orden es el inverso al de carga, para no violar las claves foraneas.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.vaciar_tablas_negocio()
LANGUAGE plpgsql AS $$
BEGIN
    DELETE FROM public.pago;
    DELETE FROM public.articulo;
    DELETE FROM public.proyecto_servicio;
    DELETE FROM public.proyecto;
    DELETE FROM public.servicio;
    DELETE FROM public.proveedor;
    DELETE FROM public.fotografo;
    DELETE FROM public.disenadora;
    DELETE FROM public.propiedad;
    DELETE FROM public.cliente;
END;
$$;


-- -------------------------------------------------------------------------------------
--  12. REAJUSTE DE LAS SECUENCIAS
--      Tras cargar identificadores explicitos, la secuencia debe quedar por encima del
--      ultimo valor usado. Sin esto, el primer alta desde la aplicacion chocaria con una
--      clave primaria ya existente.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE public.reajustar_secuencias()
LANGUAGE plpgsql AS $$
BEGIN
    PERFORM setval(pg_get_serial_sequence('public.propiedad','id_propiedad'),
                   COALESCE((SELECT MAX(id_propiedad) FROM public.propiedad), 1));
    PERFORM setval(pg_get_serial_sequence('public.servicio','id_servicio'),
                   COALESCE((SELECT MAX(id_servicio) FROM public.servicio), 1));
    PERFORM setval(pg_get_serial_sequence('public.proyecto_servicio','id_proyecto_servicio'),
                   COALESCE((SELECT MAX(id_proyecto_servicio) FROM public.proyecto_servicio), 1));
    PERFORM setval(pg_get_serial_sequence('public.articulo','id_articulo'),
                   COALESCE((SELECT MAX(id_articulo) FROM public.articulo), 1));
END;
$$;


-- =====================================================================================
--  VERIFICACION
-- =====================================================================================
--   SELECT proname, pronargs FROM pg_proc p JOIN pg_namespace n ON n.oid = p.pronamespace
--    WHERE n.nspname = 'public' AND proname LIKE 'importar_%' ORDER BY proname;
--   -- se esperan 10 procedimientos con 10, 14, 8, 6, 7, 5, 12, 7, 9 y 7 parametros
--
--   CALL public.importar_cliente('0999999999','CÉDULA','Prueba','Prueba','Particular',
--                                '0990000000','p@p.com','Guayaquil','Calle 1','2026-01-01');
--   SELECT * FROM public.cliente WHERE documento = '0999999999';
--   DELETE FROM public.cliente WHERE documento = '0999999999';
-- =====================================================================================
