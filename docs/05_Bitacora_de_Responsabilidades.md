# Bitácora del Trabajo Realizado y Responsabilidades

**Proyecto:** Sistema de Gestión para Empresa de Home Staging
**Asignatura:** Base de Datos I — UEES
**Repositorio:** https://github.com/becerrallan/ProyectoBaseDeDatos

---

## 1. Integrantes y distribución de responsabilidades

El equipo se organizó en **dos frentes de trabajo paralelos**: la capa de aplicación
(Java/JavaFX) y la capa de datos (PostgreSQL). Cada frente estuvo a cargo de dos
integrantes.

| Integrante | Frente | Responsabilidad principal |
|---|---|---|
| **Allan Becerra** | Aplicación | Arquitectura de la aplicación y capa de acceso a datos |
| **Martin Lema** | Aplicación | Interfaz gráfica, validaciones y experiencia de usuario |
| **Bryan Grogan** | Base de datos | Modelo relacional, DDL y programación almacenada |
| **Jeremy Llerena** | Base de datos | Fuente de datos, normalización, auditoría y documentación |

---

## 2. Detalle por integrante

### Allan Becerra — Arquitectura de la aplicación

- Definición de la arquitectura en capas **Vista → Controlador → DAO → Conexión**,
  siguiendo el patrón MVC con capa DAO independiente.
- Implementación de `ConexionDB` con **pool de conexiones HikariCP**, evitando abrir y
  cerrar una conexión por operación.
- Construcción de las **11 clases de entidad** (`Model/Entity`) y de los **20 tipos
  enumerados** del lado Java (`Model/Entity/enums`), en correspondencia uno a uno con los
  tipos `ENUM` definidos en PostgreSQL.
- Implementación de los **14 DAO**, resolviendo todo el acceso a datos mediante llamadas
  `CALL` a procedimientos almacenados en lugar de SQL embebido.
- Implementación del **proceso transaccional** `TransaccionDAO.registrarProyectoCompleto()`
  con `setAutoCommit(false)`, `commit()`, `rollback()` y liberación de recursos en
  `finally`.
- Implementación de los **13 controladores** que median entre las vistas y los DAO.
- Desarrollo del **Dashboard** y su conexión con las funciones de indicador de PostgreSQL.
- Gestión del repositorio: ramas, *pull requests* e integración de los aportes del equipo.

### Martin Lema — Interfaz gráfica y validaciones

- Construcción de las **vistas CRUD** de la aplicación (`Views`), incluida la vista
  genérica reutilizable `GenericCrudView` y el componente `HoverActionTableCell`.
- Diseño del **layout principal** (`MainLayout`) y la navegación entre módulos.
- Implementación de `UIValidationUtils`: **validación y saneamiento de datos en el
  formulario** antes de que lleguen a la base (formatos de documento, correo, teléfono,
  campos numéricos y fechas).
- Implementación de `UbicacionEcuador` para la **normalización de provincias y ciudades**
  del país en los formularios.
- Desarrollo de la vista `RegistroProyectoView`, interfaz del proceso transaccional:
  captura en un solo formulario la cabecera del proyecto, sus líneas de servicio y el
  anticipo.
- Construcción de `ReportesView` y de la presentación tabular de los reportes.
- **Paginación, formateo de valores monetarios y de fechas** en las tablas.
- Hoja de estilos de la aplicación (`resources/css/styles.css`) y recursos gráficos.

### Bryan Grogan — Modelo relacional y programación almacenada

- Diseño del **modelo relacional en 3FN**: definición de las 11 tablas, elección de claves
  primarias (estrategia mixta natural/sustituta) y de las 9 claves foráneas.
- Escritura del **DDL completo** (`schema.sql`): tablas, secuencias, restricciones
  `PRIMARY KEY`, `FOREIGN KEY`, `NOT NULL`, `DEFAULT` y `CHECK`.
- Definición de los **17 tipos `ENUM`** para el control de dominios cerrados
  (`create_enums.sql`, `alter_tables_enums.sql`).
- Programación de los **30+ procedimientos almacenados** `insertar_*`, `actualizar_*` y
  `eliminar_*` para las diez tablas de negocio.
- Programación de las **10 funciones `listar_*`** con `RETURNS TABLE`.
- **Migración de las columnas `varchar` a tipos `ENUM`** y actualización de todos los
  procedimientos y funciones afectados (`update_functions_enums.sql`,
  `create_missing_procedures.sql`).
- Generación y mantenimiento del **respaldo completo** de la base
  (`HomeStaging_Backup.sql`), incluyendo estructura y datos.
- Apoyo en la validación de formatos del lado de la aplicación, para que las restricciones
  del motor y las de la interfaz fueran coherentes entre sí.

### Jeremy Llerena — Datos, normalización y documentación

- Construcción del **archivo Excel de origen no normalizado**
  (`HomeStagingDatos_NoNormalizado_v2.xlsx`): 74 columnas y 49 registros diseñados
  deliberadamente con redundancia y dependencias, para que el ejercicio de normalización
  tuviera material real sobre el cual trabajar.
- Ejecución del **proceso de normalización** 1FN → 2FN → 3FN: identificación de la clave
  candidata compuesta, detección de dependencias parciales y transitivas, y eliminación de
  atributos derivados (`proyecto_duracion_dias`, `pago_total_proyecto`).
- Generación del **archivo de datos normalizado** (`HomeStaging Normalizado 3FN.xlsx`) con
  las diez tablas resultantes y sus registros.
- Diseño de la **tabla `control_cambio`** y de la función de trigger `registrar_cambio()`,
  con los diez triggers `AFTER INSERT OR UPDATE OR DELETE` que la alimentan.
- Programación de las **funciones de reporte** consumidas por el módulo de reportes:
  `fn_reporte_balance_proyectos`, `fn_reporte_clientes_propiedades`,
  `fn_reporte_inventario_articulos`, `fn_reporte_rendimiento_disenadoras` y
  `fn_reporte_control_cambios`.
- Programación de las **funciones de indicador del dashboard**: `contar_clientes()`,
  `contar_propiedades()`, `contar_proyectos_en_progreso()`.
- Elaboración de la **documentación del proyecto**: descripción del modelo de negocio,
  memoria del proceso de normalización, diccionario de datos, modelo relacional y esta
  bitácora.

---

## 3. Cronología del desarrollo

| Fecha | Hito |
|---|---|
| **13 jul 2026** | Estructura inicial del proyecto Maven y definición de la arquitectura en capas. |
| **15 jul 2026** | Primeras entidades y DAO. Normalización de la nomenclatura de atributos a *camelCase* en Java. |
| **20 jul 2026** | Modelo de datos completo del lado de la aplicación: las 11 entidades y sus DAO. |
| **22 jul 2026** | Capa de datos y controladores cerrados; pendiente la interfaz gráfica. |
| **2 ago 2026** | Todos los módulos CRUD implementados. Incorporación del saneamiento de datos mediante filtros en el formulario. |
| **7 ago 2026** | Interfaz gráfica completa. Mejora de validaciones, formatos y paginación de las tablas. |
| **8 ago 2026** | Definición de los tipos `ENUM` en ambos lados (base y aplicación), funcionalidad del dashboard, actualización de funciones y procedimientos, y regeneración del respaldo de la base. Integración de la rama de rediseño mediante *pull request*. |

---

## 4. Metodología de trabajo

El equipo trabajó de forma **presencial y coordinada**, con reuniones de avance y
distribución de tareas por frente. El intercambio de archivos —guiones SQL, respaldos de
la base, archivos Excel y capturas de prueba— se realizó de manera directa entre los
integrantes, y la consolidación en el repositorio se hizo de forma centralizada por quien
tenía el entorno de integración configurado.

Por esa razón, **el historial de *commits* de GitHub no refleja de manera proporcional la
participación de cada integrante**: los aportes de la capa de datos y del diseño del
modelo se incorporaron al repositorio a través de las confirmaciones de integración, no
como confirmaciones individuales. La distribución de responsabilidades declarada en las
secciones 1 y 2 de este documento es la que corresponde al trabajo efectivamente
realizado.

### Control de versiones

- Repositorio en GitHub con rama principal `main`.
- Uso de rama de trabajo `feature/ui-redesign` para el rediseño de la interfaz, integrada
  mediante *pull request* (#1).
- 13 confirmaciones registradas entre el 13 de julio y el 8 de agosto de 2026.

---

## 5. Estado de los entregables

| # | Entregable | Responsable | Estado |
|---|---|---|---|
| 1 | Archivo Excel inicial | Jeremy Llerena | Completado |
| 2 | Archivos derivados de la normalización | Jeremy Llerena | Completado |
| 3 | Modelo relacional (PDF) | Bryan Grogan / Jeremy Llerena | Completado |
| 4 | Código fuente de la aplicación | Allan Becerra / Martin Lema | Completado |
| 5 | Script de la base de datos con datos | Bryan Grogan | Completado |
| 6 | Bitácora de responsabilidades | Jeremy Llerena | Este documento |
| 7 | Documento de descripción, normalización, diccionario y capturas | Jeremy Llerena | Completado |
