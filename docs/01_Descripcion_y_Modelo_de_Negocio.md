# Descripción del Proyecto y Modelo de Negocio

**Proyecto:** Sistema de Gestión para Empresa de Home Staging
**Base de datos:** `HomeStaging` (PostgreSQL)
**Aplicación:** `ProjectDataBase` (Java 21 + JavaFX 21 + HikariCP)
**Repositorio:** https://github.com/becerrallan/ProyectoBaseDeDatos
**Asignatura:** Base de Datos I — UEES

---

## 1. El negocio: ¿qué es el Home Staging?

El *home staging* es el servicio de **preparar y acondicionar un inmueble para acelerar su
venta o arriendo**. No es una remodelación: es una intervención temporal y controlada que
combina limpieza profunda, pintura, reparaciones menores, mobiliario y decoración de
alquiler, y sesión fotográfica profesional para publicar el inmueble.

El valor comercial del servicio está documentado en el sector: un inmueble intervenido se
publica con mejor material gráfico, se percibe más amplio y habitable, y reduce su tiempo
de permanencia en el mercado. El cliente no compra "muebles": compra **rotación**.

### Contexto local

La empresa modelada opera en Ecuador, con sede en Guayaquil y cobertura en el eje
Guayaquil – Samborondón – Durán. Esto determina varias decisiones del modelo de datos:

- Los clientes se identifican por **cédula, RUC o pasaporte** (`tipo_documento_enum`).
- Los montos se manejan en **dólares estadounidenses (USD)**.
- Los clientes no son solo personas naturales: una parte importante del negocio son
  **inmobiliarias e inversionistas** que contratan el servicio de forma recurrente
  (`tipo_cliente`: Particular, Propietario, Inmobiliaria, Inversionista).

---

## 2. Los actores del negocio

| Actor | Rol en la operación |
|---|---|
| **Cliente** | Contrata el servicio. Es dueño del inmueble o lo representa (inmobiliaria). |
| **Propiedad** | El inmueble a intervenir. Un cliente puede tener varios. |
| **Diseñadora** | Profesional responsable del proyecto. Define el concepto y dirige la ejecución. |
| **Servicio** | Catálogo de lo que la empresa sabe hacer, con su precio base referencial. |
| **Fotógrafo** | Recurso externo que se asigna únicamente al servicio de fotografía. |
| **Proveedor** | Suministra los artículos (mobiliario, iluminación, textiles, decoración). |
| **Artículo** | Cada pieza usada en un ambiente concreto. Puede comprarse o alquilarse. |

---

## 3. El proceso operativo (el flujo que el sistema modela)

```
  1. SOLICITUD        El cliente registra su propiedad y pide una cotización.
        │              → se crea CLIENTE y PROPIEDAD
        ▼
  2. VISITA           La diseñadora visita el inmueble y levanta el diagnóstico.
        │              → se crea PROYECTO (estado SOLICITADO → EN_VISITA)
        ▼
  3. PROPUESTA        Se arma el paquete: qué servicios se aplican y a qué costo.
        │              → se crean las líneas de PROYECTO_SERVICIO (presupuesto)
        ▼
  4. EJECUCIÓN        Se compran/alquilan los artículos y se ejecutan los servicios.
        │              → se crean ARTICULO por línea de servicio (estado EN_EJECUCION)
        ▼
  5. COBRO            El cliente abona: anticipo, abonos parciales o pago total.
        │              → se crean PAGO contra el proyecto
        ▼
  6. CIERRE           Se entrega el inmueble intervenido y el material fotográfico.
                       → PROYECTO pasa a FINALIZADO
```

Todo lo anterior queda registrado en la tabla **`control_cambio`**, que audita cada
INSERT, UPDATE y DELETE sobre las diez tablas de negocio.

---

## 4. El proceso transaccional crítico

De todo el flujo, el punto donde una operación **debe ser atómica** es el paso 3–5:
el **registro de un proyecto completo**.

Cuando se cierra un contrato con el cliente, se deben crear en un solo acto:

1. El **proyecto** (cabecera: propiedad, diseñadora, fechas, presupuesto, prioridad).
2. Las **líneas de servicio** que componen el paquete contratado.
3. El **pago inicial** (anticipo) que confirma el contrato.

Si cualquiera de los tres falla, **ninguno debe quedar registrado**. Un proyecto sin
servicios es un contrato vacío; unos servicios sin proyecto son huérfanos y violan la
integridad referencial; y un anticipo cobrado sobre un proyecto que no se creó es un
problema contable real.

Por eso este proceso está implementado como una **transacción explícita** en
`TransaccionDAO.registrarProyectoCompleto()`, con `setAutoCommit(false)`, `commit()`
al final y `rollback()` ante cualquier `SQLException`.

> Ver detalle técnico en `04_Modelo_Relacional.md`, sección "Proceso transaccional".

---

## 5. Reglas de negocio que el sistema debe garantizar

Estas son las reglas que definen la coherencia del negocio. Las marcadas con ✅ ya están
resueltas en el modelo; las marcadas con ⚙️ se implementan mediante los triggers
propuestos en `06_Triggers_y_Funciones.md`.

| # | Regla de negocio | Cómo se garantiza |
|---|---|---|
| R1 | Toda propiedad pertenece a un cliente registrado | ✅ FK `propiedad → cliente`, NOT NULL |
| R2 | Todo proyecto se ejecuta sobre una propiedad y lo dirige una diseñadora | ✅ FK NOT NULL a `propiedad` y `disenadora` |
| R3 | Un mismo servicio se cobra distinto según el proyecto | ✅ `proyecto_servicio.costo` separado de `servicio.precio_base` |
| R4 | Los artículos pertenecen a una ejecución de servicio concreta, no al proyecto en general | ✅ FK `articulo → proyecto_servicio` |
| R5 | Los estados operativos son valores cerrados | ✅ 18 tipos `ENUM` |
| R6 | La calificación de un proveedor va de 1 a 5 | ✅ `CHECK (calificacion BETWEEN 1 AND 5)` |
| R7 | Toda modificación de datos queda auditada | ✅ 10 triggers → `control_cambio` |
| R8 | El cliente no puede pagar más de lo que vale su proyecto | ⚙️ Trigger `trg_validar_pago_proyecto` |
| R9 | El costo final del proyecto es la suma real de servicios y artículos | ⚙️ Trigger `trg_recalcular_costo_proyecto` |
| R10 | El cronograma debe ser coherente (solicitud ≤ visita ≤ inicio ≤ fin) | ⚙️ Trigger `trg_validar_fechas_proyecto` |
| R11 | Solo un servicio de fotografía admite fotógrafo asignado | ⚙️ Trigger `trg_validar_fotografo_servicio` |
| R12 | La propiedad refleja si está siendo intervenida | ⚙️ Trigger `trg_sincronizar_estado_propiedad` |
| R13 | Un artículo comprado o alquilado debe tener proveedor (trazabilidad) | ⚙️ Trigger `trg_validar_articulo` |
| R14 | Un proyecto cerrado no se modifica (cierre contable) | ⚙️ Trigger `trg_bloquear_proyecto_cerrado` |

---

## 6. Alcance de la aplicación

La aplicación de escritorio (JavaFX) implementa:

- **Dashboard** con indicadores y accesos directos.
- **CRUD completo** sobre las 10 tablas de negocio, resuelto contra procedimientos
  almacenados (`insertar_*`, `actualizar_*`, `eliminar_*`, `listar_*`) y no con SQL suelto
  en el código.
- **Módulo de reportes** que consume funciones `RETURNS TABLE` de PostgreSQL.
- **Registro transaccional** de proyecto completo (`RegistroProyectoView`).
- **Consulta de la bitácora** de control de cambios.

### Arquitectura

```
  Views (JavaFX)  →  Controller  →  DAO  →  ConexionDB (HikariCP)  →  PostgreSQL
                                                                          │
                                                          Procedimientos almacenados,
                                                          funciones y triggers
```

La decisión de resolver el CRUD **contra procedimientos almacenados** y no con SQL
embebido en Java es deliberada: mantiene la lógica de datos en el motor, permite auditar
y versionar las reglas en un solo lugar, y es coherente con el objetivo de la asignatura.
