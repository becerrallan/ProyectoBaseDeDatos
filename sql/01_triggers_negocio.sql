-- =====================================================================================
--  PROYECTO HOME STAGING — TRIGGERS DE REGLA DE NEGOCIO
--  Base de datos: HomeStaging (PostgreSQL)
--
--  Estos triggers COMPLEMENTAN los 10 triggers de auditoría ya existentes
--  (trg_cliente, trg_propiedad, ... → registrar_cambio()), que se mantienen intactos.
--
--  Cada trigger implementa una regla de negocio identificada en el documento
--  01_Descripcion_y_Modelo_de_Negocio.md (reglas R8 a R14).
--
--  ORDEN DE EJECUCIÓN: ejecutar este script completo sobre la base ya creada.
--  IMPORTANTE: leer la sección "SANEAMIENTO PREVIO" al final antes de ejecutar.
-- =====================================================================================


-- =====================================================================================
--  R9 · TRIGGER 1 — Recalcular automáticamente el costo final del proyecto
-- =====================================================================================
--  PROBLEMA DE NEGOCIO:
--  Hoy 'proyecto.costo_final' se escribe a mano. Es un dato derivado: el costo real de un
--  proyecto es la suma de lo que costaron sus servicios más los artículos comprados o
--  alquilados. Al teclearse manualmente queda desactualizado o en cero, y eso corrompe
--  todos los indicadores financieros (margen, cartera, desviación presupuestaria).
--
--  SOLUCIÓN:
--  Cada vez que cambia una línea de servicio o un artículo, el motor recalcula el total.
-- =====================================================================================

-- Función auxiliar: concentra el cálculo en un solo lugar.
CREATE OR REPLACE FUNCTION public.fn_calcular_costo_proyecto(p_codigo VARCHAR)
RETURNS NUMERIC
LANGUAGE plpgsql
AS $$
DECLARE
    v_servicios NUMERIC := 0;
    v_articulos NUMERIC := 0;
BEGIN
    -- Suma de los servicios ejecutados (se excluyen los cancelados)
    SELECT COALESCE(SUM(ps.costo), 0)
      INTO v_servicios
      FROM public.proyecto_servicio ps
     WHERE ps.proyecto_codigo = p_codigo
       AND ps.estado IS DISTINCT FROM 'CANCELADO';

    -- Suma de los artículos efectivamente adquiridos o alquilados
    SELECT COALESCE(SUM(a.cantidad * a.precio_unitario), 0)
      INTO v_articulos
      FROM public.articulo a
      JOIN public.proyecto_servicio ps
        ON ps.id_proyecto_servicio = a.id_proyecto_servicio
     WHERE ps.proyecto_codigo = p_codigo
       AND a.estado_compra IN ('COMPRADO', 'ALQUILADO');

    RETURN v_servicios + v_articulos;
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_recalcular_costo_desde_servicio()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_codigo VARCHAR(20);
BEGIN
    IF TG_OP = 'DELETE' THEN
        v_codigo := OLD.proyecto_codigo;
    ELSE
        v_codigo := NEW.proyecto_codigo;
    END IF;

    UPDATE public.proyecto
       SET costo_final = public.fn_calcular_costo_proyecto(v_codigo)
     WHERE codigo = v_codigo;

    -- Si en un UPDATE la línea cambió de proyecto, hay que recalcular también el anterior
    IF TG_OP = 'UPDATE' AND OLD.proyecto_codigo IS DISTINCT FROM NEW.proyecto_codigo THEN
        UPDATE public.proyecto
           SET costo_final = public.fn_calcular_costo_proyecto(OLD.proyecto_codigo)
         WHERE codigo = OLD.proyecto_codigo;
    END IF;

    RETURN NULL;   -- trigger AFTER: el valor de retorno se ignora
END;
$$;


CREATE OR REPLACE FUNCTION public.fn_recalcular_costo_desde_articulo()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_id_ps  INTEGER;
    v_codigo VARCHAR(20);
BEGIN
    IF TG_OP = 'DELETE' THEN
        v_id_ps := OLD.id_proyecto_servicio;
    ELSE
        v_id_ps := NEW.id_proyecto_servicio;
    END IF;

    SELECT ps.proyecto_codigo
      INTO v_codigo
      FROM public.proyecto_servicio ps
     WHERE ps.id_proyecto_servicio = v_id_ps;

    IF v_codigo IS NOT NULL THEN
        UPDATE public.proyecto
           SET costo_final = public.fn_calcular_costo_proyecto(v_codigo)
         WHERE codigo = v_codigo;
    END IF;

    RETURN NULL;
END;
$$;


DROP TRIGGER IF EXISTS trg_recalcular_costo_servicio ON public.proyecto_servicio;
CREATE TRIGGER trg_recalcular_costo_servicio
    AFTER INSERT OR UPDATE OR DELETE ON public.proyecto_servicio
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_recalcular_costo_desde_servicio();

DROP TRIGGER IF EXISTS trg_recalcular_costo_articulo ON public.articulo;
CREATE TRIGGER trg_recalcular_costo_articulo
    AFTER INSERT OR UPDATE OR DELETE ON public.articulo
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_recalcular_costo_desde_articulo();



-- =====================================================================================
--  R8 · TRIGGER 2 — Impedir que un proyecto se cobre de más
-- =====================================================================================
--  PROBLEMA DE NEGOCIO:
--  Un proyecto se paga en varios abonos (anticipo + parciales + saldo). Nada impide hoy
--  registrar abonos que superen el valor del proyecto: el cliente terminaría facturado
--  por encima de lo contratado y la contabilidad quedaría descuadrada.
--
--  SOLUCIÓN:
--  Antes de aceptar un pago se suma lo ya abonado (sin contar los anulados) y se compara
--  contra el valor del proyecto. También se bloquean pagos sobre proyectos cancelados.
-- =====================================================================================

CREATE OR REPLACE FUNCTION public.fn_validar_pago_proyecto()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_tope   NUMERIC;
    v_pagado NUMERIC := 0;
    v_estado public.estado_proyecto_enum;
BEGIN
    IF NEW.monto IS NULL OR NEW.monto <= 0 THEN
        RAISE EXCEPTION 'El monto del pago debe ser mayor a cero (recibido: %).', NEW.monto;
    END IF;

    -- Valor de referencia del proyecto: el costo real si ya existe, si no el presupuesto
    SELECT p.estado,
           COALESCE(NULLIF(p.costo_final, 0), p.presupuesto, 0)
      INTO v_estado, v_tope
      FROM public.proyecto p
     WHERE p.codigo = NEW.proyecto_codigo;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'El proyecto % no existe.', NEW.proyecto_codigo;
    END IF;

    IF v_estado = 'CANCELADO' THEN
        RAISE EXCEPTION 'No se pueden registrar pagos sobre el proyecto %: está CANCELADO.',
                        NEW.proyecto_codigo;
    END IF;

    -- Total ya abonado. En UPDATE se excluye la propia factura para no contarla dos veces.
    IF TG_OP = 'UPDATE' THEN
        SELECT COALESCE(SUM(pg.monto), 0) INTO v_pagado
          FROM public.pago pg
         WHERE pg.proyecto_codigo = NEW.proyecto_codigo
           AND pg.estado IS DISTINCT FROM 'ANULADO'
           AND pg.numero_factura <> OLD.numero_factura;
    ELSE
        SELECT COALESCE(SUM(pg.monto), 0) INTO v_pagado
          FROM public.pago pg
         WHERE pg.proyecto_codigo = NEW.proyecto_codigo
           AND pg.estado IS DISTINCT FROM 'ANULADO';
    END IF;

    IF v_tope > 0 AND (v_pagado + NEW.monto) > v_tope THEN
        RAISE EXCEPTION
            'El pago excede el valor del proyecto %. Valor: % | Ya abonado: % | Nuevo pago: % | Excedente: %.',
            NEW.proyecto_codigo, v_tope, v_pagado, NEW.monto, (v_pagado + NEW.monto - v_tope);
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_validar_pago_proyecto ON public.pago;
CREATE TRIGGER trg_validar_pago_proyecto
    BEFORE INSERT OR UPDATE ON public.pago
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_validar_pago_proyecto();



-- =====================================================================================
--  R10 · TRIGGER 3 — Coherencia del cronograma del proyecto
-- =====================================================================================
--  PROBLEMA DE NEGOCIO:
--  Las cuatro fechas del proyecto tienen un orden lógico obligatorio. Sin control se
--  registran proyectos que terminan antes de empezar, o proyectos marcados EN_EJECUCION
--  sin fecha de inicio, lo que hace imposible calcular duraciones y detectar atrasos.
--
--  SOLUCIÓN:
--  Validar el orden de las fechas y la coherencia entre el estado y las fechas exigidas.
-- =====================================================================================

CREATE OR REPLACE FUNCTION public.fn_validar_fechas_proyecto()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.fecha_solicitud IS NOT NULL AND NEW.fecha_visita IS NOT NULL
       AND NEW.fecha_visita < NEW.fecha_solicitud THEN
        RAISE EXCEPTION 'La fecha de visita (%) no puede ser anterior a la de solicitud (%).',
                        NEW.fecha_visita, NEW.fecha_solicitud;
    END IF;

    IF NEW.fecha_visita IS NOT NULL AND NEW.fecha_inicio IS NOT NULL
       AND NEW.fecha_inicio < NEW.fecha_visita THEN
        RAISE EXCEPTION 'La fecha de inicio (%) no puede ser anterior a la de visita (%).',
                        NEW.fecha_inicio, NEW.fecha_visita;
    END IF;

    IF NEW.fecha_inicio IS NOT NULL AND NEW.fecha_fin IS NOT NULL
       AND NEW.fecha_fin < NEW.fecha_inicio THEN
        RAISE EXCEPTION 'La fecha de fin (%) no puede ser anterior a la de inicio (%).',
                        NEW.fecha_fin, NEW.fecha_inicio;
    END IF;

    -- Coherencia entre el estado y las fechas que ese estado exige
    IF NEW.estado = 'EN_EJECUCION' AND NEW.fecha_inicio IS NULL THEN
        RAISE EXCEPTION 'Un proyecto en estado EN_EJECUCION requiere fecha de inicio.';
    END IF;

    IF NEW.estado = 'FINALIZADO' AND NEW.fecha_fin IS NULL THEN
        RAISE EXCEPTION 'Un proyecto en estado FINALIZADO requiere fecha de fin.';
    END IF;

    IF NEW.presupuesto IS NOT NULL AND NEW.presupuesto < 0 THEN
        RAISE EXCEPTION 'El presupuesto no puede ser negativo (recibido: %).', NEW.presupuesto;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_validar_fechas_proyecto ON public.proyecto;
CREATE TRIGGER trg_validar_fechas_proyecto
    BEFORE INSERT OR UPDATE ON public.proyecto
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_validar_fechas_proyecto();



-- =====================================================================================
--  R11 · TRIGGER 4 — El fotógrafo solo se asigna a servicios de fotografía
-- =====================================================================================
--  PROBLEMA DE NEGOCIO:
--  La columna 'proyecto_servicio.fotografo_documento' admite cualquier fotógrafo en
--  cualquier línea de servicio. Nada impide asignar un fotógrafo a un servicio de
--  plomería o de limpieza, lo que distorsiona el costeo y la agenda del profesional.
--
--  SOLUCIÓN:
--  Solo se acepta un fotógrafo si el servicio pertenece a la categoría 'Fotografía'.
-- =====================================================================================

CREATE OR REPLACE FUNCTION public.fn_validar_fotografo_servicio()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_categoria public.categoria_servicio_enum;
    v_nombre    VARCHAR(50);
BEGIN
    IF NEW.fotografo_documento IS NOT NULL THEN
        SELECT s.categoria, s.nombre
          INTO v_categoria, v_nombre
          FROM public.servicio s
         WHERE s.id_servicio = NEW.id_servicio;

        IF v_categoria IS DISTINCT FROM 'Fotografía' THEN
            RAISE EXCEPTION
                'No se puede asignar un fotógrafo al servicio "%" (categoría: %). Solo los servicios de categoría Fotografía admiten fotógrafo.',
                COALESCE(v_nombre, '?'), COALESCE(v_categoria::TEXT, 'sin categoría');
        END IF;
    END IF;

    IF NEW.costo IS NOT NULL AND NEW.costo < 0 THEN
        RAISE EXCEPTION 'El costo del servicio no puede ser negativo (recibido: %).', NEW.costo;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_validar_fotografo_servicio ON public.proyecto_servicio;
CREATE TRIGGER trg_validar_fotografo_servicio
    BEFORE INSERT OR UPDATE ON public.proyecto_servicio
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_validar_fotografo_servicio();



-- =====================================================================================
--  R12 · TRIGGER 5 — Sincronizar el estado de la propiedad con el del proyecto
-- =====================================================================================
--  PROBLEMA DE NEGOCIO:
--  El estado de la propiedad se actualiza a mano y queda desfasado. En la práctica, una
--  propiedad con un proyecto en ejecución ESTÁ intervenida, y no debería ofrecerse como
--  disponible. Es información que el negocio ya tiene y que se estaba perdiendo.
--
--  SOLUCIÓN:
--  El estado de la propiedad se deriva del estado del proyecto que la interviene.
--  Las propiedades ya vendidas no se tocan: ese estado es terminal.
-- =====================================================================================

CREATE OR REPLACE FUNCTION public.fn_sincronizar_estado_propiedad()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_nuevo public.estado_propiedad_enum;
BEGIN
    v_nuevo := CASE NEW.estado
                   WHEN 'EN_EJECUCION' THEN 'En Remodelación'::public.estado_propiedad_enum
                   WHEN 'FINALIZADO'   THEN 'Disponible'::public.estado_propiedad_enum
                   WHEN 'CANCELADO'    THEN 'Disponible'::public.estado_propiedad_enum
                   ELSE NULL
               END;

    IF v_nuevo IS NOT NULL THEN
        UPDATE public.propiedad
           SET estado = v_nuevo
         WHERE id_propiedad = NEW.id_propiedad
           AND estado IS DISTINCT FROM 'Vendida'     -- estado terminal, no se revierte
           AND estado IS DISTINCT FROM v_nuevo;      -- evita escrituras y auditoría inútiles
    END IF;

    RETURN NULL;
END;
$$;

DROP TRIGGER IF EXISTS trg_sincronizar_estado_propiedad ON public.proyecto;
CREATE TRIGGER trg_sincronizar_estado_propiedad
    AFTER INSERT OR UPDATE OF estado ON public.proyecto
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_sincronizar_estado_propiedad();



-- =====================================================================================
--  R13 · TRIGGER 6 — Trazabilidad de compras de artículos
-- =====================================================================================
--  PROBLEMA DE NEGOCIO:
--  Un artículo marcado como COMPRADO o ALQUILADO representa una salida real de dinero.
--  Sin proveedor asociado no hay respaldo, no hay a quién reclamar una garantía y no se
--  puede evaluar el desempeño de los proveedores.
--
--  SOLUCIÓN:
--  Exigir proveedor cuando el artículo pasa a un estado que implica una transacción,
--  y validar cantidad y precio.
-- =====================================================================================

CREATE OR REPLACE FUNCTION public.fn_validar_articulo()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.cantidad IS NULL OR NEW.cantidad <= 0 THEN
        RAISE EXCEPTION 'La cantidad del artículo "%" debe ser mayor a cero (recibido: %).',
                        NEW.nombre, NEW.cantidad;
    END IF;

    IF NEW.precio_unitario IS NOT NULL AND NEW.precio_unitario < 0 THEN
        RAISE EXCEPTION 'El precio unitario del artículo "%" no puede ser negativo (recibido: %).',
                        NEW.nombre, NEW.precio_unitario;
    END IF;

    IF NEW.estado_compra IN ('COMPRADO', 'ALQUILADO') THEN
        IF NEW.proveedor_nit IS NULL THEN
            RAISE EXCEPTION
                'El artículo "%" está en estado % y requiere un proveedor asignado para su trazabilidad.',
                NEW.nombre, NEW.estado_compra;
        END IF;

        IF NEW.precio_unitario IS NULL OR NEW.precio_unitario = 0 THEN
            RAISE EXCEPTION
                'El artículo "%" está en estado % y requiere un precio unitario válido.',
                NEW.nombre, NEW.estado_compra;
        END IF;
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_validar_articulo ON public.articulo;
CREATE TRIGGER trg_validar_articulo
    BEFORE INSERT OR UPDATE ON public.articulo
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_validar_articulo();



-- =====================================================================================
--  R14 · TRIGGER 7 — Un proyecto cerrado no se modifica (cierre contable)
-- =====================================================================================
--  PROBLEMA DE NEGOCIO:
--  Una vez que un proyecto se factura y se cierra, sus líneas de servicio y sus pagos
--  forman parte de un período contable. Modificarlos después cambia retroactivamente
--  cifras ya reportadas. Es la regla de negocio que más se olvida y la que más problemas
--  causa en una auditoría.
--
--  SOLUCIÓN:
--  Bloquear la modificación y el borrado de servicios y pagos de proyectos FINALIZADO o
--  CANCELADO. Para corregir, primero hay que reabrir el proyecto de forma explícita, lo
--  que queda registrado en control_cambio.
-- =====================================================================================

CREATE OR REPLACE FUNCTION public.fn_bloquear_proyecto_cerrado()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_codigo VARCHAR(20);
    v_estado public.estado_proyecto_enum;
BEGIN
    IF TG_OP = 'DELETE' THEN
        v_codigo := OLD.proyecto_codigo;
    ELSE
        v_codigo := NEW.proyecto_codigo;
    END IF;

    SELECT p.estado INTO v_estado
      FROM public.proyecto p
     WHERE p.codigo = v_codigo;

    IF v_estado IN ('FINALIZADO', 'CANCELADO') THEN
        RAISE EXCEPTION
            'El proyecto % está % y su información no puede modificarse. Para corregirlo, reabra primero el proyecto.',
            v_codigo, v_estado;
    END IF;

    IF TG_OP = 'DELETE' THEN
        RETURN OLD;
    END IF;
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_bloquear_servicio_cerrado ON public.proyecto_servicio;
CREATE TRIGGER trg_bloquear_servicio_cerrado
    BEFORE UPDATE OR DELETE ON public.proyecto_servicio
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_bloquear_proyecto_cerrado();

DROP TRIGGER IF EXISTS trg_bloquear_pago_cerrado ON public.pago;
CREATE TRIGGER trg_bloquear_pago_cerrado
    BEFORE UPDATE OR DELETE ON public.pago
    FOR EACH ROW
    EXECUTE FUNCTION public.fn_bloquear_proyecto_cerrado();



-- =====================================================================================
--  SANEAMIENTO PREVIO — EJECUTAR ANTES DE ACTIVAR LOS TRIGGERS
-- =====================================================================================
--  Los datos actualmente cargados violan algunas de las reglas anteriores. Estas
--  consultas identifican los registros afectados. Revisarlos y corregirlos ANTES de
--  activar los triggers evita errores al operar la aplicación.
-- =====================================================================================

-- (a) Proyectos EN_EJECUCION sin fecha de inicio  → violan el TRIGGER 3
--     SELECT codigo, estado, fecha_inicio, fecha_fin
--       FROM public.proyecto
--      WHERE estado = 'EN_EJECUCION' AND fecha_inicio IS NULL;

-- (b) Proyectos FINALIZADO sin fecha de fin       → violan el TRIGGER 3
--     SELECT codigo, estado, fecha_fin
--       FROM public.proyecto
--      WHERE estado = 'FINALIZADO' AND fecha_fin IS NULL;

-- (c) Artículos COMPRADO/ALQUILADO sin proveedor  → violan el TRIGGER 6
--     SELECT id_articulo, nombre, estado_compra, proveedor_nit
--       FROM public.articulo
--      WHERE estado_compra IN ('COMPRADO','ALQUILADO')
--        AND (proveedor_nit IS NULL OR precio_unitario IS NULL OR precio_unitario = 0);

-- (d) Fotógrafos asignados a servicios que no son de fotografía → violan el TRIGGER 4
--     SELECT ps.id_proyecto_servicio, s.nombre, s.categoria, ps.fotografo_documento
--       FROM public.proyecto_servicio ps
--       JOIN public.servicio s ON s.id_servicio = ps.id_servicio
--      WHERE ps.fotografo_documento IS NOT NULL
--        AND s.categoria IS DISTINCT FROM 'Fotografía';

-- (e) Pagos que ya exceden el valor de su proyecto → violan el TRIGGER 2
--     SELECT p.codigo,
--            COALESCE(NULLIF(p.costo_final,0), p.presupuesto, 0) AS valor_proyecto,
--            COALESCE(SUM(pg.monto), 0)                          AS total_abonado
--       FROM public.proyecto p
--       LEFT JOIN public.pago pg
--              ON pg.proyecto_codigo = p.codigo
--             AND pg.estado IS DISTINCT FROM 'ANULADO'
--      GROUP BY p.codigo, p.costo_final, p.presupuesto
--     HAVING COALESCE(SUM(pg.monto),0) > COALESCE(NULLIF(p.costo_final,0), p.presupuesto, 0)
--        AND COALESCE(NULLIF(p.costo_final,0), p.presupuesto, 0) > 0;


-- Una vez saneados los datos, recalcular de una sola vez el costo final de todos
-- los proyectos existentes, para que partan del valor correcto:
--
--     UPDATE public.proyecto
--        SET costo_final = public.fn_calcular_costo_proyecto(codigo);


-- =====================================================================================
--  RESUMEN DE OBJETOS CREADOS POR ESTE SCRIPT
-- =====================================================================================
--  Funciones:  fn_calcular_costo_proyecto, fn_recalcular_costo_desde_servicio,
--              fn_recalcular_costo_desde_articulo, fn_validar_pago_proyecto,
--              fn_validar_fechas_proyecto, fn_validar_fotografo_servicio,
--              fn_sincronizar_estado_propiedad, fn_validar_articulo,
--              fn_bloquear_proyecto_cerrado                            (9 funciones)
--
--  Triggers:   trg_recalcular_costo_servicio     → proyecto_servicio
--              trg_recalcular_costo_articulo     → articulo
--              trg_validar_pago_proyecto         → pago
--              trg_validar_fechas_proyecto       → proyecto
--              trg_validar_fotografo_servicio    → proyecto_servicio
--              trg_sincronizar_estado_propiedad  → proyecto
--              trg_validar_articulo              → articulo
--              trg_bloquear_servicio_cerrado     → proyecto_servicio
--              trg_bloquear_pago_cerrado         → pago                (9 triggers)
--
--  Total en la base tras ejecutar: 10 triggers de auditoría + 9 de negocio = 19
-- =====================================================================================
