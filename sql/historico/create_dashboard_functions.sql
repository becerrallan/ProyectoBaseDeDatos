-- =====================================================================
-- SCRIPT DE CREACIÓN DE FUNCIONES PARA EL DASHBOARD EN POSTGRESQL
-- Base de Datos: HomeStaging
-- =====================================================================

-- 1. Función para contar total de clientes
CREATE OR REPLACE FUNCTION public.contar_clientes()
RETURNS integer
LANGUAGE plpgsql AS $$
DECLARE 
    total_clientes integer;
BEGIN
    SELECT COUNT(documento) INTO total_clientes 
    FROM cliente;
    RETURN total_clientes;
END;
$$;

-- 2. Función para contar total de propiedades
CREATE OR REPLACE FUNCTION public.contar_propiedades()
RETURNS integer
LANGUAGE plpgsql AS $$
DECLARE 
    total_propiedades integer;
BEGIN
    SELECT COUNT(id_propiedad) INTO total_propiedades 
    FROM propiedad;
    RETURN total_propiedades;
END;
$$;

-- 3. Función para contar proyectos en progreso
CREATE OR REPLACE FUNCTION public.contar_proyectos_en_progreso()
RETURNS integer
LANGUAGE plpgsql AS $$
DECLARE 
    total_proyectos integer;
BEGIN
    SELECT COUNT(codigo) INTO total_proyectos 
    FROM proyecto
    WHERE UPPER(estado::text) IN ('EN_PROCESO', 'EN_EJECUCION', 'EN_VISITA', 'PLANIFICACION', 'SOLICITADO');
    RETURN total_proyectos;
END;
$$;
