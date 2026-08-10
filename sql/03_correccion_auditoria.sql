-- =====================================================================================
--  CORRECCION DE LA FUNCION DE AUDITORIA
--  Base de datos: HomeStaging (PostgreSQL)
--
--  PROBLEMA:
--  La funcion registrar_cambio() construye el campo 'objeto' concatenando
--  'Tabla' || TG_TABLE_NAME, sin espacio. El resultado que se guarda en la bitacora
--  es "Tablacliente", "Tablapago", etc.
--
--  El formato pedido en el enunciado del proyecto es "tabla cliente".
--
--  Esta correccion NO cambia la estructura de control_cambio ni los diez triggers que
--  la alimentan: solo corrige el texto que se escribe. Los triggers existentes siguen
--  apuntando a la misma funcion, asi que basta con reemplazar el cuerpo.
-- =====================================================================================

CREATE OR REPLACE FUNCTION public.registrar_cambio()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO public.control_cambio (usuario, fecha, accion, objeto)
    VALUES (
        current_user,
        NOW(),
        TG_OP,
        'tabla ' || TG_TABLE_NAME
    );
    RETURN NEW;
END;
$$;

ALTER FUNCTION public.registrar_cambio() OWNER TO postgres;


-- -------------------------------------------------------------------------------------
--  Normalizacion de los registros historicos ya escritos con el formato anterior.
--  Ejecutar solo si se desea homogeneizar la bitacora existente.
-- -------------------------------------------------------------------------------------
-- UPDATE public.control_cambio
--    SET objeto = 'tabla ' || lower(replace(objeto, 'Tabla', ''))
--  WHERE objeto LIKE 'Tabla%';


-- -------------------------------------------------------------------------------------
--  VERIFICACION
-- -------------------------------------------------------------------------------------
--   INSERT INTO public.servicio (nombre, categoria, precio_base, duracion_estimada_dias)
--   VALUES ('Servicio de prueba', 'Limpieza', 1, 1);
--
--   SELECT usuario, fecha, accion, objeto
--     FROM public.control_cambio
--    ORDER BY id_cambio DESC
--    LIMIT 1;
--   -- se espera:  postgres | <ahora> | INSERT | tabla servicio
--
--   DELETE FROM public.servicio WHERE nombre = 'Servicio de prueba';
-- =====================================================================================
