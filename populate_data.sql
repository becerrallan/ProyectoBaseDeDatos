-- Limpiar tablas
TRUNCATE TABLE pago, proyecto_servicio, proyecto, servicio, articulo, proveedor, fotografo, disenadora, propiedad, cliente, control_cambio CASCADE;

-- 1. Insertar Clientes
INSERT INTO cliente (documento, tipo_documento, nombre, apellido, tipo_cliente, telefono, email, ciudad, direccion, fecha_registro) VALUES
('0912345678', 'CEDULA', 'Carlos', 'Mendoza', 'Propietario', '0991234567', 'carlos.mendoza@email.com', 'Guayaquil', 'Samanes 7 Mz 400', CURRENT_DATE - 30),
('1712345678', 'CEDULA', 'María', 'López', 'Inmobiliaria', '0987654321', 'maria.inmuebles@email.com', 'Quito', 'Av. Amazonas y Naciones Unidas', CURRENT_DATE - 20),
('0102345678', 'CEDULA', 'Juan', 'Pérez', 'Inversionista', '0971122334', 'juan.perez@email.com', 'Cuenca', 'Calle Larga 10-20', CURRENT_DATE - 10);

-- 2. Insertar Propiedades (cliente_documento, direccion, ciudad, barrio, tipo, m2, habitaciones, banos, estrato, estado, amoblada, objetivo, valor_estimado)
INSERT INTO propiedad (id_propiedad, cliente_documento, direccion, ciudad, barrio, tipo, m2, habitaciones, banos, estrato, estado, amoblada, objetivo, valor_estimado) VALUES
(101, '0912345678', 'Samanes 7 Mz 400 Villa 1', 'Guayaquil', 'Samanes', 'CASA', 120.50, 3, 2, 4, 'DISPONIBLE', false, 'Vender', 85000.00),
(102, '1712345678', 'Av. Amazonas Edificio Zafiro Piso 4', 'Quito', 'La Carolina', 'DEPARTAMENTO', 85.00, 2, 2, 5, 'DISPONIBLE', false, 'Alquilar', 110000.00),
(103, '0102345678', 'Challuabamba Sector Centro', 'Cuenca', 'Challuabamba', 'QUINTA', 350.00, 4, 4, 5, 'DISPONIBLE', true, 'Vender', 250000.00);

-- 3. Insertar Diseñadoras (documento, nombre, apellido, especialidad, telefono, email, fecha_ingreso, tarifa_hora)
INSERT INTO disenadora (documento, nombre, apellido, especialidad, telefono, email, fecha_ingreso, tarifa_hora) VALUES
('0923456781', 'Ana', 'García', 'Estilo Minimalista', '0981112222', 'ana.diseno@email.com', CURRENT_DATE - 365, 45.00),
('1723456782', 'Sofía', 'Ramírez', 'Estilo Clásico', '0993334444', 'sofia.r@email.com', CURRENT_DATE - 200, 50.00);

-- 4. Insertar Fotógrafos (documento, nombre, telefono, email, tarifa_sesion, portafolio_url)
INSERT INTO fotografo (documento, nombre, telefono, email, tarifa_sesion, portafolio_url) VALUES
('0934567812', 'David Suárez', '0975556666', 'david.foto@email.com', 150.00, 'www.davidsfoto.com'),
('1734567823', 'Luis Torres', '0967778888', 'luis.t@email.com', 120.00, 'www.ltorresphoto.com');

-- 5. Insertar Proveedores (nit, nombre, categoria, ciudad, telefono, email, calificacion)
INSERT INTO proveedor (nit, nombre, categoria, ciudad, telefono, email, calificacion) VALUES
('0991234567001', 'Muebles Express', 'Mobiliario', 'Guayaquil', '042123456', 'ventas@muebles.com', 4),
('1791234567001', 'DecoHogar', 'Accesorios', 'Quito', '022987654', 'info@decohogar.com', 5);

-- 6. Insertar Servicios (id_servicio, nombre, categoria, precio_base, duracion_estimada_dias)
INSERT INTO servicio (id_servicio, nombre, categoria, precio_base, duracion_estimada_dias) VALUES
(1, 'Staging Básico', 'Amoblamiento Ligero', 500.00, 3),
(2, 'Staging Completo', 'Amoblamiento Total', 1200.00, 7),
(3, 'Fotografía Pro', 'Fotografía', 150.00, 2);

-- 7. Insertar Proyectos (codigo, id_propiedad, disenadora_documento, fecha_solicitud, fecha_visita, fecha_inicio, fecha_fin, estado, presupuesto, costo_final, prioridad, observaciones)
INSERT INTO proyecto (codigo, id_propiedad, disenadora_documento, fecha_solicitud, fecha_visita, fecha_inicio, fecha_fin, estado, presupuesto, costo_final, prioridad, observaciones) VALUES
('PRJ-2023-001', 101, '0923456781', CURRENT_DATE - 15, CURRENT_DATE - 10, CURRENT_DATE - 5, CURRENT_DATE + 2, 'EN_PROCESO', 800.00, 0.00, 'ALTA', 'Cliente urgente por vender.'),
('PRJ-2023-002', 102, '1723456782', CURRENT_DATE - 5, CURRENT_DATE - 2, NULL, NULL, 'PLANIFICACION', 1500.00, 0.00, 'MEDIA', 'Esperando confirmación de presupuesto.'),
('PRJ-2023-003', 103, '0923456781', CURRENT_DATE - 45, CURRENT_DATE - 40, CURRENT_DATE - 35, CURRENT_DATE - 20, 'FINALIZADO', 2000.00, 2100.00, 'ALTA', 'Se vendió en 2 semanas.');

-- 8. Insertar Proyecto_Servicio (id_proyecto_servicio, proyecto_codigo, id_servicio, costo, fecha_ejecucion, estado, fotografo_documento)
INSERT INTO proyecto_servicio (id_proyecto_servicio, proyecto_codigo, id_servicio, costo, fecha_ejecucion, estado, fotografo_documento) VALUES
(1, 'PRJ-2023-001', 1, 500.00, CURRENT_DATE - 4, 'COMPLETADO', NULL),
(2, 'PRJ-2023-001', 3, 150.00, CURRENT_DATE, 'PENDIENTE', '0934567812'),
(3, 'PRJ-2023-003', 2, 1300.00, CURRENT_DATE - 30, 'COMPLETADO', NULL);

-- 9. Insertar Artículos (id_articulo, nombre, categoria, ambiente, cantidad, precio_unitario, estado_compra, id_proyecto_servicio, proveedor_nit)
INSERT INTO articulo (id_articulo, nombre, categoria, ambiente, cantidad, precio_unitario, estado_compra, id_proyecto_servicio, proveedor_nit) VALUES
(1, 'Sofá Minimalista 3 Cuerpos', 'Mobiliario', 'Sala', 5, 450.00, 'COMPRADO', 1, '0991234567001'),
(2, 'Mesa de Comedor Vidrio', 'Mobiliario', 'Comedor', 3, 220.00, 'COMPRADO', 1, '0991234567001'),
(3, 'Alfombra Geométrica', 'Textiles', 'Sala', 10, 85.00, 'COMPRADO', 3, '1791234567001');

-- 10. Insertar Pagos (numero_factura, proyecto_codigo, monto, metodo, fecha, tipo, estado)
INSERT INTO pago (numero_factura, proyecto_codigo, monto, metodo, fecha, tipo, estado) VALUES
('FAC-001', 'PRJ-2023-001', 400.00, 'TRANSFERENCIA', CURRENT_DATE - 12, 'ANTICIPO', 'PAGADO'),
('FAC-002', 'PRJ-2023-003', 1000.00, 'TARJETA_CREDITO', CURRENT_DATE - 40, 'ANTICIPO', 'PAGADO'),
('FAC-003', 'PRJ-2023-003', 1100.00, 'TRANSFERENCIA', CURRENT_DATE - 20, 'SALDO_FINAL', 'PAGADO');

-- Ajustar las secuencias si usamos IDs manuales
SELECT setval('propiedad_id_propiedad_seq', 104);
SELECT setval('articulo_id_articulo_seq', 4);
SELECT setval('servicio_id_servicio_seq', 4);
SELECT setval('proyecto_servicio_id_proyecto_servicio_seq', 4);
