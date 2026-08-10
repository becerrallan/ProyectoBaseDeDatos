-- Tres reglas de negocio avanzadas definitivas del proyecto.
-- Las validaciones de formularios y formatos se realizan en Java.

BEGIN;

CREATE OR REPLACE FUNCTION public.fn_validar_fechas_proyecto()
RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.fecha_solicitud IS NULL THEN
        RAISE EXCEPTION 'La fecha de solicitud es obligatoria.' USING ERRCODE = '23514';
    END IF;
    IF (NEW.fecha_visita IS NOT NULL AND NEW.fecha_visita < NEW.fecha_solicitud) OR
       (NEW.fecha_inicio IS NOT NULL AND NEW.fecha_inicio < COALESCE(NEW.fecha_visita, NEW.fecha_solicitud)) OR
       (NEW.fecha_fin IS NOT NULL AND NEW.fecha_fin < COALESCE(NEW.fecha_inicio, NEW.fecha_visita, NEW.fecha_solicitud)) THEN
        RAISE EXCEPTION 'Las fechas deben cumplir: solicitud <= visita <= inicio <= fin.' USING ERRCODE = '23514';
    END IF;
    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_validar_pago_proyecto()
RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE v_total_proyecto numeric; v_pagado numeric;
BEGIN
    IF NEW.fecha IS NULL OR NEW.fecha > CURRENT_DATE THEN
        RAISE EXCEPTION 'La fecha del pago es obligatoria y no puede estar en el futuro.' USING ERRCODE = '23514';
    END IF;
    IF NEW.monto IS NULL OR NEW.monto <= 0 THEN
        RAISE EXCEPTION 'El monto del pago debe ser mayor que cero.' USING ERRCODE = '23514';
    END IF;
    SELECT GREATEST(COALESCE(presupuesto, 0), COALESCE(costo_final, 0))
      INTO v_total_proyecto
      FROM public.proyecto
     WHERE codigo = NEW.proyecto_codigo;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'El proyecto % no existe.', NEW.proyecto_codigo USING ERRCODE = '23503';
    END IF;
    SELECT COALESCE(SUM(monto), 0) INTO v_pagado FROM public.pago
     WHERE proyecto_codigo = NEW.proyecto_codigo AND numero_factura <> NEW.numero_factura;
    IF v_total_proyecto IS NOT NULL AND v_pagado + NEW.monto > v_total_proyecto THEN
        RAISE EXCEPTION 'Los pagos acumulados no pueden superar el valor final del proyecto.' USING ERRCODE = '23514';
    END IF;
    RETURN NEW;
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_recalcular_costo_proyecto()
RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE v_codigo_nuevo text; v_codigo_anterior text;
BEGIN
    IF TG_OP <> 'DELETE' THEN v_codigo_nuevo := NEW.proyecto_codigo; END IF;
    IF TG_OP <> 'INSERT' THEN v_codigo_anterior := OLD.proyecto_codigo; END IF;

    IF v_codigo_nuevo IS NOT NULL THEN
        UPDATE public.proyecto p
           SET costo_final = GREATEST(COALESCE(p.costo_final, 0),
                                      COALESCE((SELECT SUM(ps.costo) FROM public.proyecto_servicio ps
                                                WHERE ps.proyecto_codigo = v_codigo_nuevo), 0))
         WHERE p.codigo = v_codigo_nuevo;
    END IF;
    IF v_codigo_anterior IS NOT NULL AND v_codigo_anterior IS DISTINCT FROM v_codigo_nuevo THEN
        UPDATE public.proyecto p
           SET costo_final = GREATEST(COALESCE(p.costo_final, 0),
                                      COALESCE((SELECT SUM(ps.costo) FROM public.proyecto_servicio ps
                                                WHERE ps.proyecto_codigo = v_codigo_anterior), 0))
         WHERE p.codigo = v_codigo_anterior;
    END IF;
    IF TG_OP = 'DELETE' THEN RETURN OLD; END IF;
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_validar_fechas_proyecto ON public.proyecto;
CREATE TRIGGER trg_validar_fechas_proyecto
BEFORE INSERT OR UPDATE OF fecha_solicitud, fecha_visita, fecha_inicio, fecha_fin ON public.proyecto
FOR EACH ROW EXECUTE FUNCTION public.fn_validar_fechas_proyecto();

DROP TRIGGER IF EXISTS trg_recalcular_costo_proyecto ON public.proyecto_servicio;
CREATE TRIGGER trg_recalcular_costo_proyecto
AFTER INSERT OR UPDATE OR DELETE ON public.proyecto_servicio
FOR EACH ROW EXECUTE FUNCTION public.fn_recalcular_costo_proyecto();

DROP TRIGGER IF EXISTS trg_validar_pago_proyecto ON public.pago;
CREATE TRIGGER trg_validar_pago_proyecto
BEFORE INSERT OR UPDATE OF proyecto_codigo, monto, fecha ON public.pago
FOR EACH ROW EXECUTE FUNCTION public.fn_validar_pago_proyecto();

COMMIT;
