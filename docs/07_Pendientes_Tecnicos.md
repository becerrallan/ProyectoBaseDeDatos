# Pendientes Técnicos

Registro de los puntos detectados durante la revisión del repositorio, ordenados por
prioridad. **Se abordan después de cerrar la documentación.** Este documento existe para
que ninguno se pierda.

---

## Prioridad 1 — Bloquean el cumplimiento del enunciado

### P1.1 · La aplicación no lee archivos

El enunciado pide: *"Crear una aplicación que lea los archivos y que guarden la
información en la base de datos"*.

**Estado.** No existe código de entrada/salida de archivos en el proyecto. La búsqueda de
`java.io`, `java.nio`, `FileChooser`, `Scanner`, `.csv` y `.xlsx` sobre `src/` no devuelve
resultados, y `pom.xml` no declara Apache POI ni OpenCSV. La aplicación carga los datos
mediante formularios manuales.

**Evidencia adicional.** Los volúmenes no coinciden: el archivo normalizado tiene 257
registros repartidos en 10 tablas; la base tiene 30 filas en total, tecleadas a mano para
probar. Nunca hubo una carga masiva.

**Qué hay que hacer.**
1. Exportar las 10 hojas de `Entregable_2_HomeStaging_Normalizado_3FN.xlsx` a archivos CSV
   individuales. Esto cierra además el entregable 2, que pide *archivos* en plural.
   Los nombres de hoja y de columna ya coinciden con los de PostgreSQL, así que la
   exportación es directa y no requiere transformar nada.
2. Agregar a la aplicación un módulo de importación que lea esos CSV y los cargue
   respetando el orden de las claves foráneas:
   `cliente → propiedad → disenadora → fotografo → proveedor → servicio → proyecto →
   proyecto_servicio → articulo → pago`.
3. Ejecutar la carga completa **dentro de una transacción**, reutilizando el patrón ya
   probado en `TransaccionDAO`.

> Este punto cierra simultáneamente los requisitos 2 y 4 del enunciado.

### P1.2 · El repositorio no se clona en Windows

Hay un archivo residual versionado bajo `.m2/`
(`maven-clean-plugin-3.2.0.pom.lastUpdated`) cuya ruta excede el límite de longitud de
Windows. Al clonar, el checkout falla con `Filename too long`.

`.m2/` ya figura en `.gitignore`, pero el archivo fue versionado antes de esa regla.

**Solución.**
```bash
git rm -r --cached .m2
git commit -m "Eliminar residuo del repositorio Maven local del control de versiones"
git push
```

### P1.3 · Entregables documentales

| Entregable | Estado |
|---|---|
| 1. Excel inicial | Listo — `Entregable_1_HomeStaging_NoNormalizado.xlsx`; **falta subirlo al repositorio** |
| 2. Archivos de normalización | Listo — `Entregable_2_HomeStaging_Normalizado_3FN.xlsx`; **falta exportar las 10 hojas a CSV y subirlo** |
| 3. Modelo relacional en PDF | Cubierto por `04_Modelo_Relacional.md` |
| 5. Script con datos | Cubierto por `HomeStaging_Backup.sql`; ver P2.1 |
| 6. Bitácora | Cubierto por `05_Bitacora_de_Responsabilidades.md` |
| 7. Documento general | Cubierto por los documentos 01, 02, 03; **faltan las capturas de la aplicación** |

---

## Prioridad 2 — Inconsistencias del repositorio

### P2.1 · Archivos SQL contradictorios y mal nombrados

- **`populate_data.sql` es una copia byte a byte de `create_enums.sql`.** No contiene
  ningún dato pese a su nombre. Los datos están únicamente en `HomeStaging_Backup.sql`.
- **`create_enums.sql` define los tipos `ENUM` de forma distinta a `schema.sql`.** La
  versión suelta incluye valores duplicados (`'CÉDULA'` y `'CEDULA'`, `'CASA'` y
  `'Casa'`, `'DEPARTAMENTO'` y `'Apartamento'`) que **no** están en el esquema real.
  Ejecutar un script u otro produce bases diferentes.
- **`schema.sql` no contiene datos** (cero bloques `COPY`), solo estructura.

**Solución.** Dejar `HomeStaging_Backup.sql` como fuente única de verdad —contiene
estructura y datos— y eliminar `create_enums.sql`, `populate_data.sql`,
`alter_tables_enums.sql`, `update_functions_enums.sql` y `create_missing_procedures.sql`,
que son guiones de migración ya aplicados y absorbidos por el respaldo. Documentar en un
`README.md` cuál se debe ejecutar.

### P2.2 · Procedimientos duplicados por sobrecarga

Existen dos versiones de varios procedimientos, una con parámetros `varchar` y otra con
tipos `ENUM`: `insertar_cliente`, `actualizar_cliente`, `insertar_propiedad`,
`actualizar_propiedad`, `insertar_servicio`, `actualizar_servicio`.

Los DAO lo resuelven con conversiones explícitas (`?::tipo_cliente_enum`), por lo que hoy
funciona. Pero cualquier llamada sin la conversión provocará el error
`function ... is not unique`.

**Solución.** Eliminar las versiones `varchar` y dejar solo las de tipo `ENUM`.

---

## Prioridad 3 — Correcciones del modelo y del código

### P3.1 · La bitácora concatena sin espacio

`registrar_cambio()` construye el objeto como `'Tabla' || TG_TABLE_NAME`, produciendo
`Tablacliente` en lugar de `tabla cliente`. El formato del enunciado muestra
`tabla cliente`.

```sql
-- en lugar de:   'Tabla' || TG_TABLE_NAME
-- debe ser:      'tabla ' || TG_TABLE_NAME
```

**Mejora opcional.** Registrar también la clave del registro afectado y los valores
anterior/nuevo. El enunciado no lo exige, pero eleva mucho el valor de la bitácora.

### P3.2 · Falta restricción de unicidad en `proyecto_servicio`

No existe `UNIQUE (proyecto_codigo, id_servicio)`. Se puede agregar dos veces el mismo
servicio al mismo proyecto. Como entidad asociativa de una relación M:N, ese par suele ser
la clave natural.

**Decisión pendiente:** si el negocio contempla repetir un servicio en fechas distintas,
la restricción no debe agregarse y hay que dejarlo documentado. Si no, agregarla.

### P3.3 · Montos sin decimales

Todas las columnas monetarias están definidas con escala cero (`numeric(15,0)`,
`numeric(12,0)`). Tenía sentido con los datos originales en pesos colombianos; con datos
en dólares se pierden los centavos.

**Solución.** Migrar a `numeric(12,2)` las columnas `presupuesto`, `costo_final`,
`monto`, `costo`, `precio_base`, `precio_unitario`, `valor_estimado`, `tarifa_hora`,
`tarifa_sesion`.

### P3.4 · `cliente.tipo_cliente` sigue siendo `varchar`

Es la única columna de dominio cerrado que no usa su tipo `ENUM`, pese a que
`tipo_cliente_enum` existe en la base.

### P3.5 · Nomenclatura heredada del conjunto de datos original

- `proveedor.nit` → debería llamarse `ruc` en el contexto ecuatoriano.
- `propiedad.estrato` → la estratificación 1–6 es un concepto colombiano; conviene
  renombrarlo a algo como `nivel_socioeconomico` o documentar su interpretación.

### P3.6 · Las claves foráneas no declaran acción referencial

Ninguna FK define `ON DELETE` u `ON UPDATE`; todas quedan en `NO ACTION`. Los
procedimientos `eliminar_*` no capturan la violación, de modo que al intentar borrar un
cliente con propiedades la interfaz recibe un error crudo de PostgreSQL.

**Solución.** Capturar `foreign_key_violation` en los procedimientos `eliminar_*` y
devolver un mensaje comprensible.

### P3.7 · `fn_reporte_balance_proyectos` calcula sobre datos frágiles

La función calcula `saldo_pendiente` como `costo_final - SUM(monto)`, pero:
- no filtra los pagos `ANULADO`, que igual suman;
- si `costo_final` es `NULL` o `0`, el saldo resulta `NULL` o negativo.

El trigger T1 (`sql/01_triggers_negocio.sql`) resuelve la causa de raíz al mantener
`costo_final` siempre correcto. Aun así conviene alinear la función con el criterio usado
en las funciones nuevas: `COALESCE(NULLIF(costo_final,0), presupuesto, 0)` y filtrar por
`estado = 'PAGADO'`.

---

## Resumen

| Prioridad | Puntos | Impacto |
|---|---|---|
| **1** | P1.1, P1.2, P1.3 | Cumplimiento del enunciado y entrega |
| **2** | P2.1, P2.2 | Reproducibilidad del proyecto |
| **3** | P3.1 – P3.7 | Calidad del modelo y del código |

El único punto que compromete la calificación por sí solo es **P1.1**.
