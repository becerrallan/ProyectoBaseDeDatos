-- =====================================================================================
--  PROYECTO HOME STAGING — FUNCIONES DE INDICADOR Y REPORTE
--  Base de datos: HomeStaging (PostgreSQL)
--
--  Amplía las funciones ya existentes:
--    · Indicadores actuales : contar_clientes, contar_propiedades,
--                             contar_proyectos_en_progreso
--    · Reportes actuales    : fn_reporte_balance_proyectos, fn_reporte_clientes_propiedades,
--                             fn_reporte_inventario_articulos,
--                             fn_reporte_rendimiento_disenadoras,
--                             fn_reporte_control_cambios
--
--  Se respeta la convención del proyecto: RETURNS TABLE con tipos explícitos y
--  RETURN QUERY, de modo que ReportesDAO las consuma con
--      SELECT * FROM fn_nombre(...)
--  sin cambios en la capa de acceso a datos.
-- =====================================================================================


-- #####################################################################################
--  BLOQUE A — INDICADORES DE VALOR ÚNICO (tarjetas del dashboard)
--  Consumo desde Java:  SELECT fn_kpi_xxx();
-- #####################################################################################

-- -------------------------------------------------------------------------------------
--  A1. Ingresos recaudados en un período
--      PARA QUÉ: es la cifra de caja del negocio. Responde "¿cuánto entró este mes?".
--      Solo cuenta pagos efectivamente confirmados (estado PAGADO).
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_kpi_ingresos_periodo(
    p_fecha_inicio DATE DEFAULT date_trunc('month', CURRENT_DATE)::DATE,
    p_fecha_fin    DATE DEFAULT CURRENT_DATE
)
RETURNS NUMERIC
LANGUAGE plpgsql
AS $$
DECLARE
    v_total NUMERIC := 0;
BEGIN
    SELECT COALESCE(SUM(pg.monto), 0)
      INTO v_total
      FROM public.pago pg
     WHERE pg.estado = 'PAGADO'
       AND pg.fecha BETWEEN p_fecha_inicio AND p_fecha_fin;

    RETURN v_total;
END;
$$;


-- -------------------------------------------------------------------------------------
--  A2. Cartera pendiente de cobro
--      PARA QUÉ: dinero comprometido que aún no entra. Es el indicador que decide si la
--      empresa puede asumir nuevos proyectos o si primero debe cobrar los actuales.
--      Excluye proyectos cancelados y pagos anulados.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_kpi_cartera_por_cobrar()
RETURNS NUMERIC
LANGUAGE plpgsql
AS $$
DECLARE
    v_saldo NUMERIC := 0;
BEGIN
    SELECT COALESCE(SUM(sub.saldo), 0)
      INTO v_saldo
      FROM (
            SELECT COALESCE(NULLIF(p.costo_final, 0), p.presupuesto, 0)
                   - COALESCE(SUM(pg.monto) FILTER (WHERE pg.estado = 'PAGADO'), 0) AS saldo
              FROM public.proyecto p
              LEFT JOIN public.pago pg ON pg.proyecto_codigo = p.codigo
             WHERE p.estado <> 'CANCELADO'
             GROUP BY p.codigo, p.costo_final, p.presupuesto
           ) sub
     WHERE sub.saldo > 0;

    RETURN v_saldo;
END;
$$;


-- -------------------------------------------------------------------------------------
--  A3. Proyectos atrasados
--      PARA QUÉ: alerta operativa. Un proyecto en ejecución cuya fecha de fin ya pasó
--      está consumiendo mobiliario alquilado y horas de diseñadora sin facturar.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_kpi_proyectos_atrasados()
RETURNS INTEGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_total INTEGER := 0;
BEGIN
    SELECT COUNT(*)
      INTO v_total
      FROM public.proyecto p
     WHERE p.estado IN ('SOLICITADO', 'EN_VISITA', 'EN_EJECUCION')
       AND p.fecha_fin IS NOT NULL
       AND p.fecha_fin < CURRENT_DATE;

    RETURN v_total;
END;
$$;


-- -------------------------------------------------------------------------------------
--  A4. Ticket promedio por proyecto
--      PARA QUÉ: cuánto factura en promedio un proyecto cerrado. Es la base para
--      cotizar y para proyectar ingresos.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_kpi_ticket_promedio()
RETURNS NUMERIC
LANGUAGE plpgsql
AS $$
DECLARE
    v_promedio NUMERIC := 0;
BEGIN
    SELECT COALESCE(ROUND(AVG(NULLIF(p.costo_final, 0)), 2), 0)
      INTO v_promedio
      FROM public.proyecto p
     WHERE p.estado = 'FINALIZADO';

    RETURN v_promedio;
END;
$$;


-- -------------------------------------------------------------------------------------
--  A5. Duración promedio de ejecución (días)
--      PARA QUÉ: cuánto tarda realmente un proyecto. Permite comprometer plazos con el
--      cliente sobre datos y no sobre intuición, y planificar la rotación de mobiliario.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_kpi_dias_promedio_ejecucion()
RETURNS NUMERIC
LANGUAGE plpgsql
AS $$
DECLARE
    v_promedio NUMERIC := 0;
BEGIN
    SELECT COALESCE(ROUND(AVG(p.fecha_fin - p.fecha_inicio), 1), 0)
      INTO v_promedio
      FROM public.proyecto p
     WHERE p.estado = 'FINALIZADO'
       AND p.fecha_inicio IS NOT NULL
       AND p.fecha_fin IS NOT NULL;

    RETURN v_promedio;
END;
$$;



-- #####################################################################################
--  BLOQUE B — REPORTES TABULARES
--  Consumo desde Java:  SELECT * FROM fn_reporte_xxx(...);
-- #####################################################################################

-- -------------------------------------------------------------------------------------
--  B1. Servicios más solicitados
--      PARA QUÉ: dice en qué servicios se concentra la demanda y cuáles se cobran por
--      encima o por debajo del precio de catálogo. Es la información con la que se
--      decide qué servicios potenciar y cuáles reajustar de precio.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_reporte_servicios_mas_solicitados()
RETURNS TABLE(
    servicio          CHARACTER VARYING,
    categoria         CHARACTER VARYING,
    veces_contratado  BIGINT,
    ingreso_generado  NUMERIC,
    precio_base       NUMERIC,
    cobro_promedio    NUMERIC,
    variacion_pct     NUMERIC
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT s.nombre::CHARACTER VARYING                                  AS servicio,
           s.categoria::CHARACTER VARYING                               AS categoria,
           COUNT(ps.id_proyecto_servicio)                               AS veces_contratado,
           COALESCE(SUM(ps.costo), 0)::NUMERIC                          AS ingreso_generado,
           s.precio_base::NUMERIC                                       AS precio_base,
           COALESCE(ROUND(AVG(ps.costo), 2), 0)::NUMERIC                AS cobro_promedio,
           COALESCE(ROUND(
               ((AVG(ps.costo) - s.precio_base) / NULLIF(s.precio_base, 0)) * 100, 2
           ), 0)::NUMERIC                                               AS variacion_pct
      FROM public.servicio s
      LEFT JOIN public.proyecto_servicio ps
             ON ps.id_servicio = s.id_servicio
            AND ps.estado IS DISTINCT FROM 'CANCELADO'
     GROUP BY s.id_servicio, s.nombre, s.categoria, s.precio_base
     ORDER BY COUNT(ps.id_proyecto_servicio) DESC, s.nombre;
END;
$$;


-- -------------------------------------------------------------------------------------
--  B2. Proyectos atrasados (detalle)
--      PARA QUÉ: el listado accionable detrás del indicador A3. Dice qué proyecto,
--      de qué cliente, a cargo de qué diseñadora y con cuántos días de atraso.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_reporte_proyectos_atrasados()
RETURNS TABLE(
    codigo_proyecto  CHARACTER VARYING,
    cliente          TEXT,
    propiedad        CHARACTER VARYING,
    disenadora       TEXT,
    estado           CHARACTER VARYING,
    fecha_fin        DATE,
    dias_atraso      INTEGER,
    valor_proyecto   NUMERIC,
    saldo_pendiente  NUMERIC
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT p.codigo::CHARACTER VARYING,
           (c.nombre || ' ' || c.apellido)::TEXT,
           pr.direccion::CHARACTER VARYING,
           (d.nombre || ' ' || d.apellido)::TEXT,
           p.estado::CHARACTER VARYING,
           p.fecha_fin,
           (CURRENT_DATE - p.fecha_fin)::INTEGER                       AS dias_atraso,
           COALESCE(NULLIF(p.costo_final, 0), p.presupuesto, 0)::NUMERIC,
           (COALESCE(NULLIF(p.costo_final, 0), p.presupuesto, 0)
            - COALESCE(SUM(pg.monto) FILTER (WHERE pg.estado = 'PAGADO'), 0))::NUMERIC
      FROM public.proyecto p
      JOIN public.propiedad  pr ON pr.id_propiedad = p.id_propiedad
      JOIN public.cliente    c  ON c.documento     = pr.cliente_documento
      JOIN public.disenadora d  ON d.documento     = p.disenadora_documento
      LEFT JOIN public.pago  pg ON pg.proyecto_codigo = p.codigo
     WHERE p.estado IN ('SOLICITADO', 'EN_VISITA', 'EN_EJECUCION')
       AND p.fecha_fin IS NOT NULL
       AND p.fecha_fin < CURRENT_DATE
     GROUP BY p.codigo, c.nombre, c.apellido, pr.direccion,
              d.nombre, d.apellido, p.estado, p.fecha_fin,
              p.costo_final, p.presupuesto
     ORDER BY (CURRENT_DATE - p.fecha_fin) DESC;
END;
$$;


-- -------------------------------------------------------------------------------------
--  B3. Cartera por cliente
--      PARA QUÉ: quién debe, cuánto y desde cuándo. Es el reporte que se usa para
--      priorizar la gestión de cobranza.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_reporte_cartera_clientes()
RETURNS TABLE(
    documento         CHARACTER VARYING,
    cliente           TEXT,
    tipo_cliente      CHARACTER VARYING,
    proyectos_activos BIGINT,
    total_contratado  NUMERIC,
    total_pagado      NUMERIC,
    saldo_pendiente   NUMERIC,
    pct_cobrado       NUMERIC
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    -- Primero se resuelve el valor y lo pagado de CADA proyecto (una fila por proyecto),
    -- y recién después se agrupa por cliente. Así se evita el doble conteo que produciría
    -- unir cliente, propiedad, proyecto y pago en una sola consulta plana.
    WITH proyecto_saldo AS (
        SELECT pr.cliente_documento,
               p.codigo,
               COALESCE(NULLIF(p.costo_final, 0), p.presupuesto, 0)      AS valor,
               COALESCE((SELECT SUM(pg.monto)
                           FROM public.pago pg
                          WHERE pg.proyecto_codigo = p.codigo
                            AND pg.estado = 'PAGADO'), 0)                AS pagado
          FROM public.proyecto  p
          JOIN public.propiedad pr ON pr.id_propiedad = p.id_propiedad
         WHERE p.estado <> 'CANCELADO'
    )
    SELECT c.documento::CHARACTER VARYING,
           (c.nombre || ' ' || c.apellido)::TEXT,
           c.tipo_cliente::CHARACTER VARYING,
           COUNT(psa.codigo)                                             AS proyectos_activos,
           COALESCE(SUM(psa.valor), 0)::NUMERIC                          AS total_contratado,
           COALESCE(SUM(psa.pagado), 0)::NUMERIC                         AS total_pagado,
           COALESCE(SUM(psa.valor - psa.pagado), 0)::NUMERIC             AS saldo_pendiente,
           COALESCE(ROUND(
               (SUM(psa.pagado) / NULLIF(SUM(psa.valor), 0)) * 100, 2
           ), 0)::NUMERIC                                                AS pct_cobrado
      FROM public.cliente c
      JOIN proyecto_saldo psa ON psa.cliente_documento = c.documento
     GROUP BY c.documento, c.nombre, c.apellido, c.tipo_cliente
     ORDER BY 7 DESC;
END;
$$;


-- -------------------------------------------------------------------------------------
--  B4. Compras por proveedor
--      PARA QUÉ: concentra cuánto se le compra a cada proveedor y cruza ese volumen con
--      su calificación interna. Sirve para negociar precios con los de mayor volumen y
--      para detectar dependencia de proveedores mal calificados.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_reporte_compras_proveedor()
RETURNS TABLE(
    nit                CHARACTER VARYING,
    proveedor          CHARACTER VARYING,
    categoria          CHARACTER VARYING,
    calificacion       SMALLINT,
    articulos_distintos BIGINT,
    unidades_compradas  BIGINT,
    monto_total        NUMERIC,
    proyectos_atendidos BIGINT
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT pv.nit::CHARACTER VARYING,
           pv.nombre::CHARACTER VARYING,
           pv.categoria::CHARACTER VARYING,
           pv.calificacion,
           COUNT(a.id_articulo)                                          AS articulos_distintos,
           COALESCE(SUM(a.cantidad), 0)::BIGINT                          AS unidades_compradas,
           COALESCE(SUM(a.cantidad * a.precio_unitario), 0)::NUMERIC     AS monto_total,
           COUNT(DISTINCT ps.proyecto_codigo)                            AS proyectos_atendidos
      FROM public.proveedor pv
      LEFT JOIN public.articulo a
             ON a.proveedor_nit = pv.nit
            AND a.estado_compra IN ('COMPRADO', 'ALQUILADO')
      LEFT JOIN public.proyecto_servicio ps
             ON ps.id_proyecto_servicio = a.id_proyecto_servicio
     GROUP BY pv.nit, pv.nombre, pv.categoria, pv.calificacion
     ORDER BY COALESCE(SUM(a.cantidad * a.precio_unitario), 0) DESC;
END;
$$;


-- -------------------------------------------------------------------------------------
--  B5. Carga de trabajo de las diseñadoras
--      PARA QUÉ: muestra cuántos proyectos activos tiene cada diseñadora en este
--      momento. Es la información con la que se asigna un proyecto nuevo sin saturar a
--      quien ya está al límite.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_reporte_carga_disenadoras()
RETURNS TABLE(
    documento         CHARACTER VARYING,
    disenadora        TEXT,
    especialidad      CHARACTER VARYING,
    proyectos_activos BIGINT,
    proyectos_totales BIGINT,
    valor_en_curso    NUMERIC,
    proximo_cierre    DATE
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT d.documento::CHARACTER VARYING,
           (d.nombre || ' ' || d.apellido)::TEXT,
           d.especialidad::CHARACTER VARYING,
           COUNT(*) FILTER (WHERE p.estado IN ('SOLICITADO','EN_VISITA','EN_EJECUCION')) AS proyectos_activos,
           COUNT(p.codigo)                                              AS proyectos_totales,
           COALESCE(SUM(COALESCE(NULLIF(p.costo_final,0), p.presupuesto, 0))
                    FILTER (WHERE p.estado IN ('SOLICITADO','EN_VISITA','EN_EJECUCION')), 0)::NUMERIC,
           MIN(p.fecha_fin) FILTER (WHERE p.estado = 'EN_EJECUCION')     AS proximo_cierre
      FROM public.disenadora d
      LEFT JOIN public.proyecto p ON p.disenadora_documento = d.documento
     GROUP BY d.documento, d.nombre, d.apellido, d.especialidad
     ORDER BY 4 DESC, 5 DESC;
END;
$$;


-- -------------------------------------------------------------------------------------
--  B6. Ingresos mensuales de un año
--      PARA QUÉ: serie temporal para el gráfico del dashboard. Muestra estacionalidad:
--      en qué meses se mueve el mercado inmobiliario y cuándo conviene reforzar equipo.
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_reporte_ingresos_mensuales(
    p_anio INTEGER DEFAULT EXTRACT(YEAR FROM CURRENT_DATE)::INTEGER
)
RETURNS TABLE(
    mes_numero     INTEGER,
    mes_nombre     TEXT,
    total_pagos    BIGINT,
    monto_recaudado NUMERIC,
    proyectos_cerrados BIGINT
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT m.mes::INTEGER                                               AS mes_numero,
           TRIM(TO_CHAR(TO_DATE(m.mes::TEXT, 'MM'), 'TMMonth'))::TEXT   AS mes_nombre,
           COUNT(pg.numero_factura)                                     AS total_pagos,
           COALESCE(SUM(pg.monto), 0)::NUMERIC                          AS monto_recaudado,
           (SELECT COUNT(*)
              FROM public.proyecto p
             WHERE p.estado = 'FINALIZADO'
               AND EXTRACT(YEAR  FROM p.fecha_fin) = p_anio
               AND EXTRACT(MONTH FROM p.fecha_fin) = m.mes)             AS proyectos_cerrados
      FROM generate_series(1, 12) AS m(mes)
      LEFT JOIN public.pago pg
             ON EXTRACT(MONTH FROM pg.fecha) = m.mes
            AND EXTRACT(YEAR  FROM pg.fecha) = p_anio
            AND pg.estado = 'PAGADO'
     GROUP BY m.mes
     ORDER BY m.mes;
END;
$$;


-- -------------------------------------------------------------------------------------
--  B7. Clasificación de la cartera de un cliente  (recorrido con ciclo explícito)
--      PARA QUÉ: entrega, para un cliente concreto, cuántos de sus proyectos están al
--      día, parcialmente pagados, sin pagos o vencidos. Es la vista que usa cobranza
--      antes de llamar al cliente.
--
--      NOTA TÉCNICA: se implementa con un ciclo FOR sobre un cursor implícito y
--      estructuras condicionales, aplicando el contenido de PL/pgSQL visto en la
--      asignatura (recorrido registro a registro, acumuladores y RETURN NEXT).
-- -------------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_clasificar_cartera_cliente(p_documento VARCHAR)
RETURNS TABLE(
    clasificacion CHARACTER VARYING,
    cantidad      INTEGER,
    monto         NUMERIC
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_proyecto    RECORD;
    v_al_dia      INTEGER := 0;   v_monto_al_dia   NUMERIC := 0;
    v_parcial     INTEGER := 0;   v_monto_parcial  NUMERIC := 0;
    v_sin_pagos   INTEGER := 0;   v_monto_sin      NUMERIC := 0;
    v_vencido     INTEGER := 0;   v_monto_vencido  NUMERIC := 0;
    v_valor       NUMERIC;
    v_pagado      NUMERIC;
BEGIN
    FOR v_proyecto IN
        SELECT p.codigo,
               p.fecha_fin,
               p.estado,
               COALESCE(NULLIF(p.costo_final, 0), p.presupuesto, 0) AS valor,
               COALESCE((SELECT SUM(pg.monto)
                           FROM public.pago pg
                          WHERE pg.proyecto_codigo = p.codigo
                            AND pg.estado = 'PAGADO'), 0)            AS pagado
          FROM public.proyecto p
          JOIN public.propiedad pr ON pr.id_propiedad = p.id_propiedad
         WHERE pr.cliente_documento = p_documento
           AND p.estado <> 'CANCELADO'
    LOOP
        v_valor  := COALESCE(v_proyecto.valor, 0);
        v_pagado := COALESCE(v_proyecto.pagado, 0);

        IF v_pagado >= v_valor AND v_valor > 0 THEN
            v_al_dia       := v_al_dia + 1;
            v_monto_al_dia := v_monto_al_dia + v_pagado;

        ELSIF v_proyecto.fecha_fin IS NOT NULL
              AND v_proyecto.fecha_fin < CURRENT_DATE THEN
            -- El plazo ya venció y el proyecto sigue sin saldarse
            v_vencido       := v_vencido + 1;
            v_monto_vencido := v_monto_vencido + (v_valor - v_pagado);

        ELSIF v_pagado = 0 THEN
            v_sin_pagos := v_sin_pagos + 1;
            v_monto_sin := v_monto_sin + v_valor;

        ELSE
            v_parcial       := v_parcial + 1;
            v_monto_parcial := v_monto_parcial + (v_valor - v_pagado);
        END IF;
    END LOOP;

    clasificacion := 'Al día';           cantidad := v_al_dia;     monto := v_monto_al_dia;   RETURN NEXT;
    clasificacion := 'Pago parcial';     cantidad := v_parcial;    monto := v_monto_parcial;  RETURN NEXT;
    clasificacion := 'Sin pagos';        cantidad := v_sin_pagos;  monto := v_monto_sin;      RETURN NEXT;
    clasificacion := 'Vencido';          cantidad := v_vencido;    monto := v_monto_vencido;  RETURN NEXT;

    RETURN;
END;
$$;



-- #####################################################################################
--  GRÁFICOS PRINCIPALES CONSUMIDOS POR DashboardDAO
-- #####################################################################################

CREATE OR REPLACE FUNCTION public.fn_dashboard_distribucion_clientes()
RETURNS TABLE(tipo_cliente text, cantidad bigint)
LANGUAGE sql
STABLE
AS $$
    SELECT c.tipo_cliente::text, COUNT(*)::bigint
    FROM public.cliente c
    GROUP BY c.tipo_cliente
    ORDER BY COUNT(*) DESC, c.tipo_cliente::text;
$$;

CREATE OR REPLACE FUNCTION public.fn_dashboard_actividad_proyectos(p_vista text DEFAULT 'SEMANAL')
RETURNS TABLE(etiqueta text, orden integer, cantidad bigint)
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF UPPER(TRIM(p_vista)) = 'SEMANAL' THEN
        RETURN QUERY
        WITH dias AS (
            SELECT fecha::date, EXTRACT(ISODOW FROM fecha)::integer AS numero_dia
            FROM generate_series(date_trunc('week', CURRENT_DATE)::date,
                                 date_trunc('week', CURRENT_DATE)::date + 6,
                                 interval '1 day') AS fecha
        )
        SELECT CASE d.numero_dia
                   WHEN 1 THEN 'Lun' WHEN 2 THEN 'Mar' WHEN 3 THEN 'Mié'
                   WHEN 4 THEN 'Jue' WHEN 5 THEN 'Vie' WHEN 6 THEN 'Sáb'
                   ELSE 'Dom'
               END,
               d.numero_dia,
               COUNT(p.codigo)::bigint
        FROM dias d
        LEFT JOIN public.proyecto p ON p.fecha_solicitud = d.fecha
        GROUP BY d.fecha, d.numero_dia
        ORDER BY d.fecha;
    ELSIF UPPER(TRIM(p_vista)) = 'MENSUAL' THEN
        RETURN QUERY
        WITH meses AS (
            SELECT fecha::date, ROW_NUMBER() OVER (ORDER BY fecha)::integer AS numero_mes
            FROM generate_series(date_trunc('month', CURRENT_DATE)::date - interval '5 months',
                                 date_trunc('month', CURRENT_DATE)::date,
                                 interval '1 month') AS fecha
        )
        SELECT to_char(m.fecha, 'TMMon'), m.numero_mes, COUNT(p.codigo)::bigint
        FROM meses m
        LEFT JOIN public.proyecto p ON date_trunc('month', p.fecha_solicitud) = m.fecha
        GROUP BY m.fecha, m.numero_mes
        ORDER BY m.fecha;
    ELSE
        RAISE EXCEPTION 'Vista no válida: %. Use SEMANAL o MENSUAL.', p_vista
            USING ERRCODE = '22023';
    END IF;
END;
$$;

COMMENT ON FUNCTION public.fn_dashboard_distribucion_clientes() IS
'Cantidad real de clientes agrupada por tipo para el gráfico circular.';
COMMENT ON FUNCTION public.fn_dashboard_actividad_proyectos(text) IS
'Solicitudes de proyectos de la semana actual o de los últimos seis meses.';

-- #####################################################################################
--  PRUEBAS DE VERIFICACIÓN
-- #####################################################################################
--  Indicadores
--     SELECT public.fn_kpi_ingresos_periodo();                  -- mes en curso
--     SELECT public.fn_kpi_ingresos_periodo('2026-01-01','2026-12-31');
--     SELECT public.fn_kpi_cartera_por_cobrar();
--     SELECT public.fn_kpi_proyectos_atrasados();
--     SELECT public.fn_kpi_ticket_promedio();
--     SELECT public.fn_kpi_dias_promedio_ejecucion();
--     SELECT * FROM public.fn_dashboard_distribucion_clientes();
--     SELECT * FROM public.fn_dashboard_actividad_proyectos('SEMANAL');
--
--  Reportes
--     SELECT * FROM public.fn_reporte_servicios_mas_solicitados();
--     SELECT * FROM public.fn_reporte_proyectos_atrasados();
--     SELECT * FROM public.fn_reporte_cartera_clientes();
--     SELECT * FROM public.fn_reporte_compras_proveedor();
--     SELECT * FROM public.fn_reporte_carga_disenadoras();
--     SELECT * FROM public.fn_reporte_ingresos_mensuales(2026);
--     SELECT * FROM public.fn_clasificar_cartera_cliente('0923456781');
-- =====================================================================================
