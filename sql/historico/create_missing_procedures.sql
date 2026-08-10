-- 1. Articulo
CREATE OR REPLACE FUNCTION listar_articulos() 
RETURNS TABLE(id_articulo integer, nombre character varying, categoria character varying, ambiente character varying, cantidad integer, precio_unitario numeric, estado_compra character varying, id_proyecto_servicio integer, proveedor_nit character varying) AS $$
BEGIN
    RETURN QUERY SELECT a.id_articulo, a.nombre, a.categoria, a.ambiente, a.cantidad, a.precio_unitario, a.estado_compra, a.id_proyecto_servicio, a.proveedor_nit FROM articulo a;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE insertar_articulo(p_nombre character varying, p_categoria character varying, p_ambiente character varying, p_cantidad integer, p_precio_unitario numeric, p_estado_compra character varying, p_id_proyecto_servicio integer, p_proveedor_nit character varying) AS $$
BEGIN
    INSERT INTO articulo (nombre, categoria, ambiente, cantidad, precio_unitario, estado_compra, id_proyecto_servicio, proveedor_nit)
    VALUES (p_nombre, p_categoria, p_ambiente, p_cantidad, p_precio_unitario, p_estado_compra, p_id_proyecto_servicio, p_proveedor_nit);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE actualizar_articulo(p_id_articulo integer, p_nombre character varying, p_categoria character varying, p_ambiente character varying, p_cantidad integer, p_precio_unitario numeric, p_estado_compra character varying, p_id_proyecto_servicio integer, p_proveedor_nit character varying) AS $$
BEGIN
    UPDATE articulo SET nombre = p_nombre, categoria = p_categoria, ambiente = p_ambiente, cantidad = p_cantidad, precio_unitario = p_precio_unitario, estado_compra = p_estado_compra, id_proyecto_servicio = p_id_proyecto_servicio, proveedor_nit = p_proveedor_nit WHERE id_articulo = p_id_articulo;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE eliminar_articulo(p_id_articulo integer) AS $$
BEGIN
    DELETE FROM articulo WHERE id_articulo = p_id_articulo;
END;
$$ LANGUAGE plpgsql;

-- 2. Control_cambio (solo listar)
CREATE OR REPLACE FUNCTION listar_control_cambios() 
RETURNS TABLE(id_cambio integer, usuario character varying, fecha timestamp without time zone, accion character varying, objeto character varying) AS $$
BEGIN
    RETURN QUERY SELECT c.id_cambio, c.usuario, c.fecha, c.accion, c.objeto FROM control_cambio c;
END;
$$ LANGUAGE plpgsql;

-- 3. Fotografo
CREATE OR REPLACE FUNCTION listar_fotografos() 
RETURNS TABLE(documento character varying, nombre character varying, telefono character varying, email character varying, tarifa_sesion numeric, portafolio_url character varying) AS $$
BEGIN
    RETURN QUERY SELECT f.documento, f.nombre, f.telefono, f.email, f.tarifa_sesion, f.portafolio_url FROM fotografo f;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE insertar_fotografo(p_documento character varying, p_nombre character varying, p_telefono character varying, p_email character varying, p_tarifa_sesion numeric, p_portafolio_url character varying) AS $$
BEGIN
    INSERT INTO fotografo (documento, nombre, telefono, email, tarifa_sesion, portafolio_url)
    VALUES (p_documento, p_nombre, p_telefono, p_email, p_tarifa_sesion, p_portafolio_url);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE actualizar_fotografo(p_documento character varying, p_nombre character varying, p_telefono character varying, p_email character varying, p_tarifa_sesion numeric, p_portafolio_url character varying) AS $$
BEGIN
    UPDATE fotografo SET nombre = p_nombre, telefono = p_telefono, email = p_email, tarifa_sesion = p_tarifa_sesion, portafolio_url = p_portafolio_url WHERE documento = p_documento;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE eliminar_fotografo(p_documento character varying) AS $$
BEGIN
    DELETE FROM fotografo WHERE documento = p_documento;
END;
$$ LANGUAGE plpgsql;

-- 4. Pago
CREATE OR REPLACE FUNCTION listar_pagos() 
RETURNS TABLE(numero_factura character varying, proyecto_codigo character varying, monto numeric, metodo character varying, fecha date, tipo character varying, estado character varying) AS $$
BEGIN
    RETURN QUERY SELECT p.numero_factura, p.proyecto_codigo, p.monto, p.metodo, p.fecha, p.tipo, p.estado FROM pago p;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE insertar_pago(p_numero_factura character varying, p_proyecto_codigo character varying, p_monto numeric, p_metodo character varying, p_fecha date, p_tipo character varying, p_estado character varying) AS $$
BEGIN
    INSERT INTO pago (numero_factura, proyecto_codigo, monto, metodo, fecha, tipo, estado)
    VALUES (p_numero_factura, p_proyecto_codigo, p_monto, p_metodo, p_fecha, p_tipo, p_estado);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE actualizar_pago(p_numero_factura character varying, p_proyecto_codigo character varying, p_monto numeric, p_metodo character varying, p_fecha date, p_tipo character varying, p_estado character varying) AS $$
BEGIN
    UPDATE pago SET proyecto_codigo = p_proyecto_codigo, monto = p_monto, metodo = p_metodo, fecha = p_fecha, tipo = p_tipo, estado = p_estado WHERE numero_factura = p_numero_factura;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE eliminar_pago(p_numero_factura character varying) AS $$
BEGIN
    DELETE FROM pago WHERE numero_factura = p_numero_factura;
END;
$$ LANGUAGE plpgsql;

-- 5. Propiedad
CREATE OR REPLACE FUNCTION listar_propiedades() 
RETURNS TABLE(id_propiedad integer, direccion character varying, ciudad character varying, barrio character varying, tipo character varying, m2 numeric, habitaciones smallint, banos smallint, estrato smallint, estado character varying, amoblada boolean, objetivo character varying, valor_estimado numeric, cliente_documento character varying) AS $$
BEGIN
    RETURN QUERY SELECT p.id_propiedad, p.direccion, p.ciudad, p.barrio, p.tipo, p.m2, p.habitaciones, p.banos, p.estrato, p.estado, p.amoblada, p.objetivo, p.valor_estimado, p.cliente_documento FROM propiedad p;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE insertar_propiedad(p_direccion character varying, p_ciudad character varying, p_barrio character varying, p_tipo character varying, p_m2 numeric, p_habitaciones integer, p_banos integer, p_estrato integer, p_estado character varying, p_amoblada boolean, p_objetivo character varying, p_valor_estimado bigint, p_cliente_documento character varying) AS $$
BEGIN
    INSERT INTO propiedad (direccion, ciudad, barrio, tipo, m2, habitaciones, banos, estrato, estado, amoblada, objetivo, valor_estimado, cliente_documento)
    VALUES (p_direccion, p_ciudad, p_barrio, p_tipo::public.tipo_propiedad_enum, p_m2, p_habitaciones, p_banos, p_estrato, p_estado::public.estado_propiedad_enum, p_amoblada, p_objetivo::public.objetivo_propiedad_enum, p_valor_estimado, p_cliente_documento);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE actualizar_propiedad(p_id_propiedad integer, p_direccion character varying, p_ciudad character varying, p_barrio character varying, p_tipo character varying, p_m2 numeric, p_habitaciones integer, p_banos integer, p_estrato integer, p_estado character varying, p_amoblada boolean, p_objetivo character varying, p_valor_estimado bigint, p_cliente_documento character varying) AS $$
BEGIN
    UPDATE propiedad SET direccion = p_direccion, ciudad = p_ciudad, barrio = p_barrio,
        tipo = p_tipo::public.tipo_propiedad_enum, m2 = p_m2, habitaciones = p_habitaciones,
        banos = p_banos, estrato = p_estrato, estado = p_estado::public.estado_propiedad_enum,
        amoblada = p_amoblada, objetivo = p_objetivo::public.objetivo_propiedad_enum,
        valor_estimado = p_valor_estimado, cliente_documento = p_cliente_documento
    WHERE id_propiedad = p_id_propiedad;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE eliminar_propiedad(p_id_propiedad integer) AS $$
BEGIN
    DELETE FROM propiedad WHERE id_propiedad = p_id_propiedad;
END;
$$ LANGUAGE plpgsql;

-- 6. Proveedor
CREATE OR REPLACE FUNCTION listar_proveedores() 
RETURNS TABLE(nit character varying, nombre character varying, categoria character varying, ciudad character varying, telefono character varying, email character varying, calificacion smallint) AS $$
BEGIN
    RETURN QUERY SELECT p.nit, p.nombre, p.categoria, p.ciudad, p.telefono, p.email, p.calificacion FROM proveedor p;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE insertar_proveedor(p_nit character varying, p_nombre character varying, p_categoria character varying, p_ciudad character varying, p_telefono character varying, p_email character varying, p_calificacion smallint) AS $$
BEGIN
    INSERT INTO proveedor (nit, nombre, categoria, ciudad, telefono, email, calificacion)
    VALUES (p_nit, p_nombre, p_categoria, p_ciudad, p_telefono, p_email, p_calificacion);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE actualizar_proveedor(p_nit character varying, p_nombre character varying, p_categoria character varying, p_ciudad character varying, p_telefono character varying, p_email character varying, p_calificacion smallint) AS $$
BEGIN
    UPDATE proveedor SET nombre = p_nombre, categoria = p_categoria, ciudad = p_ciudad, telefono = p_telefono, email = p_email, calificacion = p_calificacion WHERE nit = p_nit;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE eliminar_proveedor(p_nit character varying) AS $$
BEGIN
    DELETE FROM proveedor WHERE nit = p_nit;
END;
$$ LANGUAGE plpgsql;

-- 7. Proyecto
CREATE OR REPLACE FUNCTION listar_proyectos() 
RETURNS TABLE(codigo character varying, id_propiedad integer, disenadora_documento character varying, fecha_solicitud date, fecha_visita date, fecha_inicio date, fecha_fin date, estado character varying, presupuesto numeric, costo_final numeric, prioridad character varying, observaciones text) AS $$
BEGIN
    RETURN QUERY SELECT p.codigo, p.id_propiedad, p.disenadora_documento, p.fecha_solicitud, p.fecha_visita, p.fecha_inicio, p.fecha_fin, p.estado, p.presupuesto, p.costo_final, p.prioridad, p.observaciones FROM proyecto p;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE insertar_proyecto(p_codigo character varying, p_id_propiedad integer, p_disenadora_documento character varying, p_fecha_solicitud date, p_fecha_visita date, p_fecha_inicio date, p_fecha_fin date, p_estado character varying, p_presupuesto numeric, p_costo_final numeric, p_prioridad character varying, p_observaciones text) AS $$
BEGIN
    INSERT INTO proyecto (codigo, id_propiedad, disenadora_documento, fecha_solicitud, fecha_visita, fecha_inicio, fecha_fin, estado, presupuesto, costo_final, prioridad, observaciones)
    VALUES (p_codigo, p_id_propiedad, p_disenadora_documento, p_fecha_solicitud, p_fecha_visita, p_fecha_inicio, p_fecha_fin, p_estado, p_presupuesto, p_costo_final, p_prioridad, p_observaciones);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE actualizar_proyecto(p_codigo character varying, p_id_propiedad integer, p_disenadora_documento character varying, p_fecha_solicitud date, p_fecha_visita date, p_fecha_inicio date, p_fecha_fin date, p_estado character varying, p_presupuesto numeric, p_costo_final numeric, p_prioridad character varying, p_observaciones text) AS $$
BEGIN
    UPDATE proyecto SET id_propiedad = p_id_propiedad, disenadora_documento = p_disenadora_documento, fecha_solicitud = p_fecha_solicitud, fecha_visita = p_fecha_visita, fecha_inicio = p_fecha_inicio, fecha_fin = p_fecha_fin, estado = p_estado, presupuesto = p_presupuesto, costo_final = p_costo_final, prioridad = p_prioridad, observaciones = p_observaciones WHERE codigo = p_codigo;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE eliminar_proyecto(p_codigo character varying) AS $$
BEGIN
    DELETE FROM proyecto WHERE codigo = p_codigo;
END;
$$ LANGUAGE plpgsql;

-- 8. Proyecto_Servicio
CREATE OR REPLACE FUNCTION listar_proyecto_servicios() 
RETURNS TABLE(id_proyecto_servicio integer, proyecto_codigo character varying, id_servicio integer, costo numeric, fecha_ejecucion date, estado character varying, fotografo_documento character varying) AS $$
BEGIN
    RETURN QUERY SELECT p.id_proyecto_servicio, p.proyecto_codigo, p.id_servicio, p.costo, p.fecha_ejecucion, p.estado, p.fotografo_documento FROM proyecto_servicio p;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE insertar_proyecto_servicio(p_proyecto_codigo character varying, p_id_servicio integer, p_costo numeric, p_fecha_ejecucion date, p_estado character varying, p_fotografo_documento character varying) AS $$
BEGIN
    INSERT INTO proyecto_servicio (proyecto_codigo, id_servicio, costo, fecha_ejecucion, estado, fotografo_documento)
    VALUES (p_proyecto_codigo, p_id_servicio, p_costo, p_fecha_ejecucion, p_estado, p_fotografo_documento);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE actualizar_proyecto_servicio(p_id_proyecto_servicio integer, p_proyecto_codigo character varying, p_id_servicio integer, p_costo numeric, p_fecha_ejecucion date, p_estado character varying, p_fotografo_documento character varying) AS $$
BEGIN
    UPDATE proyecto_servicio SET proyecto_codigo = p_proyecto_codigo, id_servicio = p_id_servicio, costo = p_costo, fecha_ejecucion = p_fecha_ejecucion, estado = p_estado, fotografo_documento = p_fotografo_documento WHERE id_proyecto_servicio = p_id_proyecto_servicio;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE eliminar_proyecto_servicio(p_id_proyecto_servicio integer) AS $$
BEGIN
    DELETE FROM proyecto_servicio WHERE id_proyecto_servicio = p_id_proyecto_servicio;
END;
$$ LANGUAGE plpgsql;

-- 9. Servicio
CREATE OR REPLACE FUNCTION listar_servicios() 
RETURNS TABLE(id_servicio integer, nombre character varying, categoria character varying, precio_base numeric, duracion_estimada_dias smallint) AS $$
BEGIN
    RETURN QUERY SELECT s.id_servicio, s.nombre, s.categoria, s.precio_base, s.duracion_estimada_dias FROM servicio s;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE insertar_servicio(p_nombre character varying, p_categoria character varying, p_precio_base numeric, p_duracion_estimada_dias integer) AS $$
BEGIN
    INSERT INTO servicio (nombre, categoria, precio_base, duracion_estimada_dias)
    VALUES (p_nombre, p_categoria::public.categoria_servicio_enum, p_precio_base, p_duracion_estimada_dias);
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE actualizar_servicio(p_id_servicio integer, p_nombre character varying, p_categoria character varying, p_precio_base numeric, p_duracion_estimada_dias integer) AS $$
BEGIN
    UPDATE servicio SET nombre = p_nombre, categoria = p_categoria::public.categoria_servicio_enum,
        precio_base = p_precio_base, duracion_estimada_dias = p_duracion_estimada_dias
    WHERE id_servicio = p_id_servicio;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE eliminar_servicio(p_id_servicio integer) AS $$
BEGIN
    DELETE FROM servicio WHERE id_servicio = p_id_servicio;
END;
$$ LANGUAGE plpgsql;
