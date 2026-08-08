-- =====================================================================
-- SCRIPT DE CREACIÓN DE TIPOS ENUM EN POSTGRESQL PARA HOMESTAGING
-- =====================================================================

-- 1. Tipo Documento
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'tipo_documento_enum') THEN
        CREATE TYPE public.tipo_documento_enum AS ENUM ('CÉDULA', 'CEDULA', 'RUC', 'PASAPORTE');
    END IF;
END $$;

-- 2. Tipo Propiedad
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'tipo_propiedad_enum') THEN
        CREATE TYPE public.tipo_propiedad_enum AS ENUM ('CASA', 'Casa', 'Apartamento', 'DEPARTAMENTO', 'Loft', 'Penthouse', 'Local Comercial', 'Oficina', 'Finca', 'QUINTA');
    END IF;
END $$;

-- 3. Estado Propiedad
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'estado_propiedad_enum') THEN
        CREATE TYPE public.estado_propiedad_enum AS ENUM ('DISPONIBLE', 'Disponible', 'Ocupada', 'En Remodelación', 'Vendida');
    END IF;
END $$;

-- 4. Objetivo Propiedad
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'objetivo_propiedad_enum') THEN
        CREATE TYPE public.objetivo_propiedad_enum AS ENUM ('Venta', 'Vender', 'Arriendo', 'Alquilar', 'Airbnb', 'Vitrinismo');
    END IF;
END $$;

-- 5. Estado Proyecto
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'estado_proyecto_enum') THEN
        CREATE TYPE public.estado_proyecto_enum AS ENUM ('SOLICITADO', 'EN_VISITA', 'PLANIFICACION', 'EN_PROCESO', 'EN_EJECUCION', 'FINALIZADO', 'CANCELADO');
    END IF;
END $$;

-- 6. Prioridad Proyecto
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'prioridad_proyecto_enum') THEN
        CREATE TYPE public.prioridad_proyecto_enum AS ENUM ('BAJA', 'MEDIA', 'ALTA', 'URGENTE');
    END IF;
END $$;

-- 7. Categoría Servicio
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'categoria_servicio_enum') THEN
        CREATE TYPE public.categoria_servicio_enum AS ENUM ('Diseño Interior', 'Fotografía', 'Limpieza', 'Pintura', 'Transporte', 'Jardinería', 'Plomería', 'Electricidad', 'Amoblamiento Ligero', 'Amoblamiento Total');
    END IF;
END $$;

-- 8. Categoría Proveedor
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'categoria_proveedor_enum') THEN
        CREATE TYPE public.categoria_proveedor_enum AS ENUM ('Muebles', 'Mobiliario', 'Accesorios', 'Decoración', 'Iluminación', 'Textiles', 'Electrodomésticos', 'Ferretería', 'Otros');
    END IF;
END $$;

-- 9. Categoría Artículo
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'categoria_articulo_enum') THEN
        CREATE TYPE public.categoria_articulo_enum AS ENUM ('Mueble', 'Mobiliario', 'Cuadro', 'Alfombra', 'Iluminación', 'Accesorio', 'Textil', 'Textiles', 'Electrodoméstico');
    END IF;
END $$;

-- 10. Ambiente Artículo
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'ambiente_articulo_enum') THEN
        CREATE TYPE public.ambiente_articulo_enum AS ENUM ('Sala', 'Comedor', 'Cocina', 'Alcoba Principal', 'Alcoba Secundaria', 'Baño', 'Terraza', 'Estudio', 'Jardín');
    END IF;
END $$;

-- 11. Estado Compra Artículo
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'estado_compra_articulo_enum') THEN
        CREATE TYPE public.estado_compra_articulo_enum AS ENUM ('PENDIENTE', 'COMPRADO', 'ALQUILADO', 'DEVUELTO');
    END IF;
END $$;

-- 12. Método Pago
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'metodo_pago_enum') THEN
        CREATE TYPE public.metodo_pago_enum AS ENUM ('Efectivo', 'TRANSFERENCIA', 'Transferencia', 'TARJETA_CREDITO', 'Tarjeta Crédito', 'Tarjeta Débito', 'Cheque');
    END IF;
END $$;

-- 13. Tipo Pago
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'tipo_pago_enum') THEN
        CREATE TYPE public.tipo_pago_enum AS ENUM ('Abono', 'Pago Total', 'ANTICIPO', 'Anticipo', 'SALDO_FINAL', 'Saldo Final');
    END IF;
END $$;

-- 14. Estado Pago
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'estado_pago_enum') THEN
        CREATE TYPE public.estado_pago_enum AS ENUM ('PENDIENTE', 'PAGADO', 'ANULADO');
    END IF;
END $$;

-- 15. Estado Proyecto Servicio
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'estado_proyecto_servicio_enum') THEN
        CREATE TYPE public.estado_proyecto_servicio_enum AS ENUM ('PENDIENTE', 'EN_PROGRESO', 'COMPLETADO', 'CANCELADO');
    END IF;
END $$;

-- 16. Especialidad Diseñadora
DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'especialidad_disenadora_enum') THEN
        CREATE TYPE public.especialidad_disenadora_enum AS ENUM ('Minimalista', 'Estilo Minimalista', 'Clásico', 'Estilo Clásico', 'Moderno', 'Escandinavo', 'Industrial', 'Bohemio', 'Contemporáneo', 'Rústico');
    END IF;
END $$;
