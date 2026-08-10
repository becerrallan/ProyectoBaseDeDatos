-- =====================================================================
-- SCRIPT DE MIGRACIÓN 100% SEGURO Y IDEMPOTENTE A TIPOS ENUM EN POSTGRESQL
-- Base de Datos: HomeStaging
-- =====================================================================

-- 1. Tabla cliente: Convertir tipo_documento (con casteo seguro ::text)
ALTER TABLE public.cliente 
    ALTER COLUMN tipo_documento TYPE public.tipo_documento_enum 
    USING (
        CASE 
            WHEN UPPER(tipo_documento::text) IN ('CEDULA', 'CÉDULA') THEN 'CÉDULA'::public.tipo_documento_enum
            WHEN UPPER(tipo_documento::text) = 'RUC' THEN 'RUC'::public.tipo_documento_enum
            WHEN UPPER(tipo_documento::text) = 'PASAPORTE' THEN 'PASAPORTE'::public.tipo_documento_enum
            ELSE 'CÉDULA'::public.tipo_documento_enum
        END
    );

-- 2. Tabla propiedad: Convertir tipo, estado y objetivo (con casteo seguro ::text)
ALTER TABLE public.propiedad 
    ALTER COLUMN tipo TYPE public.tipo_propiedad_enum 
    USING (
        CASE 
            WHEN (tipo::text) ILIKE 'Casa%' THEN 'Casa'::public.tipo_propiedad_enum
            WHEN (tipo::text) ILIKE 'Apartamento%' OR (tipo::text) ILIKE 'Departamento%' THEN 'Apartamento'::public.tipo_propiedad_enum
            WHEN (tipo::text) ILIKE 'Loft%' THEN 'Loft'::public.tipo_propiedad_enum
            WHEN (tipo::text) ILIKE 'Penthouse%' THEN 'Penthouse'::public.tipo_propiedad_enum
            WHEN (tipo::text) ILIKE 'Local%' THEN 'Local Comercial'::public.tipo_propiedad_enum
            WHEN (tipo::text) ILIKE 'Oficina%' THEN 'Oficina'::public.tipo_propiedad_enum
            WHEN (tipo::text) ILIKE 'Finca%' OR (tipo::text) ILIKE 'Quinta%' THEN 'Finca'::public.tipo_propiedad_enum
            ELSE 'Casa'::public.tipo_propiedad_enum
        END
    ),
    ALTER COLUMN estado TYPE public.estado_propiedad_enum 
    USING (
        CASE 
            WHEN (estado::text) ILIKE 'Disponible%' THEN 'Disponible'::public.estado_propiedad_enum
            WHEN (estado::text) ILIKE 'Ocupad%' THEN 'Ocupada'::public.estado_propiedad_enum
            WHEN (estado::text) ILIKE 'En Remodelaci%' THEN 'En Remodelación'::public.estado_propiedad_enum
            WHEN (estado::text) ILIKE 'Vendid%' THEN 'Vendida'::public.estado_propiedad_enum
            ELSE 'Disponible'::public.estado_propiedad_enum
        END
    ),
    ALTER COLUMN objetivo TYPE public.objetivo_propiedad_enum 
    USING (
        CASE 
            WHEN (objetivo::text) ILIKE 'Vent%' THEN 'Venta'::public.objetivo_propiedad_enum
            WHEN (objetivo::text) ILIKE 'Arriend%' OR (objetivo::text) ILIKE 'Alquil%' THEN 'Arriendo'::public.objetivo_propiedad_enum
            WHEN (objetivo::text) ILIKE 'Airbnb%' THEN 'Airbnb'::public.objetivo_propiedad_enum
            WHEN (objetivo::text) ILIKE 'Vitrinism%' THEN 'Vitrinismo'::public.objetivo_propiedad_enum
            ELSE 'Venta'::public.objetivo_propiedad_enum
        END
    );

-- 3. Tabla proyecto: Convertir estado y prioridad (con casteo seguro ::text)
ALTER TABLE public.proyecto 
    ALTER COLUMN estado TYPE public.estado_proyecto_enum 
    USING (
        CASE 
            WHEN UPPER(estado::text) = 'SOLICITADO' THEN 'SOLICITADO'::public.estado_proyecto_enum
            WHEN UPPER(estado::text) IN ('EN_VISITA', 'EN VISITA', 'VISITA') THEN 'EN_VISITA'::public.estado_proyecto_enum
            WHEN UPPER(estado::text) IN ('EN_EJECUCION', 'EN EJECUCIÓN', 'EN EJECUCION', 'EN_PROCESO', 'PLANIFICACION') THEN 'EN_EJECUCION'::public.estado_proyecto_enum
            WHEN UPPER(estado::text) IN ('FINALIZADO', 'COMPLETADO') THEN 'FINALIZADO'::public.estado_proyecto_enum
            WHEN UPPER(estado::text) = 'CANCELADO' THEN 'CANCELADO'::public.estado_proyecto_enum
            ELSE 'SOLICITADO'::public.estado_proyecto_enum
        END
    ),
    ALTER COLUMN prioridad TYPE public.prioridad_proyecto_enum 
    USING (
        CASE 
            WHEN UPPER(prioridad::text) = 'BAJA' THEN 'BAJA'::public.prioridad_proyecto_enum
            WHEN UPPER(prioridad::text) = 'MEDIA' THEN 'MEDIA'::public.prioridad_proyecto_enum
            WHEN UPPER(prioridad::text) = 'ALTA' THEN 'ALTA'::public.prioridad_proyecto_enum
            WHEN UPPER(prioridad::text) = 'URGENTE' THEN 'URGENTE'::public.prioridad_proyecto_enum
            ELSE 'MEDIA'::public.prioridad_proyecto_enum
        END
    );

-- 4. Tabla servicio: Convertir categoria (con casteo seguro ::text)
ALTER TABLE public.servicio 
    ALTER COLUMN categoria TYPE public.categoria_servicio_enum 
    USING (
        CASE 
            WHEN (categoria::text) ILIKE '%Interior%' THEN 'Diseño Interior'::public.categoria_servicio_enum
            WHEN (categoria::text) ILIKE '%Foto%' THEN 'Fotografía'::public.categoria_servicio_enum
            WHEN (categoria::text) ILIKE '%Limp%' THEN 'Limpieza'::public.categoria_servicio_enum
            WHEN (categoria::text) ILIKE '%Pint%' THEN 'Pintura'::public.categoria_servicio_enum
            WHEN (categoria::text) ILIKE '%Transp%' THEN 'Transporte'::public.categoria_servicio_enum
            WHEN (categoria::text) ILIKE '%Jardin%' THEN 'Jardinería'::public.categoria_servicio_enum
            WHEN (categoria::text) ILIKE '%Plom%' THEN 'Plomería'::public.categoria_servicio_enum
            WHEN (categoria::text) ILIKE '%Electr%' THEN 'Electricidad'::public.categoria_servicio_enum
            ELSE 'Diseño Interior'::public.categoria_servicio_enum
        END
    );

-- 5. Tabla proveedor: Convertir categoria (con casteo seguro ::text)
ALTER TABLE public.proveedor 
    ALTER COLUMN categoria TYPE public.categoria_proveedor_enum 
    USING (
        CASE 
            WHEN (categoria::text) ILIKE '%Muebl%' OR (categoria::text) ILIKE '%Mobiliario%' THEN 'Muebles'::public.categoria_proveedor_enum
            WHEN (categoria::text) ILIKE '%Decorac%' OR (categoria::text) ILIKE '%Accesorios%' THEN 'Decoración'::public.categoria_proveedor_enum
            WHEN (categoria::text) ILIKE '%Iluminac%' THEN 'Iluminación'::public.categoria_proveedor_enum
            WHEN (categoria::text) ILIKE '%Textil%' THEN 'Textiles'::public.categoria_proveedor_enum
            WHEN (categoria::text) ILIKE '%Electro%' THEN 'Electrodomésticos'::public.categoria_proveedor_enum
            WHEN (categoria::text) ILIKE '%Ferreter%' THEN 'Ferretería'::public.categoria_proveedor_enum
            ELSE 'Otros'::public.categoria_proveedor_enum
        END
    );

-- 6. Tabla articulo: Convertir categoria, ambiente y estado_compra (con casteo seguro ::text)
ALTER TABLE public.articulo 
    ALTER COLUMN categoria TYPE public.categoria_articulo_enum 
    USING (
        CASE 
            WHEN (categoria::text) ILIKE '%Muebl%' OR (categoria::text) ILIKE '%Mobiliario%' THEN 'Mueble'::public.categoria_articulo_enum
            WHEN (categoria::text) ILIKE '%Cuadro%' THEN 'Cuadro'::public.categoria_articulo_enum
            WHEN (categoria::text) ILIKE '%Alfombra%' THEN 'Alfombra'::public.categoria_articulo_enum
            WHEN (categoria::text) ILIKE '%Iluminac%' THEN 'Iluminación'::public.categoria_articulo_enum
            WHEN (categoria::text) ILIKE '%Accesorio%' THEN 'Accesorio'::public.categoria_articulo_enum
            WHEN (categoria::text) ILIKE '%Textil%' THEN 'Textil'::public.categoria_articulo_enum
            WHEN (categoria::text) ILIKE '%Electro%' THEN 'Electrodoméstico'::public.categoria_articulo_enum
            ELSE 'Mueble'::public.categoria_articulo_enum
        END
    ),
    ALTER COLUMN ambiente TYPE public.ambiente_articulo_enum 
    USING (
        CASE 
            WHEN (ambiente::text) ILIKE '%Sala%' THEN 'Sala'::public.ambiente_articulo_enum
            WHEN (ambiente::text) ILIKE '%Comedor%' THEN 'Comedor'::public.ambiente_articulo_enum
            WHEN (ambiente::text) ILIKE '%Cocina%' THEN 'Cocina'::public.ambiente_articulo_enum
            WHEN (ambiente::text) ILIKE '%Principal%' THEN 'Alcoba Principal'::public.ambiente_articulo_enum
            WHEN (ambiente::text) ILIKE '%Secundaria%' THEN 'Alcoba Secundaria'::public.ambiente_articulo_enum
            WHEN (ambiente::text) ILIKE '%Baño%' OR (ambiente::text) ILIKE '%Bano%' THEN 'Baño'::public.ambiente_articulo_enum
            WHEN (ambiente::text) ILIKE '%Terraza%' THEN 'Terraza'::public.ambiente_articulo_enum
            WHEN (ambiente::text) ILIKE '%Estudio%' THEN 'Estudio'::public.ambiente_articulo_enum
            WHEN (ambiente::text) ILIKE '%Jard%' THEN 'Jardín'::public.ambiente_articulo_enum
            ELSE 'Sala'::public.ambiente_articulo_enum
        END
    ),
    ALTER COLUMN estado_compra TYPE public.estado_compra_articulo_enum 
    USING (
        CASE 
            WHEN UPPER(estado_compra::text) = 'PENDIENTE' THEN 'PENDIENTE'::public.estado_compra_articulo_enum
            WHEN UPPER(estado_compra::text) = 'COMPRADO' THEN 'COMPRADO'::public.estado_compra_articulo_enum
            WHEN UPPER(estado_compra::text) = 'ALQUILADO' THEN 'ALQUILADO'::public.estado_compra_articulo_enum
            WHEN UPPER(estado_compra::text) = 'DEVUELTO' THEN 'DEVUELTO'::public.estado_compra_articulo_enum
            ELSE 'PENDIENTE'::public.estado_compra_articulo_enum
        END
    );

-- 7. Tabla pago: Convertir metodo, tipo y estado (con casteo seguro ::text)
ALTER TABLE public.pago 
    ALTER COLUMN metodo TYPE public.metodo_pago_enum 
    USING (
        CASE 
            WHEN (metodo::text) ILIKE '%Efectivo%' THEN 'Efectivo'::public.metodo_pago_enum
            WHEN (metodo::text) ILIKE '%Transf%' THEN 'Transferencia'::public.metodo_pago_enum
            WHEN (metodo::text) ILIKE '%Crédito%' OR (metodo::text) ILIKE '%Credito%' OR (metodo::text) ILIKE '%TARJETA%' THEN 'Tarjeta Crédito'::public.metodo_pago_enum
            WHEN (metodo::text) ILIKE '%Débito%' OR (metodo::text) ILIKE '%Debito%' THEN 'Tarjeta Débito'::public.metodo_pago_enum
            WHEN (metodo::text) ILIKE '%Cheque%' THEN 'Cheque'::public.metodo_pago_enum
            ELSE 'Efectivo'::public.metodo_pago_enum
        END
    ),
    ALTER COLUMN tipo TYPE public.tipo_pago_enum 
    USING (
        CASE 
            WHEN (tipo::text) ILIKE '%Abono%' THEN 'Abono'::public.tipo_pago_enum
            WHEN (tipo::text) ILIKE '%Total%' THEN 'Pago Total'::public.tipo_pago_enum
            WHEN (tipo::text) ILIKE '%Anticipo%' THEN 'Anticipo'::public.tipo_pago_enum
            ELSE 'Abono'::public.tipo_pago_enum
        END
    ),
    ALTER COLUMN estado TYPE public.estado_pago_enum 
    USING (
        CASE 
            WHEN UPPER(estado::text) = 'PENDIENTE' THEN 'PENDIENTE'::public.estado_pago_enum
            WHEN UPPER(estado::text) = 'PAGADO' THEN 'PAGADO'::public.estado_pago_enum
            WHEN UPPER(estado::text) = 'ANULADO' THEN 'ANULADO'::public.estado_pago_enum
            ELSE 'PENDIENTE'::public.estado_pago_enum
        END
    );

-- 8. Tabla proyecto_servicio: Convertir estado (con casteo seguro ::text)
ALTER TABLE public.proyecto_servicio 
    ALTER COLUMN estado TYPE public.estado_proyecto_servicio_enum 
    USING (
        CASE 
            WHEN UPPER(estado::text) = 'PENDIENTE' THEN 'PENDIENTE'::public.estado_proyecto_servicio_enum
            WHEN UPPER(estado::text) IN ('EN_PROGRESO', 'EN PROGRESO', 'EJECUCION') THEN 'EN_PROGRESO'::public.estado_proyecto_servicio_enum
            WHEN UPPER(estado::text) IN ('COMPLETADO', 'FINALIZADO') THEN 'COMPLETADO'::public.estado_proyecto_servicio_enum
            WHEN UPPER(estado::text) = 'CANCELADO' THEN 'CANCELADO'::public.estado_proyecto_servicio_enum
            ELSE 'PENDIENTE'::public.estado_proyecto_servicio_enum
        END
    );

-- 9. Tabla disenadora: Convertir especialidad (con casteo seguro ::text)
ALTER TABLE public.disenadora 
    ALTER COLUMN especialidad TYPE public.especialidad_disenadora_enum 
    USING (
        CASE 
            WHEN (especialidad::text) ILIKE '%Minimalista%' THEN 'Minimalista'::public.especialidad_disenadora_enum
            WHEN (especialidad::text) ILIKE '%Clásico%' OR (especialidad::text) ILIKE '%Clasico%' THEN 'Clásico'::public.especialidad_disenadora_enum
            WHEN (especialidad::text) ILIKE '%Moderno%' THEN 'Moderno'::public.especialidad_disenadora_enum
            WHEN (especialidad::text) ILIKE '%Escandinavo%' THEN 'Escandinavo'::public.especialidad_disenadora_enum
            WHEN (especialidad::text) ILIKE '%Industrial%' THEN 'Industrial'::public.especialidad_disenadora_enum
            WHEN (especialidad::text) ILIKE '%Bohemio%' THEN 'Bohemio'::public.especialidad_disenadora_enum
            WHEN (especialidad::text) ILIKE '%Contemporá%' OR (especialidad::text) ILIKE '%Contempora%' THEN 'Contemporáneo'::public.especialidad_disenadora_enum
            WHEN (especialidad::text) ILIKE '%Rústico%' OR (especialidad::text) ILIKE '%Rustico%' THEN 'Rústico'::public.especialidad_disenadora_enum
            ELSE 'Minimalista'::public.especialidad_disenadora_enum
        END
    );
