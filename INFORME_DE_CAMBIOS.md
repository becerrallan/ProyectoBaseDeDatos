# Informe de cambios — rama `entrega/cierre-documentacion-y-carga`

Este documento resume **todo lo que se hizo en esta rama** y **lo que falta por hacer**,
para que el equipo revise antes de integrar a `main`.

---

## 1. Resumen

La rama cierra el requisito que faltaba del enunciado (la aplicación ahora lee archivos y
guarda su contenido en la base), incorpora los entregables documentales, agrega los
triggers de regla de negocio y las funciones del dashboard, y ordena el repositorio.

| Área | Qué se hizo |
|---|---|
| Aplicación | Módulo de importación de archivos CSV (3 clases nuevas + 2 líneas en `MainLayout`) |
| Datos | Los dos Excel entregables y los 10 CSV normalizados |
| Base de datos | 9 triggers de negocio, 12 funciones nuevas, corrección de la bitácora |
| Documentación | 7 documentos + `README.md` de puesta en marcha |
| Repositorio | Se arregla el clonado en Windows y se ordenan los scripts SQL |

**Nada de lo existente se borró.** Los archivos que quedaron obsoletos se movieron a
`sql/historico/`, no se eliminaron.

---

## 2. Cambios en la aplicación

### 2.1 Módulo de importación de archivos

El enunciado pide *"crear una aplicación que lea los archivos y que guarden la información
en la base de datos"*. Hasta ahora la carga era solo por formulario. Se agregó una nueva
opción **Importar Datos** en el menú lateral.

**Archivos nuevos** (siguen el patrón DAO → Controller → View del proyecto):

| Archivo | Qué hace |
|---|---|
| `Model/DAO/ImportacionDAO.java` | Lee los 10 CSV y los inserta en orden de claves foráneas, todo en una transacción |
| `Controller/ImportacionController.java` | Controlador delgado, igual que los demás |
| `Views/ImportacionView.java` | Interfaz: selector de carpeta, opción de vaciado, bitácora de avance e indicadores |

**Archivo modificado:** `Views/MainLayout.java` — dos líneas, el botón del menú y el
registro de la vista.

**Decisiones de diseño, y por qué:**

- **Se usan `INSERT` directos y no los procedimientos `insertar_*`.** Es la única
  excepción a la convención del proyecto, y es deliberada: los procedimientos generan los
  identificadores automáticamente, y en una carga masiva hay que conservar los ID que
  vienen en los archivos para que las claves foráneas entre tablas sigan resolviendo.
- **Al terminar se reajustan las secuencias** con `setval`. Sin esto, el primer alta que
  se hiciera desde la aplicación después de importar chocaría con una clave primaria ya
  existente. Es el error clásico de este tipo de carga.
- **Los valores se envían como texto y se convierten en la propia sentencia** con
  `?::tipo_enum`, que es exactamente la técnica que ya usan los demás DAO.
- **El lector de CSV se escribió a mano** (unas 40 líneas dentro del DAO) en lugar de
  agregar Apache POI u OpenCSV. `pom.xml` queda sin tocar y el proyecto no suma
  dependencias.
- **Toda la carga va en una sola transacción**, con `rollback` ante cualquier fallo:
  si un registro falla, la base queda exactamente como estaba.

### 2.2 Cómo se usa

1. Menú lateral → **Importar Datos**.
2. La carpeta `datos/` se detecta sola si la aplicación se ejecuta desde la raíz del
   proyecto.
3. Marcar *Vaciar las tablas* si se quiere reemplazar los datos de ejemplo.
4. **Importar a la base de datos** → se cargan 257 registros en las 10 tablas.

---

## 3. Datos entregables

### 3.1 Los dos archivos Excel — `docs/`

| Archivo | Contenido |
|---|---|
| `Entregable_1_HomeStaging_NoNormalizado.xlsx` | Tabla plana: **76 columnas × 113 filas** |
| `Entregable_2_HomeStaging_Normalizado_3FN.xlsx` | **10 hojas, 257 registros** — una por tabla |

Los dos contienen **exactamente los mismos datos**. Se verificó que derivar las tablas
desde el archivo plano reproduce el archivo normalizado, tabla por tabla.

Los datos son **ecuatorianos** y coherentes con el esquema real: cédulas de 10 dígitos,
RUC de 13, montos en dólares, ciudades del país, y todos los valores de dominio
correspondiendo uno a uno con los 18 tipos `ENUM` de `schema.sql`.

Además **respetan por construcción las reglas de negocio** de los triggers nuevos: fechas
en orden, fotógrafo solo en servicios de fotografía, artículos comprados con proveedor y
precio, pagos que nunca exceden el valor del proyecto, y `costo_final` calculado como suma
real. La carga no debería ser rechazada por ninguna validación.

### 3.2 Los archivos CSV — `datos/`

Las diez hojas del archivo normalizado, exportadas a CSV con el nombre de columna idéntico
al de la tabla en PostgreSQL. El prefijo numérico es el orden de carga:

```
01_cliente.csv (15)        06_servicio.csv (10)
02_propiedad.csv (18)      07_proyecto.csv (21)
03_disenadora.csv (5)      08_proyecto_servicio.csv (82)
04_fotografo.csv (4)       09_articulo.csv (58)
05_proveedor.csv (8)       10_pago.csv (36)
```

Esto cierra también el entregable 2, que pedía *archivos* en plural.

---

## 4. Cambios en la base de datos

Los tres scripts de `sql/` **no se han ejecutado todavía**. Están escritos contra el
esquema real y revisados, pero hay que aplicarlos y probarlos.

### 4.1 `sql/01_triggers_negocio.sql` — 9 triggers

Diagnóstico previo: la base tenía 10 triggers, pero **los diez ejecutaban la misma
función** (`registrar_cambio`). Existía una sola función de tipo trigger y ninguna regla
de negocio en el motor. Una validación que solo vive en el formulario no protege la base:
cualquier `INSERT` desde pgAdmin la esquiva.

| Trigger | Tabla | Qué protege |
|---|---|---|
| `trg_recalcular_costo_servicio` / `_articulo` | `proyecto_servicio`, `articulo` | `costo_final` es derivado y se recalcula solo |
| `trg_validar_pago_proyecto` | `pago` | Que los abonos no superen el valor del proyecto |
| `trg_validar_fechas_proyecto` | `proyecto` | Solicitud ≤ visita ≤ inicio ≤ fin |
| `trg_validar_fotografo_servicio` | `proyecto_servicio` | Que no se asigne un fotógrafo a un servicio de plomería |
| `trg_sincronizar_estado_propiedad` | `proyecto` | Que una propiedad en obra no se ofrezca como disponible |
| `trg_validar_articulo` | `articulo` | Trazabilidad: lo comprado exige proveedor y precio |
| `trg_bloquear_servicio_cerrado` / `_pago_cerrado` | `proyecto_servicio`, `pago` | Cierre contable de proyectos finalizados |

El más importante es el primero: `costo_final` se teclea a mano hoy, y por eso hay
proyectos en ejecución con valor cero, lo que corrompe todo indicador financiero.

**Antes de aplicarlo**, ejecutar el bloque *SANEAMIENTO PREVIO* del final del archivo: los
datos de ejemplo del backup incumplen algunas reglas y hay que corregirlos primero.

### 4.2 `sql/02_funciones_dashboard.sql` — 12 funciones

Los tres indicadores actuales son conteos (cuántos clientes, cuántas propiedades).
Responden preguntas de volumen, no de negocio. Se agregan:

**5 indicadores:** ingresos del período, cartera por cobrar, proyectos atrasados, ticket
promedio y duración promedio de ejecución.

**7 reportes:** servicios más solicitados, proyectos atrasados en detalle, cartera por
cliente, compras por proveedor, carga de las diseñadoras, ingresos mensuales y
clasificación de la cartera de un cliente.

Siguen la convención de las funciones existentes (`RETURNS TABLE` + `RETURN QUERY`), así
que `ReportesDAO` y `DashboardDAO` las consumen **sin cambios en la capa de acceso a
datos**.

`fn_clasificar_cartera_cliente` se escribió a propósito con ciclo `FOR` sobre cursor
implícito y `RETURN NEXT`, aplicando el PL/pgSQL de los talleres de la asignatura.

### 4.3 `sql/03_correccion_auditoria.sql`

`registrar_cambio()` concatenaba `'Tabla' || TG_TABLE_NAME` sin espacio, guardando
`Tablacliente`. El formato del enunciado es `tabla cliente`. Se corrige el texto; no
cambia ni la tabla ni los diez triggers.

---

## 5. Documentación — `docs/`

| Documento | Entregable |
|---|---|
| `01_Descripcion_y_Modelo_de_Negocio.md` | 7a |
| `02_Proceso_de_Normalizacion.md` | 7b — 1FN → 2FN → 3FN con las columnas reales |
| `03_Diccionario_de_Datos.md` | 7c — las 11 tablas, columna por columna |
| `04_Modelo_Relacional.md` | 3 — modelo, diagrama ER y proceso transaccional |
| `05_Bitacora_de_Responsabilidades.md` | 6 |
| `06_Triggers_y_Funciones.md` | Diagnóstico y diseño de los objetos nuevos |
| `07_Pendientes_Tecnicos.md` | Control interno del equipo |

Más el `README.md` en la raíz, con las instrucciones de puesta en marcha desde cero, y
`docs/README.md` con el índice de la carpeta.

### 5.1 Entregables en PDF — `docs/pdf/`

El enunciado pide los entregables 3, 6 y 7 **en formato PDF**. Ya están generados:

| Archivo | Entregable | Páginas |
|---|---|---|
| `Entregable_3_Modelo_Relacional.pdf` | 3 | 6 |
| `Entregable_6_Bitacora_de_Responsabilidades.pdf` | 6 | 5 |
| `Entregable_7_Documentacion_del_Proyecto.pdf` | 7 (a, b, c, d) | 24 |
| `Anexo_Triggers_y_Funciones.pdf` | anexo técnico | 8 |

El entregable 7 concatena en un solo documento la descripción del modelo, el proceso de
normalización y el diccionario de datos, como pide el enunciado.

Se generan con `pandoc` → HTML → `msedge --headless --print-to-pdf`, usando la hoja de
estilo `docs/estilo_pdf.css`. El procedimiento está en `docs/README.md`. **Los PDF se
regeneran desde los `.md`: no hay que editarlos a mano.**

> La sección *d) Capturas de la aplicación* del entregable 7 está marcada dentro del
> propio PDF como pendiente. Al agregar las capturas hay que regenerarlo.

---

## 6. Orden del repositorio

| Cambio | Motivo |
|---|---|
| `git rm -r --cached .m2` | Había un archivo residual de Maven cuya ruta excede el límite de Windows: **el repositorio no se podía clonar** sin `core.longpaths`. Ya estaba en `.gitignore`, pero se había versionado antes. |
| 5 scripts movidos a `sql/historico/` | `create_enums.sql` definía los tipos `ENUM` **distinto** a `schema.sql` (con valores duplicados como `'CÉDULA'` y `'CEDULA'`). Ejecutar uno u otro producía bases diferentes. Se conservan como historial. |
| `populate_data.sql` a `sql/historico/` | Era una **copia byte a byte** de `create_enums.sql`; no contenía ningún dato pese al nombre. |
| `README.md` nuevo | Documenta cuál script hay que ejecutar y cuál no. |

---

## 7. Qué falta por hacer

### Para todo el equipo — antes de entregar

- [ ] **Probar el módulo de importación contra la base real.** El código compila
      (`mvn compile` limpio) pero **no se ejecutó contra PostgreSQL**. Es lo primero que
      hay que verificar.
- [ ] **Aplicar y probar los tres scripts de `sql/`**, en este orden: `03`, luego el
      saneamiento, luego `01`, luego `02`.
- [ ] **Capturas de la aplicación en funcionamiento** — entregable 7d. Faltan. Al
      agregarlas, regenerar `Entregable_7_Documentacion_del_Proyecto.pdf`.
- [ ] **Regenerar `HomeStaging_Backup_Inserts.sql` después de importar.** El respaldo del
      repositorio contiene hoy los 30 registros de prueba, no los 257 del proyecto, y
      tampoco los triggers ni las funciones nuevas. El entregable 5 pide *"el script de la
      base de datos que incluya los datos"*, así que este paso es obligatorio.
- [ ] **Revisar la bitácora de responsabilidades** (`docs/05_...`) y confirmar que el
      reparto declarado coincide con lo que cada uno hizo.

### Reparto sugerido

**Allan y Martin — aplicación**
- [ ] Probar `Importar Datos` de punta a punta y ajustar la interfaz si hace falta.
- [ ] Conectar los 5 indicadores nuevos en `DashboardDAO` y los 7 reportes en
      `ReportesDAO`. El patrón ya existe en esas clases; es agregar métodos, no
      reestructurar.
- [ ] Capturar las pantallas para el entregable 7d.

**Bryan y Jeremy — base de datos**
- [ ] Ejecutar los scripts de `sql/` y validar cada trigger con un caso que falla y uno
      que pasa (la tabla de pruebas sugeridas está en `docs/06_Triggers_y_Funciones.md`,
      sección 6).
- [ ] Correr el saneamiento previo y revisar qué datos de ejemplo hay que corregir.
- [ ] **Regenerar `HomeStaging_Backup_Inserts.sql`** una vez aplicado todo, para que el
      respaldo del repositorio incluya los objetos nuevos.
- [ ] Pasar los documentos a PDF.

### Pendientes técnicos que quedan abiertos

Están detallados en `docs/07_Pendientes_Tecnicos.md`. Los que valen la pena:

- **Procedimientos duplicados por sobrecarga** (`insertar_cliente`, `insertar_propiedad`,
  `insertar_servicio` y sus `actualizar_`): existen en versión `varchar` y en versión
  `ENUM`. Hoy funciona porque los DAO usan conversiones explícitas, pero cualquier llamada
  sin la conversión dará `function ... is not unique`. Conviene eliminar las versiones
  `varchar`.
- **Montos sin decimales**: todas las columnas monetarias son `numeric(15,0)` o
  `numeric(12,0)`. Con datos en dólares se pierden los centavos. Migrar a `numeric(12,2)`.
- **`cliente.tipo_cliente` sigue siendo `varchar(20)`** aunque `tipo_cliente_enum` existe.
- **Falta `UNIQUE (proyecto_codigo, id_servicio)`** en `proyecto_servicio`. Hay que decidir
  si el negocio permite repetir un servicio en un mismo proyecto; si no, agregarla.
- **`proveedor.nit` y `propiedad.estrato`** son nombres heredados del conjunto de datos
  original. En Ecuador serían `ruc` y algo como `nivel_socioeconomico`.
- **Las claves foráneas no declaran `ON DELETE`**: borrar un cliente con propiedades
  devuelve un error crudo de PostgreSQL a la interfaz. Conviene capturarlo en los
  procedimientos `eliminar_*`.

---

## 8. Advertencia importante

**El módulo de importación y los tres scripts SQL no se probaron contra una base de datos
en ejecución.** El proyecto compila sin errores y el SQL está escrito contra el esquema
real, pero no hubo forma de conectarse a PostgreSQL durante este trabajo.

Antes de integrar a `main`, alguien tiene que levantar la base y verificarlo. Si algo
falla, lo más probable es que sea una conversión de tipo en los `INSERT` del importador
o algún dato de ejemplo que incumple una de las reglas nuevas.
